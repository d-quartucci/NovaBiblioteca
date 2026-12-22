package it.unisa.novabiblioteca.service;

import it.unisa.novabiblioteca.dao.CopiaDAO;
import it.unisa.novabiblioteca.dao.PrenotazioneDAO;
import it.unisa.novabiblioteca.dao.PrestitoDAO;
import it.unisa.novabiblioteca.dao.RestituzioneDAO;
import it.unisa.novabiblioteca.dao.SospensioneDAO;
import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Prenotazione;
import it.unisa.novabiblioteca.model.Prestito;
import it.unisa.novabiblioteca.model.Restituzione;
import it.unisa.novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.sql.DataSource;

public class GestorePrestito {

    private PrestitoDAO prestitoDAO;
    private RestituzioneDAO restituzioneDAO;
    private PrenotazioneDAO prenotazioneDAO;
    private CopiaDAO copiaDAO;
    private SospensioneDAO sospensioneDAO;

    public GestorePrestito(DataSource ds) {
        this.prestitoDAO = new PrestitoDAO(ds);
        this.restituzioneDAO = new RestituzioneDAO(ds);
        this.prenotazioneDAO = new PrenotazioneDAO(ds);
        this.copiaDAO = new CopiaDAO(ds);
        this.sospensioneDAO = new SospensioneDAO(ds);
    }

    public void aggiungiPrestito(Prestito nuovoPrestito) throws SQLException {
        if (nuovoPrestito == null || nuovoPrestito.getLettore() == null || nuovoPrestito.getCopia() == null) {
            throw new IllegalArgumentException("Prestito, lettore e copia sono obbligatori.");
        }
        if (nuovoPrestito.getLettore().getId() == null) {
            throw new IllegalArgumentException("Il lettore deve essere già registrato.");
        }
        String codiceFiscale = nuovoPrestito.getLettore().getCodiceFiscale();
        if (sospensioneDAO.doExistsAttivaByCodiceFiscale(codiceFiscale)) {
            throw new IllegalStateException("Un lettore sospeso non può ricevere prestiti.");
        }

        Date oggi = new Date();
        if (nuovoPrestito.getDataInizio() == null) nuovoPrestito.setDataInizio(oggi);
        if (nuovoPrestito.getDataScadenza() == null || !nuovoPrestito.getDataScadenza().after(oggi)
                || !nuovoPrestito.getDataScadenza().after(nuovoPrestito.getDataInizio())) {
            throw new IllegalArgumentException("La data di scadenza deve essere successiva alla data di inizio.");
        }

        Copia copia = copiaDAO.doRetrieveByKey(nuovoPrestito.getCopia().getIdCopia());
        if (copia == null) throw new IllegalArgumentException("Copia non trovata.");
        Prenotazione prenotazione = null;
        if (copia.getStato() == StatoCopia.RISERVATA) {
            prenotazione = prenotazioneDAO.doRetrieveAttivaByCopia(copia.getIdCopia());
            if (prenotazione == null || prenotazione.getPrenotante() == null
                    || !codiceFiscale.equals(prenotazione.getPrenotante().getCodiceFiscale())) {
                throw new IllegalStateException("La copia riservata è destinata a un altro lettore.");
            }
        } else if (copia.getStato() != StatoCopia.DISPONIBILE) {
            throw new IllegalStateException("La copia non è disponibile per il prestito.");
        }

        nuovoPrestito.setCopia(copia);
        nuovoPrestito.setIsAttiva(true);
        copia.setStato(StatoCopia.PRESTATA);
        copiaDAO.doSaveOrUpdate(copia);
        prestitoDAO.doSaveOrUpdate(nuovoPrestito);
        if (prenotazione != null) prenotazioneDAO.doDeleteByKey(prenotazione.getIdPrenotazione());
    }

    public void chiudiPrestito(Prestito prestito) throws SQLException {
        if (prestito == null) throw new IllegalArgumentException("Prestito obbligatorio.");
        Prestito corrente = prestitoDAO.doRetrieveByKey(prestito.getIdPrestito());
        if (corrente == null) throw new IllegalArgumentException("Prestito non trovato.");
        if (!corrente.isAttiva()) throw new IllegalStateException("Il prestito è già chiuso.");
        Restituzione restituzione = restituzioneDAO.doRetrieveByPrestitoId(corrente.getIdPrestito());
        if (restituzione == null) throw new IllegalStateException("Non è stata registrata la restituzione.");

        corrente.setRestituzione(restituzione);
        corrente.setIsAttiva(false);
        prestitoDAO.doSaveOrUpdate(corrente);
        Copia copia = copiaDAO.doRetrieveByKey(corrente.getCopia().getIdCopia());
        if (copia != null) {
            copia.setStato(StatoCopia.DISPONIBILE);
            copiaDAO.doSaveOrUpdate(copia);
        }
    }

    public Set<Prestito> ricercaPrestiti(String codiceFiscale) throws SQLException {
        ArrayList<Prestito> lista = prestitoDAO.doRetrieveByCodiceFiscale(codiceFiscale);
        return new LinkedHashSet<>(lista);
    }
}

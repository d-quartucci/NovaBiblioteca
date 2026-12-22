package it.unisa.novabiblioteca.service;

import it.unisa.novabiblioteca.dao.CopiaDAO;
import it.unisa.novabiblioteca.dao.PrenotazioneDAO;
import it.unisa.novabiblioteca.dao.SospensioneDAO;
import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Lettore;
import it.unisa.novabiblioteca.model.Prenotazione;
import it.unisa.novabiblioteca.model.Sospensione;
import it.unisa.novabiblioteca.model.StatoCopia;
import it.unisa.novabiblioteca.model.StatoSospensione;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.sql.DataSource;

public class GestoreSospensione {

    private SospensioneDAO sospensioneDAO;
    private PrenotazioneDAO prenotazioneDAO;
    private CopiaDAO copiaDAO;

    public GestoreSospensione(DataSource ds) {
        this.sospensioneDAO = new SospensioneDAO(ds);
        this.prenotazioneDAO = new PrenotazioneDAO(ds);
        this.copiaDAO = new CopiaDAO(ds);
    }

    public Set<Sospensione> ricercaSospensione(String codiceFiscale) throws SQLException {
        return new LinkedHashSet<>(sospensioneDAO.doRetrieveByCodiceFiscale(codiceFiscale));
    }

    public boolean verificaSospensione(String codiceFiscale) throws SQLException {
        return sospensioneDAO.doExistsAttivaByCodiceFiscale(codiceFiscale);
    }

    public void aggiungiSospensione(Sospensione nuovaSospensione) throws SQLException {
        if (nuovaSospensione == null || nuovaSospensione.getLettore() == null) {
            throw new IllegalArgumentException("La sospensione deve essere associata a un lettore.");
        }
        if (nuovaSospensione.getLettore().getId() == null) {
            throw new IllegalArgumentException("Il lettore della sospensione deve essere già registrato.");
        }
        if (nuovaSospensione.getMotivazione() == null || nuovaSospensione.getMotivazione().isBlank()) {
            throw new IllegalArgumentException("La motivazione della sospensione è obbligatoria.");
        }
        if (nuovaSospensione.getDataInizio() == null || nuovaSospensione.getDataFine() == null
                || !nuovaSospensione.getDataFine().after(nuovaSospensione.getDataInizio())) {
            throw new IllegalArgumentException("La data di fine deve essere successiva alla data di inizio.");
        }

        nuovaSospensione.setStatoSospensione(StatoSospensione.ATTIVA);
        String codiceFiscale = nuovaSospensione.getLettore().getCodiceFiscale();
        ArrayList<Prenotazione> prenotazioni = prenotazioneDAO.doRetrieveAttiveByCodiceFiscale(codiceFiscale);
        for (Prenotazione prenotazione : prenotazioni) {
            Copia copia = copiaDAO.doRetrieveByKey(prenotazione.getCopiaPrenotata().getIdCopia());
            if (copia != null && copia.getStato() == StatoCopia.RISERVATA) {
                copia.setStato(StatoCopia.DISPONIBILE);
                copiaDAO.doSaveOrUpdate(copia);
            }
            prenotazioneDAO.doDeleteByKey(prenotazione.getIdPrenotazione());
        }
        sospensioneDAO.doSaveOrUpdate(nuovaSospensione);
    }

    public void revocaSospensione(Lettore lettore) throws SQLException {
        if (lettore == null || lettore.getCodiceFiscale() == null) {
            throw new IllegalArgumentException("Lettore obbligatorio.");
        }
        ArrayList<Sospensione> sospensioni = sospensioneDAO.doRetrieveByCodiceFiscale(lettore.getCodiceFiscale());
        boolean trovataAttiva = false;
        for (Sospensione sospensione : sospensioni) {
            if (sospensione.getStatoSospensione() == StatoSospensione.ATTIVA) trovataAttiva = true;
        }
        if (!trovataAttiva) throw new IllegalStateException("Il lettore non ha sospensioni attive da revocare.");

        for (Sospensione sospensione : sospensioni) {
            // La postcondizione dell'ODD chiede che tutte le sospensioni del lettore siano REVOCATA.
            sospensione.setStatoSospensione(StatoSospensione.REVOCATA);
            sospensioneDAO.doSaveOrUpdate(sospensione);
        }
    }
}

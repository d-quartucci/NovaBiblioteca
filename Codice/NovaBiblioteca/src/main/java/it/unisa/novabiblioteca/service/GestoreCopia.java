package it.unisa.novabiblioteca.service;

import it.unisa.novabiblioteca.dao.CopiaDAO;
import it.unisa.novabiblioteca.dao.PrenotazioneDAO;
import it.unisa.novabiblioteca.dao.SospensioneDAO;
import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Edizione;
import it.unisa.novabiblioteca.model.Lettore;
import it.unisa.novabiblioteca.model.LettoreRegistrato;
import it.unisa.novabiblioteca.model.Prenotazione;
import it.unisa.novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.sql.DataSource;

public class GestoreCopia {

    private CopiaDAO copiaDAO;
    private PrenotazioneDAO prenotazioneDAO;
    private SospensioneDAO sospensioneDAO;

    public GestoreCopia(DataSource ds) {
        this.copiaDAO = new CopiaDAO(ds);
        this.prenotazioneDAO = new PrenotazioneDAO(ds);
        this.sospensioneDAO = new SospensioneDAO(ds);
    }

    public void prestaCopia(Copia copia, Lettore lettore) throws SQLException {
        if (copia == null || lettore == null) throw new IllegalArgumentException("Copia e lettore sono obbligatori.");
        if (sospensioneDAO.doExistsAttivaByCodiceFiscale(lettore.getCodiceFiscale())) {
            throw new IllegalStateException("Un lettore sospeso non può ricevere prestiti.");
        }
        if (copia.getStato() == StatoCopia.RISERVATA) {
            Prenotazione prenotazione = prenotazioneDAO.doRetrieveAttivaByCopia(copia.getIdCopia());
            if (prenotazione == null || prenotazione.getPrenotante() == null
                    || !lettore.getCodiceFiscale().equals(prenotazione.getPrenotante().getCodiceFiscale())) {
                throw new IllegalStateException("La copia è riservata a un altro lettore.");
            }
        } else if (copia.getStato() != StatoCopia.DISPONIBILE) {
            throw new IllegalStateException("La copia non è disponibile per il prestito.");
        }
        copia.setStato(StatoCopia.PRESTATA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public Copia aggiungiCopia(Edizione edizione) throws SQLException {
        if (edizione == null || edizione.getIdEdizione() <= 0) {
            throw new IllegalArgumentException("È necessaria un'edizione già presente nel catalogo.");
        }
        Copia copia = new Copia(StatoCopia.DISPONIBILE, edizione);
        copiaDAO.doSaveOrUpdate(copia);
        return copia;
    }

    public void rimuoviCopia(Copia copia) throws SQLException {
        if (copia == null) throw new IllegalArgumentException("Copia obbligatoria.");
        if (copia.getStato() != StatoCopia.DISPONIBILE) {
            throw new IllegalStateException("È possibile rimuovere soltanto una copia disponibile.");
        }
        copia.setStato(StatoCopia.INATTIVA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public boolean verificaDisponibilita(Copia copia) {
        return copia != null && copia.getStato() == StatoCopia.DISPONIBILE;
    }

    public void riservaCopia(Copia copia, LettoreRegistrato lettore) throws SQLException {
        if (copia == null || lettore == null) throw new IllegalArgumentException("Copia e lettore sono obbligatori.");
        if (copia.getStato() != StatoCopia.DISPONIBILE) {
            throw new IllegalStateException("La copia non è disponibile.");
        }
        if (sospensioneDAO.doExistsAttivaByCodiceFiscale(lettore.getCodiceFiscale())) {
            throw new IllegalStateException("Un lettore sospeso non può prenotare copie.");
        }
        copia.setStato(StatoCopia.RISERVATA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public void rilasciaCopia(Copia copia) throws SQLException {
        if (copia == null) throw new IllegalArgumentException("Copia obbligatoria.");
        if (copia.getStato() == StatoCopia.INATTIVA) {
            throw new IllegalStateException("Una copia inattiva non può essere rilasciata.");
        }
        copia.setStato(StatoCopia.DISPONIBILE);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public Set<Copia> getCopieByEdizione(Edizione edizione) throws SQLException {
        if (edizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        ArrayList<Copia> lista = copiaDAO.doRetrieveByEdizione(edizione.getIdEdizione());
        return new LinkedHashSet<>(lista);
    }
}

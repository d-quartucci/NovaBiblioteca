package it.unisa.novabiblioteca.service;

import it.unisa.novabiblioteca.dao.CopiaDAO;
import it.unisa.novabiblioteca.dao.EdizioneDAO;
import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Edizione;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.sql.DataSource;

public class GestoreEdizione {

    private EdizioneDAO edizioneDAO;
    private CopiaDAO copiaDAO;

    public GestoreEdizione(DataSource ds) {
        this.edizioneDAO = new EdizioneDAO(ds);
        this.copiaDAO = new CopiaDAO(ds);
    }

    public void aggiungiEdizione(Edizione nuovaEdizione) throws SQLException {
        if (nuovaEdizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        if (nuovaEdizione.getIsbn() == null || nuovaEdizione.getIsbn().isBlank()) {
            throw new IllegalArgumentException("L'ISBN è obbligatorio.");
        }
        if (edizioneDAO.doExistISBN(nuovaEdizione.getIsbn())) {
            throw new IllegalStateException("Esiste già un'edizione con questo ISBN.");
        }
        edizioneDAO.doSaveOrUpdate(nuovaEdizione);
    }

    public Copia ricercaCopiaDisponibile(Edizione edizione) throws SQLException {
        if (edizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        return copiaDAO.doRetrievePrimaDisponibileByEdizione(edizione.getIdEdizione());
    }

    public Edizione modificaEdizione(Edizione edizioneModificata) throws SQLException {
        if (edizioneModificata == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        Edizione esistente = edizioneDAO.doRetrieveByISBN(edizioneModificata.getIsbn());
        if (esistente == null) throw new IllegalArgumentException("Edizione non trovata.");
        edizioneModificata.setIdEdizione(esistente.getIdEdizione());
        edizioneDAO.doSaveOrUpdate(edizioneModificata);
        return edizioneModificata;
    }

    /** Nell'ODD il parametro ISBN è di tipo String: la ricerca usa quindi l'ISBN. */
    public Edizione getEdizioneById(String ISBN) throws SQLException {
        return edizioneDAO.doRetrieveByISBN(ISBN);
    }

    public Set<Edizione> getEdizioniByFilters(String titolo, String ISBN, String editore,
            String autore, Set<String> categorie, String lingua, Boolean soloDisponibili) throws SQLException {
        ArrayList<Edizione> lista = edizioneDAO.doRetrieveByFilters(
                titolo, ISBN, editore, autore, categorie, lingua, soloDisponibili);
        return new LinkedHashSet<>(lista);
    }
}

package novabiblioteca.service;

import novabiblioteca.dao.EdizioneDAO;
import novabiblioteca.model.CategoriaEdizione;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LinguaEdizione;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestoreEdizione {

	private DataSource ds;

    public GestoreEdizione() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/novabiblioteca");
            this.ds = ds;
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void aggiungiEdizione(Edizione nuovaEdizione) throws SQLException, IllegalArgumentException, IllegalStateException {
    	EdizioneDAO edizioneDAO = new EdizioneDAO(ds);
        if (nuovaEdizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        if (nuovaEdizione.getIsbn() == null || nuovaEdizione.getIsbn().isBlank()) {
            throw new IllegalArgumentException("L'ISBN è obbligatorio.");
        }
        if (edizioneDAO.doExistISBN(nuovaEdizione.getIsbn())) {
            throw new IllegalStateException("Esiste già un'edizione con questo ISBN.");
        }
        edizioneDAO.doSaveOrUpdate(nuovaEdizione);
    }


    public Edizione modificaEdizione(Edizione edizioneModificata) throws SQLException, IllegalArgumentException {
    	EdizioneDAO edizioneDAO = new EdizioneDAO(ds);
        if (edizioneModificata == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        Edizione esistente = edizioneDAO.doRetrieveByISBN(edizioneModificata.getIsbn());
        if (esistente == null) throw new IllegalArgumentException("Edizione non trovata.");
        edizioneModificata.setIsbn(esistente.getIsbn());
        edizioneDAO.doSaveOrUpdate(edizioneModificata);
        return edizioneModificata;
    }

    /** Nell'ODD il parametro ISBN è di tipo String: la ricerca usa quindi l'ISBN. */
    public Edizione getEdizioneById(String ISBN) throws SQLException {
    	EdizioneDAO edizioneDAO = new EdizioneDAO(ds);
        return edizioneDAO.doRetrieveByISBN(ISBN);
    }

    public Set<Edizione> getEdizioniByFilters(String titolo, String ISBN, String editore, String autore, String categoria, String lingua, String soloDisponibili) 
    		throws SQLException {
    	EdizioneDAO edizioneDAO = new EdizioneDAO(ds);
    	CategoriaEdizione categoriaEnum = null;
    	LinguaEdizione linguaEnum = null;
    	try {
    		if(categoria != null && !categoria.isBlank() && !categoria.equals("Tutte")) {
    			categoriaEnum = CategoriaEdizione.valueOf(categoria);
    		}
    		if(lingua != null && !lingua.isBlank() && !lingua.equals("Tutte")) {
    			linguaEnum = LinguaEdizione.valueOf(lingua);
    		}
    	} catch(IllegalArgumentException e) {
    		return new LinkedHashSet<Edizione>();
    	}
    	ArrayList<Edizione> lista = edizioneDAO.doRetrieveByFilters(titolo, ISBN, editore, autore, categoriaEnum, linguaEnum, "true".equals(soloDisponibili));
        return new LinkedHashSet<>(lista);
    }
}

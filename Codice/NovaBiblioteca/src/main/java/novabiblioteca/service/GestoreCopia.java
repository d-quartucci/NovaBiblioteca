package novabiblioteca.service;

import novabiblioteca.dao.CopiaDAO;
import novabiblioteca.dao.PrenotazioneDAO;
import novabiblioteca.dao.SospensioneDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestoreCopia {

    private CopiaDAO copiaDAO;
    private DataSource ds;


    public GestoreCopia() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/novabiblioteca");
            this.ds = ds;
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void prestaCopia(Copia copia, Lettore lettore) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (copia == null || lettore == null) throw new IllegalArgumentException("Copia e lettore sono obbligatori.");
        GestoreSospensione gestoreSospensione = new GestoreSospensione();
        if (gestoreSospensione.verificaSospensione(lettore.getCodiceFiscale())) {
            throw new IllegalStateException("Un lettore sospeso non può ricevere prestiti.");
        }
        GestoreCopia gestoreCopia = new GestoreCopia();
        //Se il lettore è registrato e la copia è riservata, cerco se il lettore è quello che l'ha prenotata
        if(copia.getStato() == StatoCopia.RISERVATA) {
        	if(!(lettore instanceof LettoreRegistrato)) {
        		throw new IllegalStateException("La copia è riservata.");
        	}
        	GestorePrenotazione gestorePrenotazione = new GestorePrenotazione();
        	Prenotazione propria = null;
        	for(Prenotazione p : gestorePrenotazione.ricercaPrenotazioni((LettoreRegistrato) lettore)) {
        		if (p.getCopiaPrenotata().equals(copia)){
        			propria = p;
        			break;
        		}
        	}
        	if(propria == null) {
        		throw new IllegalStateException("La copia è riservata a un altro lettore.");
        	}
        	gestorePrenotazione.rimuoviPrenotazione(propria);
        	//Se trovo una corrispondenza, cancello la prenotazione e modifico lo stato della copia
        	copia.setStato(StatoCopia.PRESTATA);
        } else if(copia.getStato() != StatoCopia.DISPONIBILE) {
        	throw new IllegalStateException("La copia non è disponibile.");
        }
        copia.setStato(StatoCopia.PRESTATA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public Copia aggiungiCopia(Edizione edizione) throws SQLException, IllegalArgumentException {
        if (edizione == null || edizione.getIsbn() != null) {
            throw new IllegalArgumentException("È necessaria un'edizione già presente nel catalogo.");
        }
        Copia copia = new Copia(StatoCopia.DISPONIBILE, edizione);
        copiaDAO.doSaveOrUpdate(copia);
        return copia;
    }

    public void rimuoviCopia(Copia copia) throws SQLException, IllegalArgumentException {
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

    public void riservaCopia(Copia copia, LettoreRegistrato lettore) throws SQLException, IllegalArgumentException, IllegalStateException{
        if (copia == null || lettore == null) throw new IllegalArgumentException("Copia e lettore sono obbligatori.");
        if (copia.getStato() != StatoCopia.DISPONIBILE) {
            throw new IllegalStateException("La copia non è disponibile.");
        }
        GestoreSospensione gestoreSospensione = new GestoreSospensione();
        if (gestoreSospensione.verificaSospensione(lettore.getCodiceFiscale())) {
            throw new IllegalStateException("Un lettore sospeso non può prenotare copie.");
        }
        copia.setStato(StatoCopia.RISERVATA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public void rilasciaCopia(Copia copia) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (copia == null) throw new IllegalArgumentException("Copia obbligatoria.");
        if (copia.getStato() == StatoCopia.INATTIVA) {
            throw new IllegalStateException("Una copia inattiva non può essere rilasciata.");
        }
        copia.setStato(StatoCopia.DISPONIBILE);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public Set<Copia> getCopieByEdizione(Edizione edizione) throws SQLException, IllegalArgumentException {
        if (edizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        ArrayList<Copia> lista = copiaDAO.doRetrieveByEdizione(edizione.getIsbn());
        return new LinkedHashSet<>(lista);
    }
    
    public Copia ricercaCopiaDisponibile(Edizione edizione) throws SQLException, IllegalArgumentException {
    	CopiaDAO copiaDAO = new CopiaDAO(ds);
        if (edizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        return copiaDAO.doRetrievePrimaDisponibileByEdizione(edizione.getIsbn());
    }
}

package novabiblioteca.service;

import novabiblioteca.dao.CopiaDAO;
import novabiblioteca.dao.PrenotazioneDAO;
import novabiblioteca.dao.SospensioneDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.Sospensione;
import novabiblioteca.model.StatoCopia;
import novabiblioteca.model.StatoSospensione;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestoreSospensione {

	private DataSource ds;

    public GestoreSospensione() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/novabiblioteca");
            this.ds = ds;
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public Set<Sospensione> ricercaSospensione(String codiceFiscale) throws SQLException {
    	SospensioneDAO sospensioneDAO = new SospensioneDAO(ds);
        return new LinkedHashSet<>(sospensioneDAO.doRetrieveByCodiceFiscale(codiceFiscale));
    }

    public boolean verificaSospensione(String codiceFiscale) throws SQLException {
    	SospensioneDAO sospensioneDAO = new SospensioneDAO(ds);
        return sospensioneDAO.doExistsAttivaByCodiceFiscale(codiceFiscale);
    }

    public void aggiungiSospensione(Sospensione nuovaSospensione) throws SQLException, IllegalArgumentException {
        if (nuovaSospensione == null || nuovaSospensione.getLettore() == null) {
            throw new IllegalArgumentException("La sospensione deve essere associata a un lettore.");
        }
        if (nuovaSospensione.getLettore().getCodiceFiscale() == null) {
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
        if(nuovaSospensione.getLettore() instanceof LettoreRegistrato) {
        	GestorePrenotazione gestorePrenotazione = new GestorePrenotazione();
            for (Prenotazione prenotazione : gestorePrenotazione.ricercaPrenotazioni((LettoreRegistrato) nuovaSospensione.getLettore())) {
                	gestorePrenotazione.rimuoviPrenotazione(prenotazione);
                }
            }
        SospensioneDAO sospensioneDAO = new SospensioneDAO(ds);
        sospensioneDAO.doSaveOrUpdate(nuovaSospensione);
    }
    
    
    public void revocaSospensione(Lettore lettore) throws SQLException, IllegalArgumentException, IllegalStateException {
    	
        if (lettore == null || lettore.getCodiceFiscale() == null) {
            throw new IllegalArgumentException("Lettore obbligatorio.");
        }
        
        SospensioneDAO sospensioneDAO = new SospensioneDAO(ds);

        ArrayList<Sospensione> sospensioniAttive = sospensioneDAO.doRetrieveAttiveByCodiceFiscale(lettore.getCodiceFiscale());

        if (sospensioniAttive.isEmpty()) {
            throw new IllegalStateException(
                    "Il lettore non ha sospensioni attive da revocare.");
        }

        for (Sospensione sospensione : sospensioniAttive) {
            sospensione.setStatoSospensione(StatoSospensione.REVOCATA);
            sospensioneDAO.doSaveOrUpdate(sospensione);
        }
    }
    

    //TODO: vecchio metodo, questo rendeva tutte le vecchie sospensioni REVOCATE, anche quelle terminate. Dato il commento sembra un decisione presa consapevolmente, ma l'ODD e' da modificare
//    public void revocaSospensione(Lettore lettore) throws SQLException {
//        if (lettore == null || lettore.getCodiceFiscale() == null) {
//            throw new IllegalArgumentException("Lettore obbligatorio.");
//        }
//        ArrayList<Sospensione> sospensioni = sospensioneDAO.doRetrieveByCodiceFiscale(lettore.getCodiceFiscale());
//        boolean trovataAttiva = false;
//        for (Sospensione sospensione : sospensioni) {
//            if (sospensione.getStatoSospensione() == StatoSospensione.ATTIVA) trovataAttiva = true;
//        }
//        if (!trovataAttiva) throw new IllegalStateException("Il lettore non ha sospensioni attive da revocare.");
//
//        for (Sospensione sospensione : sospensioni) {
//            // La postcondizione dell'ODD chiede che tutte le sospensioni del lettore siano REVOCATA.
//            sospensione.setStatoSospensione(StatoSospensione.REVOCATA);
//            sospensioneDAO.doSaveOrUpdate(sospensione);
//        }
//    }
    
    public int terminaSospensioniScadute() throws SQLException {
        SospensioneDAO sospensioneDAO = new SospensioneDAO(ds);
        return sospensioneDAO.doTerminaScadute();
    }
    
}

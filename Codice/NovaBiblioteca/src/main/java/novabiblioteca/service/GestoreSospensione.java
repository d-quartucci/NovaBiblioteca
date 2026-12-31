package novabiblioteca.service;

import novabiblioteca.dao.SospensioneDAO;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.Sospensione;
import novabiblioteca.model.StatoSospensione;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestoreSospensione {

	private SospensioneDAO sospensioneDAO;

    public GestoreSospensione() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/NovaBibliotecaDB");
            this.sospensioneDAO = new SospensioneDAO(ds);
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public Set<Sospensione> ricercaSospensione(String codiceFiscale) throws SQLException {
    	if(codiceFiscale == null || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
    		throw new IllegalArgumentException("Codice fiscale non valido.");
    	}
        return new LinkedHashSet<>(sospensioneDAO.doRetrieveByCodiceFiscale(codiceFiscale));
    }
    
    public Sospensione ricercaSospensioneAttiva(String codiceFiscale) throws SQLException{
    	if(codiceFiscale == null || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
    		throw new IllegalArgumentException("Codice fiscale non valido.");
    	}
    	return sospensioneDAO.doRetrieveAttivaByCodiceFiscale(codiceFiscale);
    }
    
    public Set<Sospensione> ricercaTutteSospensioni(Date data)throws SQLException {

        ArrayList<Sospensione> lista;

        if (data == null) {
            lista = sospensioneDAO.doRetrieveAll();
        } else {
            lista = sospensioneDAO.doRetrieveByData(new java.sql.Date(data.getTime()));
        }

        return new LinkedHashSet<>(lista);
    }

    public boolean verificaSospensione(String codiceFiscale) throws SQLException {
    	if(codiceFiscale == null || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
    		throw new IllegalArgumentException("Codice fiscale non valido.");
    	}
        return sospensioneDAO.doExistsAttivaByCodiceFiscale(codiceFiscale);
    }

    public void aggiungiSospensione(Sospensione nuovaSospensione) throws SQLException, IllegalArgumentException {
        if (nuovaSospensione == null || nuovaSospensione.getLettore() == null) {
            throw new IllegalArgumentException("La sospensione deve essere associata a un lettore.");
        }
        
        String codiceFiscale = nuovaSospensione.getLettore().getCodiceFiscale();
        
        if(codiceFiscale == null || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
    		throw new IllegalArgumentException("Codice fiscale non valido.");
    	}
        
        if (nuovaSospensione.getMotivazione() == null || nuovaSospensione.getMotivazione().isBlank()) {
            throw new IllegalArgumentException("La motivazione della sospensione è obbligatoria.");
        }
        
        if (nuovaSospensione.getDataInizio() == null || nuovaSospensione.getDataFine() == null
                || !nuovaSospensione.getDataFine().after(nuovaSospensione.getDataInizio())) {
            throw new IllegalArgumentException("La data di fine deve essere successiva alla data di inizio.");
        }
        
        if(sospensioneDAO.doExistsAttivaByCodiceFiscale(codiceFiscale)) {
        	throw new IllegalArgumentException("Il lettore possiede già una sospensione attiva.");
        }

        nuovaSospensione.setStatoSospensione(StatoSospensione.ATTIVA);
        
        //Rimozione delle prenotazioni del lettore
        if(nuovaSospensione.getLettore() instanceof LettoreRegistrato) {
        	GestorePrenotazione gestorePrenotazione = new GestorePrenotazione();
            for (Prenotazione prenotazione : gestorePrenotazione.ricercaPrenotazioni((LettoreRegistrato) nuovaSospensione.getLettore())) {
                	gestorePrenotazione.rimuoviPrenotazione(prenotazione);
                }
            }
        sospensioneDAO.doSaveOrUpdate(nuovaSospensione);
    }
    
    
    public void revocaSospensione(Lettore lettore) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (lettore == null || lettore.getCodiceFiscale() == null || !Lettore.isCodiceFiscaleValido(lettore.getCodiceFiscale())) {
            throw new IllegalArgumentException("Lettore non valido.");
        }

        Sospensione sospensioneAttiva = sospensioneDAO.doRetrieveAttivaByCodiceFiscale(lettore.getCodiceFiscale());
        if (sospensioneAttiva == null) {
            throw new IllegalStateException("Il lettore non ha sospensioni attive da revocare.");
        }

        sospensioneAttiva.setStatoSospensione(StatoSospensione.REVOCATA);
        sospensioneDAO.doSaveOrUpdate(sospensioneAttiva);    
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
        return sospensioneDAO.doTerminaScadute();
    }
    
}

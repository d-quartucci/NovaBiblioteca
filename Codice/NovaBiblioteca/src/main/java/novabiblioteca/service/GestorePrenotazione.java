package novabiblioteca.service;

import novabiblioteca.dao.PrenotazioneDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestorePrenotazione {

	private int giorniValidita;
	private int prenotazioniMassime;
	private PrenotazioneDAO prenotazioneDAO;
	
    public GestorePrenotazione() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/NovaBibliotecaDB");
            int giorni = (Integer) env.lookup("giorniValiditaPrenotazione");
            int prenotazioni = (Integer) env.lookup("numeroPrenotazioniMassime");

            if	(giorni <= 0) {
                throw new IllegalStateException("La durata della prenotazione deve essere positiva.");
            }
            
            if	(prenotazioni < 0) {
            	throw new IllegalStateException("Il numero di prenotazioni possibili non può essere negativo.");
            }
            
            this.giorniValidita = giorni;
            this.prenotazioniMassime = prenotazioni;
            this.prenotazioneDAO = new PrenotazioneDAO(ds);
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void aggiungiPrenotazione(Edizione edizione, LettoreRegistrato lettore) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (edizione == null || lettore == null) {
        	throw new IllegalArgumentException("Edizione e lettore sono obbligatori.");
        }
        
        if(edizione.getIsbn() == null || edizione.getIsbn().isBlank()) {
        	throw new IllegalArgumentException("ISBN dell'edizione obbligatorio.");
        }
        
        if (lettore.getCodiceFiscale() == null || lettore.getCodiceFiscale().isBlank()) {
            throw new IllegalArgumentException("Il lettore deve essere registrato.");
        }
        
        //Verifico se il lettore è sospeso
    	GestoreSospensione gestoreSospensione = new GestoreSospensione();
        if (gestoreSospensione.verificaSospensione(lettore.getCodiceFiscale())) {
            throw new IllegalStateException("Un lettore sospeso non può effettuare prenotazioni.");
        }
        //Verifico se il lettore ha un numero di prenotazioni valido
        ArrayList<Prenotazione> prenotazioni = prenotazioneDAO.doRetrieveAttiveByCodiceFiscale(lettore.getCodiceFiscale());
        if (prenotazioni.size() >= prenotazioniMassime) {
            throw new IllegalStateException("Il lettore ha già raggiunto il limite di " + prenotazioniMassime + " prenotazioni attive.");
        }
        
        //Verifico che vi sia una copia disponibile da riservare
        GestoreCopia gestoreCopia = new GestoreCopia();
        Copia copiaDaRiservare = gestoreCopia.ricercaCopiaDisponibile(edizione);
        if (copiaDaRiservare == null) {
        	throw new IllegalStateException("Non esistono copie disponibili per l'edizione richiesta.");
        }
        gestoreCopia.riservaCopia(copiaDaRiservare, lettore);
        

        Date dataInizio = new Date();
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(dataInizio);
        calendario.add(Calendar.DAY_OF_MONTH, giorniValidita);
        Date dataFine = calendario.getTime();
        Prenotazione prenotazione = new Prenotazione(dataInizio, dataFine, lettore, copiaDaRiservare);
        prenotazioneDAO.doSaveOrUpdate(prenotazione); 
    }

    public Set<Prenotazione> ricercaTuttePrenotazioni(Date data)throws SQLException {

        ArrayList<Prenotazione> lista;

        if (data == null) {
            lista = prenotazioneDAO.doRetrieveAll();
        } else {
            lista = prenotazioneDAO.doRetrieveByData(new java.sql.Date(data.getTime()));
        }

        GestoreEdizione gestoreEdizione = new GestoreEdizione();

        for (Prenotazione p : lista) {

            String isbn = p.getCopiaPrenotata()
                    .getEdizione().getIsbn();

            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);

            p.getCopiaPrenotata().setEdizione(edizione);
        }

        return new LinkedHashSet<>(lista);
    }
    
    public Set<Prenotazione> ricercaPrenotazioni(LettoreRegistrato lettore)throws SQLException, IllegalArgumentException {
        if (lettore == null || lettore.getCodiceFiscale() == null || lettore.getCodiceFiscale().isBlank()) {
        	throw new IllegalArgumentException("Lettore obbligatorio.");
        }
            
        // Recupero le prenotazioni
        ArrayList<Prenotazione> lista = prenotazioneDAO.doRetrieveAttiveByCodiceFiscale(lettore.getCodiceFiscale());

        // Creo il gestore delle edizioni
        GestoreEdizione gestoreEdizione = new GestoreEdizione();

        // Recupero l'edizione completa per ogni prenotazione
        for (Prenotazione p : lista) {
            String isbn = p.getCopiaPrenotata().getEdizione().getIsbn();
            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);
            p.getCopiaPrenotata().setEdizione(edizione);
        }
        return new LinkedHashSet<>(lista);
    }

    public boolean verificaNumeroPrenotazioni(LettoreRegistrato lettore) throws SQLException, IllegalArgumentException {
    	if (lettore == null || lettore.getCodiceFiscale() == null || lettore.getCodiceFiscale().isBlank()) {
        	throw new IllegalArgumentException("Lettore obbligatorio.");
        }
        return prenotazioneDAO.doRetrieveAttiveByCodiceFiscale(lettore.getCodiceFiscale()).size() < prenotazioniMassime;
    }

    public void rimuoviPrenotazione(Prenotazione prenotazione) throws SQLException, IllegalArgumentException, IllegalStateException {
    	//Controllo la prenotazione
    	if(prenotazione == null || prenotazione.getIdPrenotazione() <= 0 || prenotazione.getCopiaPrenotata() == null) {
    		throw new IllegalArgumentException("Prenotazione non valida.");
    	}
    	//Prendo la prenotazione attiva e la controllo
        Prenotazione corrente = prenotazioneDAO.doRetrieveAttivaByCopia(prenotazione.getCopiaPrenotata().getIdCopia());
        if (corrente == null || corrente.getIdPrenotazione() != prenotazione.getIdPrenotazione()) {
            throw new IllegalStateException("La prenotazione non risulta attiva.");
        }
        new GestoreCopia().rilasciaCopia(prenotazione.getCopiaPrenotata());
        prenotazioneDAO.doDeleteByKey(prenotazione.getIdPrenotazione());
    }
    
    //per l'autodelete delle prenotazioni scadute
    public int eliminaPrenotazioniScadute() throws SQLException {
        ArrayList<Prenotazione> prenotazioniScadute = prenotazioneDAO.doRetrieveScadute();
        GestoreCopia gestoreCopia = new GestoreCopia();
        int eliminate = 0;

        for (Prenotazione prenotazione : prenotazioniScadute) {
        	gestoreCopia.rilasciaCopia(prenotazione.getCopiaPrenotata());

            // Elimina la prenotazione scaduta.
            if (prenotazioneDAO.doDeleteByKey(prenotazione.getIdPrenotazione())) {
                eliminate++;
            }
        }
        return eliminate;
    }
    
}

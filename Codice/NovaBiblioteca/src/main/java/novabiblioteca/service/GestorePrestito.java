package novabiblioteca.service;

import novabiblioteca.dao.PrestitoDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestorePrestito {

	private PrestitoDAO prestitoDAO;
    public GestorePrestito() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/NovaBibliotecaDB");
            this.prestitoDAO = new PrestitoDAO(ds);
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void aggiungiPrestito(Prestito nuovoPrestito) throws SQLException, IllegalArgumentException, IllegalStateException {
    	if (nuovoPrestito == null || nuovoPrestito.getLettore() == null || nuovoPrestito.getCopia() == null) {
            throw new IllegalArgumentException("Prestito, lettore e copia sono obbligatori.");
        }
    	
    	String codiceFiscale = nuovoPrestito.getLettore().getCodiceFiscale();
    	
    	if(codiceFiscale == null || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
    		throw new IllegalArgumentException("Codice fiscale del lettore non valido");
    	}

        GestoreSospensione gestoreSospensione = new GestoreSospensione();
        if (gestoreSospensione.verificaSospensione(nuovoPrestito.getLettore().getCodiceFiscale())) {
            throw new IllegalStateException("Un lettore sospeso non può ricevere prestiti.");
        }

        Date oggi = new Date();
        if (nuovoPrestito.getDataInizio() == null) nuovoPrestito.setDataInizio(oggi);
        if (nuovoPrestito.getDataScadenza() == null || !nuovoPrestito.getDataScadenza().after(oggi)
                || !nuovoPrestito.getDataScadenza().after(nuovoPrestito.getDataInizio())) {
            throw new IllegalArgumentException("La data di scadenza deve essere successiva alla data di inizio.");
        }

        Copia copia = nuovoPrestito.getCopia();
        if (copia.getStato() == StatoCopia.RISERVATA) {
            if (!(nuovoPrestito.getLettore() instanceof LettoreRegistrato lettore)) {
                throw new IllegalStateException("La copia è riservata.");
            }
            GestorePrenotazione gestorePrenotazione = new GestorePrenotazione();
            Prenotazione propria = null;
            for (Prenotazione p : gestorePrenotazione.ricercaPrenotazioni(lettore)) {
                if (p.getCopiaPrenotata().getIdCopia() == copia.getIdCopia()) {
                    propria = p;
                    break;
                }
            }
            if (propria == null) {
                throw new IllegalStateException("La copia è riservata a un altro lettore.");
            }
            gestorePrenotazione.rimuoviPrenotazione(propria);
        }

        new GestoreCopia().prestaCopia(copia);

        nuovoPrestito.setIsAttiva(true);
        prestitoDAO.doSaveOrUpdate(nuovoPrestito);
    }

    public void chiudiPrestito(Prestito prestito) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (prestito == null) throw new IllegalArgumentException("Il prestito non è valido.");
        Prestito corrente = prestitoDAO.doRetrieveByKey(prestito.getIdPrestito());
        if (corrente == null) throw new IllegalArgumentException("Prestito non trovato.");
        if (!corrente.isAttiva()) throw new IllegalStateException("Il prestito è già chiuso.");
        corrente.setIsAttiva(false);
        prestitoDAO.doSaveOrUpdate(corrente);
        GestoreCopia gestoreCopia = new GestoreCopia();
        gestoreCopia.rilasciaCopia(corrente.getCopia());
    }

    public Set<Prestito> ricercaPrestiti(String codiceFiscale) throws SQLException {
        // 1. Recupero i prestiti del lettore
        ArrayList<Prestito> lista = prestitoDAO.doRetrieveByCodiceFiscale(codiceFiscale);

        // 2. Creo il gestore delle edizioni
        GestoreEdizione gestoreEdizione = new GestoreEdizione();

        // 3. Completo le informazioni delle edizioni associate
        for (Prestito p : lista) {
            String isbn = p.getCopia().getEdizione().getIsbn();
            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);
            p.getCopia().setEdizione(edizione);
        }
        // 4. Restituisco i prestiti
        return new LinkedHashSet<>(lista);
    }
    
    public Set<Prestito> ricercaTuttePrestiti(Date data)throws SQLException {

        ArrayList<Prestito> lista;

        if (data == null) {
            lista = prestitoDAO.doRetrieveAll();
        } else {
            lista = prestitoDAO.doRetrieveByData(new java.sql.Date(data.getTime()));
        }

        GestoreEdizione gestoreEdizione = new GestoreEdizione();

        for (Prestito p : lista) {

            String isbn = p.getCopia().getEdizione().getIsbn();

            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);

            p.getCopia().setEdizione(edizione);
        }

        return new LinkedHashSet<>(lista);
    }
    
    public Prestito getPrestitoById(int idPrestito) throws SQLException{
    	if(idPrestito <= 0) {
    		throw new IllegalArgumentException("ID prestito non valido.");
    	}
    	Prestito p = prestitoDAO.doRetrieveByKey(idPrestito);
        if (p != null) {
            String isbn = p.getCopia().getEdizione().getIsbn();
            p.getCopia().setEdizione(new GestoreEdizione().getEdizioneById(isbn));
        }
        return p;
    }
}

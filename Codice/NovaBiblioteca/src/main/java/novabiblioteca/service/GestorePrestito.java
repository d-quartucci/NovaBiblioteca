package novabiblioteca.service;

import novabiblioteca.dao.CopiaDAO;
import novabiblioteca.dao.PrenotazioneDAO;
import novabiblioteca.dao.PrestitoDAO;
import novabiblioteca.dao.RestituzioneDAO;
import novabiblioteca.dao.SospensioneDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.Restituzione;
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

	private DataSource ds;
    public GestorePrestito() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/novabiblioteca");
            this.ds = ds;
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void aggiungiPrestito(Prestito nuovoPrestito) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (nuovoPrestito == null || nuovoPrestito.getLettore() == null || nuovoPrestito.getCopia() == null) {
            throw new IllegalArgumentException("Prestito, lettore e copia sono obbligatori.");
        }
        
        GestoreSospensione gestoreSospensione = new GestoreSospensione();
        gestoreSospensione.verificaSospensione(nuovoPrestito.getLettore().getCodiceFiscale());

        Date oggi = new Date();
        if (nuovoPrestito.getDataInizio() == null) nuovoPrestito.setDataInizio(oggi);
        if (nuovoPrestito.getDataScadenza() == null || !nuovoPrestito.getDataScadenza().after(oggi)
                || !nuovoPrestito.getDataScadenza().after(nuovoPrestito.getDataInizio())) {
            throw new IllegalArgumentException("La data di scadenza deve essere successiva alla data di inizio.");
        }

        //prestaCopia verifica anche se la copia è disponibile o riservata
        GestoreCopia gestoreCopia = new GestoreCopia();
        gestoreCopia.prestaCopia(nuovoPrestito.getCopia(), nuovoPrestito.getLettore());

        nuovoPrestito.setIsAttiva(true);
        PrestitoDAO prestitoDAO = new PrestitoDAO(ds);
        prestitoDAO.doSaveOrUpdate(nuovoPrestito);
    }

    public void chiudiPrestito(Prestito prestito) throws SQLException, IllegalArgumentException, IllegalStateException {
    	PrestitoDAO prestitoDAO = new PrestitoDAO(ds);
        if (prestito == null) throw new IllegalArgumentException("Il prestito non è valido.");
        Prestito corrente = prestitoDAO.doRetrieveByKey(prestito.getIdPrestito());
        if (corrente == null) throw new IllegalArgumentException("Prestito non trovato.");
        if (!corrente.isAttiva()) throw new IllegalStateException("Il prestito è già chiuso.");
        corrente.setIsAttiva(false);
        prestitoDAO.doSaveOrUpdate(corrente);
        GestoreCopia gestoreCopia = new GestoreCopia();
        gestoreCopia.rilasciaCopia(prestito.getCopia());
    }

    public Set<Prestito> ricercaPrestiti(String codiceFiscale) throws SQLException {
    	PrestitoDAO prestitoDAO = new PrestitoDAO(ds);
        ArrayList<Prestito> lista = prestitoDAO.doRetrieveByCodiceFiscale(codiceFiscale);
        return new LinkedHashSet<>(lista);
    }
}

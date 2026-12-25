package novabiblioteca.service;

import novabiblioteca.dao.CopiaDAO;
import novabiblioteca.dao.PrestitoDAO;
import novabiblioteca.dao.RestituzioneDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.Restituzione;
import novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestoreRestituzione {

	private DataSource ds;
	
    public GestoreRestituzione() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/novabiblioteca");
            this.ds = ds;
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void aggiungiRestituzione(Restituzione nuovaRestituzione) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (nuovaRestituzione == null || nuovaRestituzione.getPrestito() == null) {
            throw new IllegalArgumentException("La restituzione deve essere associata a un prestito.");
        }
        GestorePrestito gestorePrestito = new GestorePrestito();
        gestorePrestito.chiudiPrestito(nuovaRestituzione.getPrestito());

        Date dataRestituzione = nuovaRestituzione.getDataRestituzione();
        if (dataRestituzione == null) {
            dataRestituzione = new Date();
            nuovaRestituzione.setDataRestituzione(dataRestituzione);
        }
        nuovaRestituzione.setGiorniRitardoRestituzione(calcolaRitardo(nuovaRestituzione.getPrestito().getDataScadenza(), dataRestituzione));
    }

    public int calcolaRitardo(Date dataScadenza, Date dataCorrente) throws IllegalArgumentException {
        if (dataScadenza == null || dataCorrente == null) {
            throw new IllegalArgumentException("Le date sono obbligatorie.");
        }
        ZoneId zona = ZoneId.systemDefault();
        LocalDate scadenza = java.time.Instant.ofEpochMilli(dataScadenza.getTime()).atZone(zona).toLocalDate();
        LocalDate restituzione = java.time.Instant.ofEpochMilli(dataCorrente.getTime()).atZone(zona).toLocalDate();
        return (int) Math.max(0, ChronoUnit.DAYS.between(scadenza, restituzione));
    }

    public Set<Restituzione> ricercaRestituzione(String codiceFiscale) throws SQLException {
    	RestituzioneDAO restituzioneDAO = new RestituzioneDAO(ds);
        ArrayList<Restituzione> lista = restituzioneDAO.doRetrieveByCodiceFiscale(codiceFiscale);
        return new LinkedHashSet<>(lista);
    }
}

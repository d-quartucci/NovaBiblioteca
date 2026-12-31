package novabiblioteca.service;

import novabiblioteca.dao.RestituzioneDAO;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.Restituzione;
import java.sql.SQLException;
import java.time.Instant;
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

	private RestituzioneDAO restituzioneDAO;
	
    public GestoreRestituzione() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/NovaBibliotecaDB");
            this.restituzioneDAO = new RestituzioneDAO(ds);
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void aggiungiRestituzione(Restituzione nuovaRestituzione) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (nuovaRestituzione == null || nuovaRestituzione.getPrestito() == null) {
            throw new IllegalArgumentException("La restituzione deve essere associata a un prestito.");
        }

        Date dataRestituzione = nuovaRestituzione.getDataRestituzione();
        if (dataRestituzione == null) {
            dataRestituzione = new Date();
            nuovaRestituzione.setDataRestituzione(dataRestituzione);
        }
        
        nuovaRestituzione.setGiorniRitardoRestituzione(calcolaRitardo(nuovaRestituzione.getPrestito().getDataScadenza(), dataRestituzione));
        GestorePrestito gestorePrestito = new GestorePrestito();
        gestorePrestito.chiudiPrestito(nuovaRestituzione.getPrestito());
        restituzioneDAO.doSaveOrUpdate(nuovaRestituzione);
    }

    public int calcolaRitardo(Date dataScadenza, Date dataRestituzione) throws IllegalArgumentException {
        if (dataScadenza == null || dataRestituzione == null) {
            throw new IllegalArgumentException("Le date sono obbligatorie.");
        }
        ZoneId zona = ZoneId.systemDefault();
        LocalDate scadenza = Instant.ofEpochMilli(dataScadenza.getTime()).atZone(zona).toLocalDate();
        LocalDate restituzione = Instant.ofEpochMilli(dataRestituzione.getTime()).atZone(zona).toLocalDate();
        return (int) Math.max(0, ChronoUnit.DAYS.between(scadenza, restituzione));
    }

    public Set<Restituzione> ricercaRestituzione(String codiceFiscale) throws SQLException {

        if (codiceFiscale == null || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
            throw new IllegalArgumentException("Codice fiscale non valido.");
        }
        
        GestorePrestito gestorePrestito = new GestorePrestito();
        GestoreEdizione gestoreEdizione = new GestoreEdizione();
        
        // 1. Recupero tutti i prestiti associati al lettore
        Set<Prestito> prestiti = gestorePrestito.ricercaPrestiti(codiceFiscale);

        // 2. Creo l'insieme delle restituzioni
        Set<Restituzione> restituzioni = new LinkedHashSet<>();

        // 3. Per ogni prestito cerco la relativa restituzione
        for (Prestito p : prestiti) {
            String isbn = p.getCopia().getEdizione().getIsbn();
            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);
            p.getCopia().setEdizione(edizione);
            
            Restituzione restituzione = restituzioneDAO.doRetrieveByPrestitoId(p.getIdPrestito());
 
            // 4. Se esiste, la aggiungo all'insieme
            if (restituzione != null) {
            	restituzione.setPrestito(p);
                restituzioni.add(restituzione);
            }
        }
        // 5. Restituisco le restituzioni trovate
        return restituzioni;
    }
    
    public Set<Restituzione> ricercaTutteRestituzioni(Date data) throws SQLException {
        ArrayList<Restituzione> lista;

        if (data == null) {
            lista = restituzioneDAO.doRetrieveAll();
        } else {
            lista = restituzioneDAO.doRetrieveByData(new java.sql.Date(data.getTime()));
        }

        GestoreEdizione gestoreEdizione = new GestoreEdizione();
        for (Restituzione r : lista) {
            String isbn = r.getPrestito().getCopia().getEdizione().getIsbn();
            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);
            r.getPrestito().getCopia().setEdizione(edizione);
        }

        return new LinkedHashSet<>(lista);
    }
}

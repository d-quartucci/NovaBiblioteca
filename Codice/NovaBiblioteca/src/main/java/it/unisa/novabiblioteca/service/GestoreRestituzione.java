package it.unisa.novabiblioteca.service;

import it.unisa.novabiblioteca.dao.CopiaDAO;
import it.unisa.novabiblioteca.dao.PrestitoDAO;
import it.unisa.novabiblioteca.dao.RestituzioneDAO;
import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Prestito;
import it.unisa.novabiblioteca.model.Restituzione;
import it.unisa.novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.sql.DataSource;

public class GestoreRestituzione {

    private RestituzioneDAO restituzioneDAO;
    private PrestitoDAO prestitoDAO;
    private CopiaDAO copiaDAO;

    public GestoreRestituzione(DataSource ds) {
        this.restituzioneDAO = new RestituzioneDAO(ds);
        this.prestitoDAO = new PrestitoDAO(ds);
        this.copiaDAO = new CopiaDAO(ds);
    }

    public void aggiungiRestituzione(Restituzione nuovaRestituzione) throws SQLException {
        if (nuovaRestituzione == null || nuovaRestituzione.getPrestito() == null) {
            throw new IllegalArgumentException("La restituzione deve essere associata a un prestito.");
        }
        Prestito prestito = prestitoDAO.doRetrieveByKey(nuovaRestituzione.getPrestito().getIdPrestito());
        if (prestito == null) throw new IllegalArgumentException("Prestito non trovato.");
        if (!prestito.isAttiva()) throw new IllegalStateException("Il prestito è già chiuso.");
        if (restituzioneDAO.doRetrieveByPrestitoId(prestito.getIdPrestito()) != null) {
            throw new IllegalStateException("Il prestito ha già una restituzione registrata.");
        }
        if (prestito.getDataScadenza() == null) throw new IllegalStateException("Data di scadenza del prestito mancante.");

        Date dataRestituzione = nuovaRestituzione.getDataRestituzione();
        if (dataRestituzione == null) {
            dataRestituzione = new Date();
            nuovaRestituzione.setDataRestituzione(dataRestituzione);
        }
        nuovaRestituzione.setGiorniRitardoRestituzioni(calcolaRitardo(prestito.getDataScadenza(), dataRestituzione));
        nuovaRestituzione.setPrestito(prestito);

        // La restituzione chiude il prestito e libera la copia, come indicato nell'ODD.
        prestito.setIsAttiva(false);
        nuovaRestituzione.setPrestito(prestito);
        restituzioneDAO.doSaveOrUpdate(nuovaRestituzione);
        prestitoDAO.doSaveOrUpdate(prestito);
        Copia copia = copiaDAO.doRetrieveByKey(prestito.getCopia().getIdCopia());
        if (copia != null) {
            copia.setStato(StatoCopia.DISPONIBILE);
            copiaDAO.doSaveOrUpdate(copia);
        }
    }

    public int calcolaRitardo(Date dataScadenza, Date dataCorrente) {
        if (dataScadenza == null || dataCorrente == null) {
            throw new IllegalArgumentException("Le date sono obbligatorie.");
        }
        ZoneId zona = ZoneId.systemDefault();
        LocalDate scadenza = java.time.Instant.ofEpochMilli(dataScadenza.getTime()).atZone(zona).toLocalDate();
        LocalDate restituzione = java.time.Instant.ofEpochMilli(dataCorrente.getTime()).atZone(zona).toLocalDate();
        return (int) Math.max(0, ChronoUnit.DAYS.between(scadenza, restituzione));
    }

    public Set<Restituzione> ricercaRestituzione(String codiceFiscale) throws SQLException {
        ArrayList<Restituzione> lista = restituzioneDAO.doRetrieveByCodiceFiscale(codiceFiscale);
        return new LinkedHashSet<>(lista);
    }
}

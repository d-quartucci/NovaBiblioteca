package novabiblioteca.service;

import novabiblioteca.dao.CopiaDAO;
import novabiblioteca.dao.PrenotazioneDAO;
import novabiblioteca.dao.SospensioneDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.sql.DataSource;

public class GestorePrenotazione {

    private static final int MASSIMO_PRENOTAZIONI = 3;
    private PrenotazioneDAO prenotazioneDAO;
    private CopiaDAO copiaDAO;
    private SospensioneDAO sospensioneDAO;
    private int giorniValiditaPrenotazione;

    /**
     * La durata non è indicata nell'ODD: viene passata dalla configurazione
     * dell'applicazione, senza imporre un numero di giorni non documentato.
     */
    public GestorePrenotazione(DataSource ds, int giorniValiditaPrenotazione) {
        if (giorniValiditaPrenotazione <= 0) {
            throw new IllegalArgumentException("La durata della prenotazione deve essere positiva.");
        }
        this.prenotazioneDAO = new PrenotazioneDAO(ds);
        this.copiaDAO = new CopiaDAO(ds);
        this.sospensioneDAO = new SospensioneDAO(ds);
        this.giorniValiditaPrenotazione = giorniValiditaPrenotazione;
    }

    public void aggiungiPrenotazione(Edizione edizione, LettoreRegistrato lettore) throws SQLException {
        if (edizione == null || lettore == null) throw new IllegalArgumentException("Edizione e lettore sono obbligatori.");
        if (lettore.getId() == null || lettore.getCodiceFiscale() == null || lettore.getCodiceFiscale().isBlank()) {
            throw new IllegalArgumentException("Il lettore deve essere registrato.");
        }
        if (sospensioneDAO.doExistsAttivaByCodiceFiscale(lettore.getCodiceFiscale())) {
            throw new IllegalStateException("Un lettore sospeso non può effettuare prenotazioni.");
        }
        ArrayList<Prenotazione> prenotazioni = prenotazioneDAO.doRetrieveAttiveByCodiceFiscale(lettore.getCodiceFiscale());
        if (prenotazioni.size() >= MASSIMO_PRENOTAZIONI) {
            throw new IllegalStateException("Il lettore ha già raggiunto il limite di 3 prenotazioni attive.");
        }
        Copia copia = copiaDAO.doRetrievePrimaDisponibileByEdizione(edizione.getIdEdizione());
        if (copia == null) throw new IllegalStateException("Non esistono copie disponibili per l'edizione richiesta.");

        Date dataInizio = new Date();
        Calendar calendario = Calendar.getInstance();
        calendario.setTime(dataInizio);
        calendario.add(Calendar.DAY_OF_MONTH, giorniValiditaPrenotazione);
        Date dataFine = calendario.getTime();
        Prenotazione prenotazione = new Prenotazione(dataInizio, dataFine, lettore, copia);

        copia.setStato(StatoCopia.RISERVATA);
        copiaDAO.doSaveOrUpdate(copia);
        prenotazioneDAO.doSaveOrUpdate(prenotazione);
    }

    public Set<Prenotazione> ricercaPrenotazioni(LettoreRegistrato lettore) throws SQLException {
        if (lettore == null) throw new IllegalArgumentException("Lettore obbligatorio.");
        return new LinkedHashSet<>(prenotazioneDAO.doRetrieveAttiveByCodiceFiscale(lettore.getCodiceFiscale()));
    }

    public boolean verificaNumeroPrenotazioni(LettoreRegistrato lettore) throws SQLException {
        if (lettore == null) throw new IllegalArgumentException("Lettore obbligatorio.");
        return prenotazioneDAO.doRetrieveAttiveByCodiceFiscale(lettore.getCodiceFiscale()).size() < MASSIMO_PRENOTAZIONI;
    }

    public void rimuoviPrenotazione(Prenotazione prenotazione) throws SQLException {
        if (prenotazione == null || prenotazione.getCopiaPrenotata() == null) {
            throw new IllegalArgumentException("Prenotazione e copia associata sono obbligatorie.");
        }
        Prenotazione corrente = prenotazioneDAO.doRetrieveAttivaByCopia(prenotazione.getCopiaPrenotata().getIdCopia());
        if (corrente == null || corrente.getIdPrenotazione() != prenotazione.getIdPrenotazione()) {
            throw new IllegalStateException("La prenotazione non risulta attiva.");
        }
        Copia copia = copiaDAO.doRetrieveByKey(prenotazione.getCopiaPrenotata().getIdCopia());
        if (copia == null || copia.getStato() != StatoCopia.RISERVATA) {
            throw new IllegalStateException("La copia non risulta riservata.");
        }
        prenotazioneDAO.doDeleteByKey(prenotazione.getIdPrenotazione());
        copia.setStato(StatoCopia.DISPONIBILE);
        copiaDAO.doSaveOrUpdate(copia);
    }
    
    //per l'autodelete delle prenotazioni scadute
    public int eliminaPrenotazioniScadute() throws SQLException {
        ArrayList<Prenotazione> prenotazioniScadute =
                prenotazioneDAO.doRetrieveScadute();

        int eliminate = 0;

        for (Prenotazione prenotazione : prenotazioniScadute) {
            Copia copia = prenotazione.getCopiaPrenotata();
            
            // Libera la copia, se è ancora riservata.
            if (copia != null && copia.getStato() == StatoCopia.RISERVATA) {
                copia.setStato(StatoCopia.DISPONIBILE);
                copiaDAO.doSaveOrUpdate(copia);
            }

            // Elimina la prenotazione scaduta.
            if (prenotazioneDAO.doDeleteByKey(
                    prenotazione.getIdPrenotazione())) {
                eliminate++;
            }
        }
        return eliminate;
    }
    
}

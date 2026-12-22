package novabiblioteca.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idPrenotazione;
    private Date dataInizio;
    private Date dataFine;
    private LettoreRegistrato prenotante;
    private Copia copiaPrenotata;

    public Prenotazione() {
    }

    public Prenotazione(int idPrenotazione, Date dataInizio, Date dataFine) {
        this.idPrenotazione = idPrenotazione;
        this.dataInizio = dataInizio == null ? null : new Date(dataInizio.getTime());
        this.dataFine = dataFine == null ? null : new Date(dataFine.getTime());
    }

    public Prenotazione(Date dataInizio, Date dataFine) {
        this.dataInizio = dataInizio == null ? null : new Date(dataInizio.getTime());
        this.dataFine = dataFine == null ? null : new Date(dataFine.getTime());
    }

    public Prenotazione(Date dataInizio, Date dataFine,
                        LettoreRegistrato prenotante, Copia copiaPrenotata) {
        this(dataInizio, dataFine);
        this.prenotante = prenotante;
        this.copiaPrenotata = copiaPrenotata;
    }

    public int getIdPrenotazione() {
        return idPrenotazione;
    }

    public void setIdPrenotazione(int idPrenotazione) {
        this.idPrenotazione = idPrenotazione;
    }

    public Date getDataInizio() {
        return dataInizio == null ? null : new Date(dataInizio.getTime());
    }

    public void setDataInizio(Date dataInizio) {
        this.dataInizio = dataInizio == null ? null : new Date(dataInizio.getTime());
    }

    public Date getDataFine() {
        return dataFine == null ? null : new Date(dataFine.getTime());
    }

    public void setDataFine(Date dataFine) {
        this.dataFine = dataFine == null ? null : new Date(dataFine.getTime());
    }

    public LettoreRegistrato getPrenotante() {
        return prenotante;
    }

    public void setPrenotante(LettoreRegistrato prenotante) {
        this.prenotante = prenotante;
    }

    /** Metodi alias per non rompere eventuali riferimenti al precedente nome errato. */
    @Deprecated
    public LettoreRegistrato getPrenotatnte() {
        return getPrenotante();
    }

    @Deprecated
    public void setPrenotatnte(LettoreRegistrato prenotatnte) {
        setPrenotante(prenotatnte);
    }

    public Copia getCopiaPrenotata() {
        return copiaPrenotata;
    }

    public void setCopiaPrenotata(Copia copiaPrenotata) {
        this.copiaPrenotata = copiaPrenotata;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPrenotazione, dataInizio, dataFine, prenotante, copiaPrenotata);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Prenotazione other = (Prenotazione) obj;
        return idPrenotazione == other.idPrenotazione
                && Objects.equals(dataInizio, other.dataInizio)
                && Objects.equals(dataFine, other.dataFine)
                && Objects.equals(prenotante, other.prenotante)
                && Objects.equals(copiaPrenotata, other.copiaPrenotata);
    }

    @Override
    public String toString() {
        return "Prenotazione{idPrenotazione=" + idPrenotazione
                + ", dataInizio=" + dataInizio
                + ", dataFine=" + dataFine
                + ", idLettore=" + (prenotante == null ? null : prenotante.getCodiceFiscale())
                + ", idCopia=" + (copiaPrenotata == null ? null : copiaPrenotata.getIdCopia()) + '}';
    }
}

package novabiblioteca.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Prestito implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idPrestito;
    private Date dataInizio;
    private Date dataScadenza;
    private boolean attiva;
    private Lettore lettore;
    private AccountOperatore registratoDa;
    private Copia copia;
    private Restituzione restituzione;

    public Prestito() {
    }

    public Prestito(Date dataInizio, Date dataScadenza, boolean attiva, Lettore lettore) {
        this.dataInizio = dataInizio == null ? null : new Date(dataInizio.getTime());
        this.dataScadenza = dataScadenza == null ? null : new Date(dataScadenza.getTime());
        this.attiva = attiva;
        this.lettore = lettore;
    }

    public Prestito(int idPrestito, Date dataInizio, Date dataScadenza,
                    boolean attiva, Lettore lettore) {
        this(dataInizio, dataScadenza, attiva, lettore);
        this.idPrestito = idPrestito;
    }

    public int getIdPrestito() {
        return idPrestito;
    }

    public void setIdPrestito(int idPrestito) {
        this.idPrestito = idPrestito;
    }

    public Date getDataInizio() {
        return dataInizio == null ? null : new Date(dataInizio.getTime());
    }

    public void setDataInizio(Date dataInizio) {
        this.dataInizio = dataInizio == null ? null : new Date(dataInizio.getTime());
    }

    public Date getDataScadenza() {
        return dataScadenza == null ? null : new Date(dataScadenza.getTime());
    }

    public void setDataScadenza(Date dataScadenza) {
        this.dataScadenza = dataScadenza == null ? null : new Date(dataScadenza.getTime());
    }

    public boolean isAttiva() {
        return attiva;
    }

    /** Alias per compatibilità con il getter precedente. */
    public boolean isIsAttiva() {
        return isAttiva();
    }

    public void setIsAttiva(boolean attiva) {
        this.attiva = attiva;
    }

    public Lettore getLettore() {
        return lettore;
    }

    public void setLettore(Lettore lettore) {
        this.lettore = lettore;
    }

    public Copia getCopia() {
        return copia;
    }

    public void setCopia(Copia copia) {
        this.copia = copia;
    }

    public Restituzione getRestituzione() {
        return restituzione;
    }

    public void setRestituzione(Restituzione restituzione) {
        this.restituzione = restituzione;
    }

    public AccountOperatore getRegistratoDa() {
        return registratoDa;
    }

    public void setRegistratoDa(AccountOperatore registratoDa) {
        this.registratoDa = registratoDa;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPrestito, dataInizio, dataScadenza, attiva, lettore, registratoDa);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Prestito other = (Prestito) obj;
        return idPrestito == other.idPrestito
                && attiva == other.attiva
                && Objects.equals(dataInizio, other.dataInizio)
                && Objects.equals(dataScadenza, other.dataScadenza)
                && Objects.equals(lettore, other.lettore)
                && Objects.equals(registratoDa, other.registratoDa);
    }

    @Override
    public String toString() {
        return "Prestito{idPrestito=" + idPrestito
                + ", dataInizio=" + dataInizio
                + ", dataScadenza=" + dataScadenza
                + ", attiva=" + attiva
                + ", idLettore=" + (lettore == null ? null : lettore.getCodiceFiscale()) + '}';
    }
}

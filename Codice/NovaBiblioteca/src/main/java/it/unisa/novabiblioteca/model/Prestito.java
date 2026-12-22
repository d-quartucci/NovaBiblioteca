package it.unisa.novabiblioteca.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Prestito implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idPrestito;
    private Date dataInizio;
    private Date dataScadenza;
    private boolean isAttiva;
    private Lettore lettore;
    private AccountOperatore sospesoDa;

    public Prestito() {
    }

    public Prestito(Date dataInizio, Date dataScadenza, boolean attiva, Lettore lettore) {
        setDataInizio(dataInizio);
        setDataScadenza(dataScadenza);
        this.isAttiva = attiva;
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
        return isAttiva;
    }

    /** Alias per compatibilità con il getter precedente. */
    public boolean isIsAttiva() {
        return isAttiva();
    }

    public void setIsAttiva(boolean attiva) {
        this.isAttiva = attiva;
    }

    public Lettore getLettore() {
        return lettore;
    }

    public void setLettore(Lettore lettore) {
        this.lettore = lettore;
    }

    public AccountOperatore getSospesoDa() {
        return sospesoDa;
    }

    public void setSospesoDa(AccountOperatore sospesoDa) {
        this.sospesoDa = sospesoDa;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idPrestito, dataInizio, dataScadenza, isAttiva, lettore, sospesoDa);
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
                && isAttiva == other.isAttiva
                && Objects.equals(dataInizio, other.dataInizio)
                && Objects.equals(dataScadenza, other.dataScadenza)
                && Objects.equals(lettore, other.lettore)
                && Objects.equals(sospesoDa, other.sospesoDa);
    }

    @Override
    public String toString() {
        return "Prestito{idPrestito=" + idPrestito
                + ", dataInizio=" + dataInizio
                + ", dataScadenza=" + dataScadenza
                + ", attiva=" + isAttiva
                + ", idLettore=" + (lettore == null ? null : lettore.getId()) + '}';
    }
}

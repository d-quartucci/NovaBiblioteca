package it.unisa.novabiblioteca.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Restituzione implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idRestituzione;
    private Date dataRestituzione;
    private int giorniRitardoRestituzioni;
    private AccountOperatore sospesoDa;
    private Prestito prestito;

    public Restituzione() {
    }

    public Restituzione(int idRestituzione, Date dataRestituzione, int giorniRitardoRestituzioni) {
        this(dataRestituzione, giorniRitardoRestituzioni);
        this.idRestituzione = idRestituzione;
    }

    public Restituzione(Date dataRestituzione, int giorniRitardoRestituzioni) {
        this.dataRestituzione = dataRestituzione == null
                ? null : new Date(dataRestituzione.getTime());
        this.giorniRitardoRestituzioni = giorniRitardoRestituzioni;
    }

    public int getIdRestituzione() {
        return idRestituzione;
    }

    public void setIdRestituzione(int idRestituzione) {
        this.idRestituzione = idRestituzione;
    }

    /** Alias per compatibilità con il precedente identificatore scritto male. */
    @Deprecated
    public int getIdRestituzoine() {
        return getIdRestituzione();
    }

    @Deprecated
    public void setIdRestituzoine(int idRestituzoine) {
        setIdRestituzione(idRestituzoine);
    }

    public Date getDataRestituzione() {
        return dataRestituzione == null ? null : new Date(dataRestituzione.getTime());
    }

    public void setDataRestituzione(Date dataRestituzione) {
        this.dataRestituzione = dataRestituzione == null
                ? null : new Date(dataRestituzione.getTime());
    }

    public int getGiorniRitardoRestituzioni() {
        return giorniRitardoRestituzioni;
    }

    public void setGiorniRitardoRestituzioni(int giorniRitardoRestituzioni) {
        this.giorniRitardoRestituzioni = giorniRitardoRestituzioni;
    }

    public AccountOperatore getSospesoDa() {
        return sospesoDa;
    }

    public void setSospesoDa(AccountOperatore sospesoDa) {
        this.sospesoDa = sospesoDa;
    }

    public Prestito getPrestito() {
        return prestito;
    }

    public void setPrestito(Prestito prestito) {
        this.prestito = prestito;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRestituzione, dataRestituzione,
                giorniRitardoRestituzioni, sospesoDa);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Restituzione other = (Restituzione) obj;
        return idRestituzione == other.idRestituzione
                && giorniRitardoRestituzioni == other.giorniRitardoRestituzioni
                && Objects.equals(dataRestituzione, other.dataRestituzione)
                && Objects.equals(sospesoDa, other.sospesoDa);
    }

    @Override
    public String toString() {
        return "Restituzione{idRestituzione=" + idRestituzione
                + ", dataRestituzione=" + dataRestituzione
                + ", giorniRitardoRestituzioni=" + giorniRitardoRestituzioni + '}';
    }
}

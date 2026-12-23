package novabiblioteca.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Restituzione implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idRestituzione;
    private Date dataRestituzione;
    private int giorniRitardoRestituzione;
    private AccountOperatore registrataDa;
    private Prestito prestito;

    public Restituzione() {
    }

    public Restituzione(int idRestituzione, Date dataRestituzione, int giorniRitardoRestituzione) {
        this(dataRestituzione, giorniRitardoRestituzione);
        this.idRestituzione = idRestituzione;
    }

    public Restituzione(Date dataRestituzione, int giorniRitardoRestituzione) {
        this.dataRestituzione = dataRestituzione == null
                ? null : new Date(dataRestituzione.getTime());
        this.giorniRitardoRestituzione = giorniRitardoRestituzione;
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

    public int getGiorniRitardoRestituzione() {
        return giorniRitardoRestituzione;
    }

    public void setGiorniRitardoRestituzione(int giorniRitardoRestituzione) {
        this.giorniRitardoRestituzione = giorniRitardoRestituzione;
    }

    public AccountOperatore getRegistrataDa() {
        return registrataDa;
    }

    public void setRegistrataDa(AccountOperatore registrataDa) {
        this.registrataDa = registrataDa;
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
                giorniRitardoRestituzione, registrataDa);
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
                && giorniRitardoRestituzione == other.giorniRitardoRestituzione
                && Objects.equals(dataRestituzione, other.dataRestituzione)
                && Objects.equals(registrataDa, other.registrataDa);
    }

    @Override
    public String toString() {
        return "Restituzione{idRestituzione=" + idRestituzione
                + ", dataRestituzione=" + dataRestituzione
                + ", giorniRitardoRestituzione=" + giorniRitardoRestituzione + '}';
    }
}

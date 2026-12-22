package it.unisa.novabiblioteca.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

public class Sospensione implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idSospensione;
    private Date dataRestituzione;
    private String motivazione;
    private Date dataFine;
    private StatoSospensione statoSospensione;
    private AccountOperatore sospesoDa;
    private Lettore lettore;
    private Date dataInizio;

    public Sospensione() {
    }

    public Sospensione(int idSospensione, Date dataRestituzione, String motivazione,
                       Date dataFine, StatoSospensione statoSospensione) {
        this(dataRestituzione, motivazione, dataFine, statoSospensione);
        this.idSospensione = idSospensione;
    }

    public Sospensione(Date dataRestituzione, String motivazione,
                       Date dataFine, StatoSospensione statoSospensione) {
        this.dataRestituzione = dataRestituzione == null
                ? null : new Date(dataRestituzione.getTime());
        this.motivazione = motivazione;
        this.dataFine = dataFine == null ? null : new Date(dataFine.getTime());
        this.statoSospensione = statoSospensione;
    }

    public int getIdSospensione() {
        return idSospensione;
    }

    public void setIdSospensione(int idSospensione) {
        this.idSospensione = idSospensione;
    }

    public Lettore getLettore() {
        return lettore;
    }

    public void setLettore(Lettore lettore) {
        this.lettore = lettore;
    }

    public Date getDataInizio() {
        return dataInizio == null ? null : new Date(dataInizio.getTime());
    }

    public void setDataInizio(Date dataInizio) {
        this.dataInizio = dataInizio == null ? null : new Date(dataInizio.getTime());
    }

    public Date getDataRestituzione() {
        return dataRestituzione == null ? null : new Date(dataRestituzione.getTime());
    }

    public void setDataRestituzione(Date dataRestituzione) {
        this.dataRestituzione = dataRestituzione == null
                ? null : new Date(dataRestituzione.getTime());
    }

    public String getMotivazione() {
        return motivazione;
    }

    public void setMotivazione(String motivazione) {
        this.motivazione = motivazione;
    }

    public Date getDataFine() {
        return dataFine == null ? null : new Date(dataFine.getTime());
    }

    public void setDataFine(Date dataFine) {
        this.dataFine = dataFine == null ? null : new Date(dataFine.getTime());
    }

    public StatoSospensione getStatoSospensione() {
        return statoSospensione;
    }

    public void setStatoSospensione(StatoSospensione statoSospensione) {
        this.statoSospensione = statoSospensione;
    }

    public AccountOperatore getSospesoDa() {
        return sospesoDa;
    }

    public void setSospesoDa(AccountOperatore sospesoDa) {
        this.sospesoDa = sospesoDa;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSospensione, dataRestituzione, motivazione,
                dataFine, statoSospensione, sospesoDa);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Sospensione other = (Sospensione) obj;
        return idSospensione == other.idSospensione
                && Objects.equals(dataRestituzione, other.dataRestituzione)
                && Objects.equals(motivazione, other.motivazione)
                && Objects.equals(dataFine, other.dataFine)
                && statoSospensione == other.statoSospensione
                && Objects.equals(sospesoDa, other.sospesoDa);
    }

    @Override
    public String toString() {
        return "Sospensione{idSospensione=" + idSospensione
                + ", dataRestituzione=" + dataRestituzione
                + ", motivazione='" + motivazione + '\''
                + ", dataFine=" + dataFine
                + ", statoSospensione=" + statoSospensione + '}';
    }
}

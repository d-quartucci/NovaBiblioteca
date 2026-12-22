package it.unisa.novabiblioteca.model;

import java.io.Serializable;
import java.util.Objects;

/** Singola copia fisica associata a un'edizione. */
public class Copia implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idCopia;
    private StatoCopia stato;
    private Edizione edizione;

    public Copia() {
    }

    public Copia(int idCopia, StatoCopia stato, Edizione edizione) {
        this.idCopia = idCopia;
        this.stato = stato;
        this.edizione = edizione;
    }

    public Copia(StatoCopia stato, Edizione edizione) {
        this.stato = stato;
        this.edizione = edizione;
    }

    public int getIdCopia() {
        return idCopia;
    }

    public void setIdCopia(int idCopia) {
        this.idCopia = idCopia;
    }

    public StatoCopia getStato() {
        return stato;
    }

    public void setStato(StatoCopia stato) {
        this.stato = stato;
    }

    public Edizione getEdizione() {
        return edizione;
    }

    public void setEdizione(Edizione edizione) {
        this.edizione = edizione;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idCopia, stato, edizione);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Copia other = (Copia) obj;
        return idCopia == other.idCopia
                && stato == other.stato
                && Objects.equals(edizione, other.edizione);
    }

    @Override
    public String toString() {
        return "Copia{idCopia=" + idCopia + ", stato=" + stato
                + ", idEdizione=" + (edizione == null ? null : edizione.getIdEdizione()) + '}';
    }
}

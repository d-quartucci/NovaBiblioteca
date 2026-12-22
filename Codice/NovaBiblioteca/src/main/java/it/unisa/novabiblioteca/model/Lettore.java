package it.unisa.novabiblioteca.model;

import java.io.Serializable;
import java.util.Objects;

/** Dati anagrafici minimi condivisi dai lettori. */
public class Lettore implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String codiceFiscale;

    public Lettore() {
    }

    public Lettore(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public Lettore(Long id, String codiceFiscale) {
        this.id = id;
        this.codiceFiscale = codiceFiscale;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    @Override
    public String toString() {
        return "Lettore{id=" + id + ", codiceFiscale='" + codiceFiscale + "'}";
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id, codiceFiscale);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Lettore other = (Lettore) obj;
        return Objects.equals(id, other.id)
                && Objects.equals(codiceFiscale, other.codiceFiscale);
    }
}

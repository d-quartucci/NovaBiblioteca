package novabiblioteca.model;

import java.io.Serializable;
import java.util.Objects;

public class Lettore implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id; //TODO: risolvere conflitto, usiamo gli int per gli id nell'object model ma qui usiamo un long
    private String codiceFiscale;

    public Lettore() {
    }

    public Lettore(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Lettore{codiceFiscale=" + codiceFiscale + "'}";
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), codiceFiscale);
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
        return Objects.equals(codiceFiscale, other.codiceFiscale);
    }
}
package novabiblioteca.model;

import java.io.Serializable;
import java.util.Objects;

public class Lettore implements Serializable {

    private static final long serialVersionUID = 1L;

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
    
    public static boolean isCodiceFiscaleValido(String codiceFiscale) {
        return codiceFiscale != null && codiceFiscale.matches("[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]");
    }
}
package it.unisa.novabiblioteca.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class Edizione implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idEdizione;
    private String isbn;
    private String titolo;
    private ArrayList<String> autore = new ArrayList<>();
    private String lingua;
    private ArrayList<String> categoria = new ArrayList<>();
    private Date dataPubblicazione;
    private String editore;

    public Edizione() {
    }

    public Edizione(int idEdizione, String isbn, String titolo,
                    List<String> autore, String lingua, List<String> categoria,
                    Date dataPubblicazione, String editore) {
        this(isbn, titolo, autore, lingua, categoria, dataPubblicazione, editore);
        this.idEdizione = idEdizione;
    }

    public Edizione(String isbn, String titolo, List<String> autore,
                    String lingua, List<String> categoria,
                    Date dataPubblicazione, String editore) {
        this.isbn = isbn;
        this.titolo = titolo;
        this.autore = autore == null ? new ArrayList<>() : new ArrayList<>(autore);
        this.lingua = lingua;
        this.categoria = categoria == null ? new ArrayList<>() : new ArrayList<>(categoria);
        this.dataPubblicazione = dataPubblicazione == null
                ? null : new Date(dataPubblicazione.getTime());
        this.editore = editore;
    }

    public int getIdEdizione() {
        return idEdizione;
    }

    public void setIdEdizione(int idEdizione) {
        this.idEdizione = idEdizione;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    public List<String> getAutore() {
        return new ArrayList<>(autore);
    }

    public void setAutore(List<String> autore) {
        this.autore = autore == null ? new ArrayList<>() : new ArrayList<>(autore);
    }

    public String getLingua() {
        return lingua;
    }

    public void setLingua(String lingua) {
        this.lingua = lingua;
    }

    public List<String> getCategoria() {
        return new ArrayList<>(categoria);
    }

    public void setCategoria(List<String> categoria) {
        this.categoria = categoria == null ? new ArrayList<>() : new ArrayList<>(categoria);
    }

    public Date getDataPubblicazione() {
        return dataPubblicazione == null ? null : new Date(dataPubblicazione.getTime());
    }

    public void setDataPubblicazione(Date dataPubblicazione) {
        this.dataPubblicazione = dataPubblicazione == null
                ? null : new Date(dataPubblicazione.getTime());
    }

    public String getEditore() {
        return editore;
    }

    public void setEditore(String editore) {
        this.editore = editore;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idEdizione, isbn, titolo, autore, lingua,
                categoria, dataPubblicazione, editore);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Edizione other = (Edizione) obj;
        return idEdizione == other.idEdizione
                && Objects.equals(isbn, other.isbn)
                && Objects.equals(titolo, other.titolo)
                && Objects.equals(autore, other.autore)
                && Objects.equals(lingua, other.lingua)
                && Objects.equals(categoria, other.categoria)
                && Objects.equals(dataPubblicazione, other.dataPubblicazione)
                && Objects.equals(editore, other.editore);
    }

    @Override
    public String toString() {
        return "Edizione{idEdizione=" + idEdizione
                + ", isbn='" + isbn + '\''
                + ", titolo='" + titolo + '\''
                + ", autore=" + autore
                + ", lingua='" + lingua + '\''
                + ", categoria=" + categoria
                + ", dataPubblicazione=" + dataPubblicazione
                + ", editore='" + editore + '\'' + '}';
    }
}

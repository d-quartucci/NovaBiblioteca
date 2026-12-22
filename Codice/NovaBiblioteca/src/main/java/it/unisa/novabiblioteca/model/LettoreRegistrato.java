package it.unisa.novabiblioteca.model;

import java.util.Objects;

public class LettoreRegistrato extends Lettore {

    private static final long serialVersionUID = 1L;

    private String nome;
    private String cognome;

    public LettoreRegistrato() {
        super();
    }

    /** Costruttore mantenuto per compatibilità con il codice precedente. */
    public LettoreRegistrato(String nome, String cognome) {
        super();
        this.nome = nome;
        this.cognome = cognome;
    }

    public LettoreRegistrato(String codiceFiscale, String nome, String cognome) {
        super(codiceFiscale);
        this.nome = nome;
        this.cognome = cognome;
    }

    public LettoreRegistrato(Long id, String codiceFiscale, String nome, String cognome) {
        super(id, codiceFiscale);
        this.nome = nome;
        this.cognome = cognome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), nome, cognome);
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        LettoreRegistrato other = (LettoreRegistrato) obj;
        return Objects.equals(nome, other.nome)
                && Objects.equals(cognome, other.cognome);
    }

    @Override
    public String toString() {
        return "LettoreRegistrato{" + super.toString()
                + ", nome='" + nome + '\''
                + ", cognome='" + cognome + '\'' + '}';
    }
}

package it.unisa.novabiblioteca.model;

import java.util.Objects;

public class AccountLettore extends Account {

    private static final long serialVersionUID = 1L;

    private Boolean isPasswordTemp;
    private LettoreRegistrato lettoreRegistrato;

    public AccountLettore() {
        super();
    }

    public AccountLettore(Boolean isPasswordTemp, String email, String password) {
        super(email, password);
        this.isPasswordTemp = isPasswordTemp;
    }

    public AccountLettore(int idAccount, Boolean isPasswordTemp, String email, String password) {
        super(idAccount, email, password);
        this.isPasswordTemp = isPasswordTemp;
    }

    public Boolean getIsPasswordTemp() {
        return isPasswordTemp;
    }

    /** Alias più naturale per l'uso nei controlli Java. */
    public Boolean isPasswordTemp() {
        return isPasswordTemp;
    }

    public void setIsPasswordTemp(Boolean isPasswordTemp) {
        this.isPasswordTemp = isPasswordTemp;
    }

    public LettoreRegistrato getLettoreRegistrato() {
        return lettoreRegistrato;
    }

    public void setLettoreRegistrato(LettoreRegistrato lettoreRegistrato) {
        this.lettoreRegistrato = lettoreRegistrato;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), isPasswordTemp);
    }

    @Override
    public boolean equals(Object obj) {
        if (!super.equals(obj)) {
            return false;
        }
        AccountLettore other = (AccountLettore) obj;
        return Objects.equals(isPasswordTemp, other.isPasswordTemp);
    }

    @Override
    public String toString() {
        return "AccountLettore{" + super.toString()
                + ", isPasswordTemp=" + isPasswordTemp + '}';
    }
}

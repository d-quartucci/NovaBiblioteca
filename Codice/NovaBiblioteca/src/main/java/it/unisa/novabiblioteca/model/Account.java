package it.unisa.novabiblioteca.model;

import java.io.Serializable;
import java.util.Objects;

public class Account implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idAccount;
    private String email;
    private String password;

    public Account() {
    }

    public Account(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public Account(int idAccount, String email, String password) {
        this.idAccount = idAccount;
        this.email = email;
        this.password = password;
    }

    public int getIdAccount() {
        return idAccount;
    }

    public void setIdAccount(int idAccount) {
        this.idAccount = idAccount;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        // nota: non stampa la passwowrd
        return "Account{idAccount=" + idAccount + ", email='" + email + "'}";
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), idAccount, email, password);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Account other = (Account) obj;
        return idAccount == other.idAccount
                && Objects.equals(email, other.email)
                && Objects.equals(password, other.password);
    }
}

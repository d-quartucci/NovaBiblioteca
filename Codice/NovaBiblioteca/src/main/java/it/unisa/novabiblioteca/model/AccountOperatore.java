package it.unisa.novabiblioteca.model;

public class AccountOperatore extends Account {

    private static final long serialVersionUID = 1L;

    public AccountOperatore() {
        super();
    }

    public AccountOperatore(String email, String password) {
        super(email, password);
    }

    public AccountOperatore(int idAccount, String email, String password) {
        super(idAccount, email, password);
    }

    @Override
    public String toString() {
        return "AccountOperatore{" + super.toString() + '}';
    }
}

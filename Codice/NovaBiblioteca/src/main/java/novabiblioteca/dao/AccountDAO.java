 package novabiblioteca.dao;

import novabiblioteca.model.Account;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.AccountOperatore;
import novabiblioteca.model.LettoreRegistrato;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

/**
 * DAO JDBC per gli account.
 * Adattato allo schema novabibliotecadb.
 */
public class AccountDAO implements GenericDAO<Account, Integer> {

    private final DataSource ds;

    public AccountDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
 public synchronized void doSaveOrUpdate(Account bean) throws SQLException {

        String queryUpdate =
                "UPDATE account SET email = ?, password_hash = ?, ruolo = ? "
                + "WHERE id_account = ?";

        String querySave =
                "INSERT INTO account (email, password_hash, ruolo) "
                + "VALUES (?, ?, ?)";

        String tipo;

        if (bean instanceof AccountOperatore) {

            tipo = "OPERATORE";

        } else if (bean instanceof AccountLettore) {

            tipo = "LETTORE";

        } else {

            throw new SQLException("Tipo di account non valido.");
        }

        Boolean passwordTemp = bean instanceof AccountLettore
                ? ((AccountLettore) bean).getIsPasswordTemp()
                : Boolean.FALSE;

        LettoreRegistrato lettore = null;

        if (bean instanceof AccountLettore) {
            lettore = ((AccountLettore) bean).getLettoreRegistrato();

            if (lettore == null || lettore.getCodiceFiscale() == null) {
                throw new SQLException(
                        "Un account lettore deve essere associato a un lettore registrato."
                );
            }
        }

        try (Connection conn = ds.getConnection()) {
        	conn.setAutoCommit(false);
            try {
            	boolean nuovoAccount = bean.getIdAccount() <= 0;

                if (nuovoAccount) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            querySave,
                            PreparedStatement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, bean.getEmail());
                        ps.setString(2, bean.getPassword());
                        ps.setString(3, tipo);

                        ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                bean.setIdAccount(rs.getInt(1));
                            }
                        }
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {

                        ps.setString(1, bean.getEmail());
                        ps.setString(2, bean.getPassword());
                        ps.setString(3, tipo);
                        ps.setInt(4, bean.getIdAccount());

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Account non trovato.");
                        }
                    }
                }

                // Gestione della tabella account_lettore
                if (bean instanceof AccountLettore) {
                	
                	String queryInserisciLettore =
                	        "INSERT INTO lettore (codice_fiscale) "
                	        + "VALUES (?) "
                	        + "ON DUPLICATE KEY UPDATE "
                	        + "codice_fiscale = VALUES(codice_fiscale)";

                	try (PreparedStatement ps = conn.prepareStatement(queryInserisciLettore)) {
                	    ps.setString(1, lettore.getCodiceFiscale());
                	    ps.executeUpdate();
                	}
                	
                	String queryLettore =
                	        "INSERT INTO lettore_registrato (codice_fiscale, nome, cognome) "
                	        + "VALUES (?, ?, ?) "
                	        + "ON DUPLICATE KEY UPDATE "
                	        + "nome = VALUES(nome), cognome = VALUES(cognome)";

                	try (PreparedStatement ps = conn.prepareStatement(queryLettore)) {
                	    ps.setString(1, lettore.getCodiceFiscale());
                	    ps.setString(2, lettore.getNome());
                	    ps.setString(3, lettore.getCognome());
                	    ps.executeUpdate();
                	}
                	
                    String queryAccountLettore =
                            "INSERT INTO account_lettore "
                            + "(id_account, codice_fiscale, isPasswordTemp) "
                            + "VALUES (?, ?, ?) "
                            + "ON DUPLICATE KEY UPDATE "
                            + "codice_fiscale = VALUES(codice_fiscale), "
                            + "isPasswordTemp = VALUES(isPasswordTemp)";

                    try (PreparedStatement ps =
                            conn.prepareStatement(queryAccountLettore)) {

                        ps.setInt(1, bean.getIdAccount());
                        ps.setString(2, lettore.getCodiceFiscale());
                        ps.setBoolean(3, Boolean.TRUE.equals(passwordTemp));

                        ps.executeUpdate();
                    }

                    // Rimuove l'eventuale associazione precedente a operatore
                    String deleteOperatore =
                            "DELETE FROM account_operatore WHERE id_account = ?";

                    try (PreparedStatement ps =
                            conn.prepareStatement(deleteOperatore)) {

                        ps.setInt(1, bean.getIdAccount());
                        ps.executeUpdate();
                    }

                } else if (bean instanceof AccountOperatore) {

                    String queryAccountOperatore =
                            "INSERT INTO account_operatore (id_account) "
                            + "VALUES (?) ON DUPLICATE KEY UPDATE "
                            + "id_account = VALUES(id_account)";

                    try (PreparedStatement ps =
                            conn.prepareStatement(queryAccountOperatore)) {

                        ps.setInt(1, bean.getIdAccount());
                        ps.executeUpdate();
                    }

                    // Rimuove l'eventuale associazione precedente a lettore
                    String deleteLettore =
                            "DELETE FROM account_lettore WHERE id_account = ?";

                    try (PreparedStatement ps =
                            conn.prepareStatement(deleteLettore)) {

                        ps.setInt(1, bean.getIdAccount());
                        ps.executeUpdate();
                    } 
                }
               conn.commit();
            }catch(SQLException e) {
            	conn.rollback();
            	throw e;
            }
        }
    }


    @Override
    public synchronized ArrayList<Account> doRetrieveAll()throws SQLException {

        String query =
                "SELECT a.*, "
                + "al.codice_fiscale, al.isPasswordTemp, "
                + "lr.nome, lr.cognome "
                + "FROM account a "
                + "LEFT JOIN account_lettore al "
                + "ON a.id_account = al.id_account "
                + "LEFT JOIN lettore_registrato lr "
                + "ON al.codice_fiscale = lr.codice_fiscale "
                + "ORDER BY a.id_account";

        ArrayList<Account> lista = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapResultSetToBean(rs));
            }
        }

        return lista;
    }

    @Override
    public synchronized Account doRetrieveByKey(Integer key)throws SQLException {

        String query =
                "SELECT a.*, "
                + "al.codice_fiscale, al.isPasswordTemp, "
                + "lr.nome, lr.cognome "
                + "FROM account a "
                + "LEFT JOIN account_lettore al "
                + "ON a.id_account = al.id_account "
                + "LEFT JOIN lettore_registrato lr "
                + "ON al.codice_fiscale = lr.codice_fiscale "
                + "WHERE a.id_account = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, key);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBean(rs);
                }
            }
        }

        return null;
    }

    public synchronized Account doRetrieveByEmail(String email)throws SQLException {

        String query =
                "SELECT a.*, "
                + "al.codice_fiscale, al.isPasswordTemp, "
                + "lr.nome, lr.cognome "
                + "FROM account a "
                + "LEFT JOIN account_lettore al "
                + "ON a.id_account = al.id_account "
                + "LEFT JOIN lettore_registrato lr "
                + "ON al.codice_fiscale = lr.codice_fiscale "
                + "WHERE a.email = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBean(rs);
                }
            }
        }

        return null;
    }

    public synchronized Account doRetrieveByLogin(String email, String password) throws SQLException {

        String query =
                "SELECT a.*, "
                + "al.codice_fiscale, al.isPasswordTemp, "
                + "lr.nome, lr.cognome "
                + "FROM account a "
                + "LEFT JOIN account_lettore al "
                + "ON a.id_account = al.id_account "
                + "LEFT JOIN lettore_registrato lr "
                + "ON al.codice_fiscale = lr.codice_fiscale "
                + "WHERE a.email = ? AND a.password_hash = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBean(rs);
                }
            }
        }

        return null;
    }

    public synchronized AccountLettore doRetrieveLettoreAccountByKey(Integer idAccount) throws SQLException {

        Account account = doRetrieveByKey(idAccount);

        if (account instanceof AccountLettore) {
            return (AccountLettore) account;
        }

        return null;
    }

    public synchronized LettoreRegistrato doRetrieveLettoreByCodiceFiscale(String codiceFiscale) throws SQLException {

        String query =
                "SELECT codice_fiscale, nome, cognome "
                + "FROM lettore_registrato "
                + "WHERE codice_fiscale = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, codiceFiscale);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    LettoreRegistrato lettore = new LettoreRegistrato();

                    lettore.setCodiceFiscale(
                            rs.getString("codice_fiscale"));

                    lettore.setNome(rs.getString("nome"));
                    lettore.setCognome(rs.getString("cognome"));

                    return lettore;
                }
            }
        }

        return null;
    }
    
    public synchronized AccountLettore doRetrieveByCodiceFiscale(String codiceFiscale) throws SQLException {

        String query =
                "SELECT a.*, al.codice_fiscale, al.isPasswordTemp, lr.nome, lr.cognome "
                + "FROM account a "
                + "INNER JOIN account_lettore al ON a.id_account = al.id_account "
                + "INNER JOIN lettore_registrato lr ON al.codice_fiscale = lr.codice_fiscale "
                + "WHERE al.codice_fiscale = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, codiceFiscale);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return (AccountLettore) mapResultSetToBean(rs);
                }
            }
        }

        return null;
    }

    public synchronized boolean doExistId(Integer idAccount) throws SQLException {

        String query =
                "SELECT id_account FROM account WHERE id_account = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, idAccount);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public synchronized boolean doExistEmail(String email) throws SQLException {

        String query =
                "SELECT id_account FROM account WHERE email = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public synchronized boolean doExistEmail(String email, Integer idAccount) throws SQLException {

        String query =
                "SELECT id_account FROM account "
                + "WHERE email = ? AND id_account <> ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setInt(2, idAccount);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public synchronized boolean doExistAccountLettore(String codiceFiscale) throws SQLException {

        String query =
                "SELECT a.id_account "
                + "FROM account a "
                + "INNER JOIN account_lettore al "
                + "ON a.id_account = al.id_account "
                + "WHERE a.ruolo = 'LETTORE' "
                + "AND al.codice_fiscale = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, codiceFiscale);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key)
            throws SQLException {

        String deleteLettore =
                "DELETE FROM account_lettore WHERE id_account = ?";

        String deleteOperatore =
                "DELETE FROM account_operatore WHERE id_account = ?";

        String deleteAccount =
                "DELETE FROM account WHERE id_account = ?";

        try (Connection conn = ds.getConnection()) {

            conn.setAutoCommit(false);

            try {

                try (PreparedStatement ps =conn.prepareStatement(deleteLettore)) {
                    ps.setInt(1, key);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps =conn.prepareStatement(deleteOperatore)) {
                    ps.setInt(1, key);
                    ps.executeUpdate();
                }

                int righeEliminate;

                try (PreparedStatement ps =conn.prepareStatement(deleteAccount)) {
                    ps.setInt(1, key);
                    righeEliminate = ps.executeUpdate();
                }

                conn.commit();
                return righeEliminate > 0;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public Account mapResultSetToBean(ResultSet rs)throws SQLException {

        int id = rs.getInt("id_account");
        String email = rs.getString("email");
        String password = rs.getString("password_hash");
        String ruolo = rs.getString("ruolo");

        if ("OPERATORE".equalsIgnoreCase(ruolo)) {

            return new AccountOperatore(id, email, password);

        } else if ("LETTORE".equalsIgnoreCase(ruolo)) {

            AccountLettore account = new AccountLettore(id,rs.getBoolean("isPasswordTemp"),email,password);

            String codiceFiscale = rs.getString("codice_fiscale");

            if (codiceFiscale == null) {
                throw new SQLException("Account lettore senza lettore associato.");
            }
            LettoreRegistrato lettore = new LettoreRegistrato();

            lettore.setCodiceFiscale(codiceFiscale);
            lettore.setNome(rs.getString("nome"));
            lettore.setCognome(rs.getString("cognome"));

            account.setLettoreRegistrato(lettore);

            return account;

        } else {
            throw new SQLException("Ruolo account non riconosciuto.");
        }
    }
}

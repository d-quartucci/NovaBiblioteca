package it.unisa.novabiblioteca.dao;

import it.unisa.novabiblioteca.model.Account;
import it.unisa.novabiblioteca.model.AccountLettore;
import it.unisa.novabiblioteca.model.AccountOperatore;
import it.unisa.novabiblioteca.model.LettoreRegistrato;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

/** DAO JDBC per gli account. Segue il pattern utilizzato nei DAO di MelodiaCenter. */
public class AccountDAO implements GenericDAO<Account, Integer> {

    private final DataSource ds;

    public AccountDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Account bean) throws SQLException {
        String queryUpdate = "UPDATE account SET Email = ?, Password = ?, Tipo = ?, IsPasswordTemp = ?, IdLettore = ? WHERE IdAccount = ?";
        String querySave = "INSERT INTO account (Email, Password, Tipo, IsPasswordTemp, IdLettore) VALUES (?, ?, ?, ?, ?)";

        String tipo = bean instanceof AccountOperatore ? "OPERATORE" : "LETTORE";
        Boolean passwordTemp = bean instanceof AccountLettore
                ? ((AccountLettore) bean).getIsPasswordTemp() : Boolean.FALSE;
        Long idLettore = null;
        if (bean instanceof AccountLettore) {
            LettoreRegistrato lettore = ((AccountLettore) bean).getLettoreRegistrato();
            if (lettore != null && lettore.getId() != null) {
                idLettore = lettore.getId();
            }
            if (idLettore == null) {
                throw new SQLException("Un account lettore deve essere associato a un lettore già registrato.");
            }
        }

        try (Connection conn = ds.getConnection()) {
            if (bean.getIdAccount() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    ps.setString(1, bean.getEmail());
                    ps.setString(2, bean.getPassword());
                    ps.setString(3, tipo);
                    ps.setBoolean(4, Boolean.TRUE.equals(passwordTemp));
                    if (idLettore == null) ps.setNull(5, java.sql.Types.BIGINT);
                    else ps.setLong(5, idLettore);
                    ps.setInt(6, bean.getIdAccount());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(querySave, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, bean.getEmail());
                    ps.setString(2, bean.getPassword());
                    ps.setString(3, tipo);
                    ps.setBoolean(4, Boolean.TRUE.equals(passwordTemp));
                    if (idLettore == null) ps.setNull(5, java.sql.Types.BIGINT);
                    else ps.setLong(5, idLettore);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) bean.setIdAccount(rs.getInt(1));
                    }
                }
            }
        }
    }

    @Override
    public synchronized ArrayList<Account> doRetrieveAll() throws SQLException {
        String query = "SELECT a.*, l.IdLettore AS LettoreId, l.CodiceFiscale, l.Nome, l.Cognome "
                + "FROM account a LEFT JOIN lettore l ON a.IdLettore = l.IdLettore";
        ArrayList<Account> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Account doRetrieveByKey(Integer key) throws SQLException {
        String query = "SELECT a.*, l.IdLettore AS LettoreId, l.CodiceFiscale, l.Nome, l.Cognome "
                + "FROM account a LEFT JOIN lettore l ON a.IdLettore = l.IdLettore WHERE a.IdAccount = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized Account doRetrieveByEmail(String email) throws SQLException {
        String query = "SELECT a.*, l.IdLettore AS LettoreId, l.CodiceFiscale, l.Nome, l.Cognome "
                + "FROM account a LEFT JOIN lettore l ON a.IdLettore = l.IdLettore WHERE a.Email = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized Account doRetrieveByLogin(String email, String password) throws SQLException {
        String query = "SELECT a.*, l.IdLettore AS LettoreId, l.CodiceFiscale, l.Nome, l.Cognome "
                + "FROM account a LEFT JOIN lettore l ON a.IdLettore = l.IdLettore WHERE a.Email = ? AND a.Password = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized AccountLettore doRetrieveLettoreAccountByKey(Integer idAccount) throws SQLException {
        Account account = doRetrieveByKey(idAccount);
        if (account instanceof AccountLettore) return (AccountLettore) account;
        return null;
    }

    public synchronized LettoreRegistrato doRetrieveLettoreByCodiceFiscale(String codiceFiscale) throws SQLException {
        String query = "SELECT IdLettore, CodiceFiscale, Nome, Cognome FROM lettore WHERE CodiceFiscale = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    LettoreRegistrato lettore = new LettoreRegistrato();
                    lettore.setId(rs.getLong("IdLettore"));
                    lettore.setCodiceFiscale(rs.getString("CodiceFiscale"));
                    lettore.setNome(rs.getString("Nome"));
                    lettore.setCognome(rs.getString("Cognome"));
                    return lettore;
                }
            }
        }
        return null;
    }

    public synchronized boolean doExistId(Integer idAccount) throws SQLException {
        String query = "SELECT IdAccount FROM account WHERE IdAccount = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idAccount);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public synchronized boolean doExistEmail(String email) throws SQLException {
        String query = "SELECT IdAccount FROM account WHERE Email = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public synchronized boolean doExistEmail(String email, Integer idAccount) throws SQLException {
        String query = "SELECT IdAccount FROM account WHERE Email = ? AND IdAccount <> ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, email);
            ps.setInt(2, idAccount);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public synchronized boolean doExistAccountLettore(String codiceFiscale) throws SQLException {
        String query = "SELECT a.IdAccount FROM account a INNER JOIN lettore l ON a.IdLettore = l.IdLettore "
                + "WHERE a.Tipo = 'LETTORE' AND l.CodiceFiscale = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM account WHERE IdAccount = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Account mapResultSetToBean(ResultSet rs) throws SQLException {
        int id = rs.getInt("IdAccount");
        String email = rs.getString("Email");
        String password = rs.getString("Password");
        String tipo = rs.getString("Tipo");
        if ("OPERATORE".equalsIgnoreCase(tipo)) {
            return new AccountOperatore(id, email, password);
        }

        AccountLettore account = new AccountLettore(id,
                rs.getBoolean("IsPasswordTemp"), email, password);
        long idLettore = rs.getLong("LettoreId");
        if (!rs.wasNull()) {
            LettoreRegistrato lettore = new LettoreRegistrato();
            lettore.setId(idLettore);
            lettore.setCodiceFiscale(rs.getString("CodiceFiscale"));
            lettore.setNome(rs.getString("Nome"));
            lettore.setCognome(rs.getString("Cognome"));
            account.setLettoreRegistrato(lettore);
        }
        return account;
    }
}

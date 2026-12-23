package novabiblioteca.dao;

import novabiblioteca.model.AccountOperatore;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Sospensione;
import novabiblioteca.model.StatoSospensione;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

public class SospensioneDAO implements GenericDAO<Sospensione, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT s.*, l.codice_fiscale AS LettoreCF, "
            + "l.nome AS LettoreNome, l.cognome AS LettoreCognome, a.id_account AS OperatoreId, "
            + "a.email AS OperatoreEmail, a.password_hash AS OperatorePassword FROM sospensione s "
            + "INNER JOIN lettore_registrato l ON s.codice_fiscale = l.codice_fiscale "
            + "LEFT JOIN account_operatore ao ON s.id_operatore = ao.id_account "
            + "LEFT JOIN account a ON ao.id_account = a.id_account ";

    public SospensioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Sospensione bean) throws SQLException {
        String queryUpdate = "UPDATE sospensione SET data_inizio = ?, motivazione = ?, data_fine = ?, stato = ?, id_operatore = ?, codice_fiscale = ? WHERE id_sospensione = ?";
        String querySave = "INSERT INTO sospensione (data_inizio, motivazione, data_fine, stato, id_operatore, codice_fiscale) VALUES (?, ?, ?, ?, ?, ?)";
        if (bean.getLettore() == null || bean.getLettore().getCodiceFiscale() == null) {
            throw new SQLException("La sospensione deve essere associata a un lettore persistito.");
        }

        try (Connection conn = ds.getConnection()) {
            if (bean.getIdSospensione() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(7, bean.getIdSospensione());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(querySave, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    impostaParametri(ps, bean);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) bean.setIdSospensione(rs.getInt(1));
                    }
                }
            }
        }
    }

    private void impostaParametri(PreparedStatement ps, Sospensione bean) throws SQLException {
        if (bean.getDataInizio() == null) ps.setDate(1, null);
        else ps.setDate(1, new java.sql.Date(bean.getDataInizio().getTime()));
        ps.setString(2, bean.getMotivazione());
        if (bean.getDataFine() == null) ps.setDate(3, null);
        else ps.setDate(3, new java.sql.Date(bean.getDataFine().getTime()));
        ps.setString(4, bean.getStatoSospensione().name());
        if (bean.getRegistrataDa() == null) ps.setNull(5, java.sql.Types.INTEGER);
        else ps.setInt(5, bean.getRegistrataDa().getIdAccount());
        ps.setString(6, bean.getLettore().getCodiceFiscale());
    }

    @Override
    public synchronized ArrayList<Sospensione> doRetrieveAll() throws SQLException {
        ArrayList<Sospensione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY s.data_inizio DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Sospensione doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE s.id_sospensione = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Sospensione> doRetrieveByCodiceFiscale(String codiceFiscale) throws SQLException {
        ArrayList<Sospensione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE l.codice_fiscale = ? ORDER BY s.data_inizio DESC")) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    public synchronized boolean doExistsAttivaByCodiceFiscale(String codiceFiscale) throws SQLException {

        String query = "SELECT s.id_sospensione "
                + "FROM sospensione s "
                + "INNER JOIN lettore_registrato l ON s.codice_fiscale = l.codice_fiscale "
                + "WHERE l.codice_fiscale = ? "
                + "AND s.stato = 'ATTIVA' "
                + "AND (s.data_fine IS NULL OR s.data_fine >= CURRENT_DATE) " //magari lo scheduler non ha ancora controllato la fine della sospensione.
                + "LIMIT 1";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, codiceFiscale);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM sospensione WHERE id_sospensione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Sospensione mapResultSetToBean(ResultSet rs) throws SQLException {
        Sospensione sospensione = new Sospensione();
        sospensione.setIdSospensione(rs.getInt("id_sospensione"));
        java.sql.Date dataInizio = rs.getDate("data_inizio");
        java.sql.Date dataFine = rs.getDate("data_fine");
        sospensione.setDataInizio(dataInizio == null ? null : new java.util.Date(dataInizio.getTime()));
        sospensione.setDataFine(dataFine == null ? null : new java.util.Date(dataFine.getTime()));
        sospensione.setMotivazione(rs.getString("motivazione"));
        sospensione.setStatoSospensione(StatoSospensione.valueOf(rs.getString("stato")));

        Lettore lettore = new LettoreRegistrato();
        lettore.setCodiceFiscale(rs.getString("LettoreCF"));
        if (lettore instanceof LettoreRegistrato) {
            ((LettoreRegistrato) lettore).setNome(rs.getString("LettoreNome"));
            ((LettoreRegistrato) lettore).setCognome(rs.getString("LettoreCognome"));
        }
        sospensione.setLettore(lettore);

        int idOperatore = rs.getInt("OperatoreId");
        if (!rs.wasNull()) {
            sospensione.setRegistrataDa(new AccountOperatore(idOperatore,
                    rs.getString("OperatoreEmail"), rs.getString("OperatorePassword")));
        }
        return sospensione;
    }

    public synchronized ArrayList<Sospensione> doRetrieveAttiveByCodiceFiscale(String codiceFiscale) // attive: aggettivo qualificativo, femminile, plurale.
             throws SQLException {
        String query = QUERY_JOIN
                + " WHERE l.codice_fiscale = ? "
                + "AND s.stato = 'ATTIVA' "
                + "AND (s.data_fine IS NULL OR s.data_fine >= CURRENT_DATE) "
                + "ORDER BY s.data_inizio DESC";

        ArrayList<Sospensione> lista = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, codiceFiscale);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToBean(rs));
                }
            }
        }
        return lista;
    }

    /**
     * Termina tutte le sospensioni attive con data di fine trascorsa.
     *
     * @return numero di sospensioni terminate
     */
    public synchronized int doTerminaScadute() throws SQLException {

        String query = "UPDATE sospensione "
                + "SET stato = ? "
                + "WHERE stato = ? "
                + "AND data_fine IS NOT NULL "
                + "AND data_fine < CURRENT_DATE";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, StatoSospensione.TERMINATA.name());
            ps.setString(2, StatoSospensione.ATTIVA.name());

            return ps.executeUpdate();
        }
    }

}
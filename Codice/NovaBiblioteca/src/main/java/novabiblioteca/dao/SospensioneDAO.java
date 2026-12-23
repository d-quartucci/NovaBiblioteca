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
    private static final String QUERY_JOIN = "SELECT s.*, l.IdLettore AS LettoreId, l.CodiceFiscale AS LettoreCF, "
            + "l.Nome AS LettoreNome, l.Cognome AS LettoreCognome, a.IdAccount AS OperatoreId, "
            + "a.Email AS OperatoreEmail, a.Password AS OperatorePassword FROM sospensione s "
            + "INNER JOIN lettore l ON s.IdLettore = l.IdLettore "
            + "LEFT JOIN account a ON s.SospesoDa = a.IdAccount ";

    public SospensioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Sospensione bean) throws SQLException {
        String queryUpdate = "UPDATE sospensione SET DataInizio = ?, DataRestituzione = ?, Motivazione = ?, DataFine = ?, StatoSospensione = ?, SospesoDa = ?, IdLettore = ? WHERE IdSospensione = ?";
        String querySave = "INSERT INTO sospensione (DataInizio, DataRestituzione, Motivazione, DataFine, StatoSospensione, SospesoDa, IdLettore) VALUES (?, ?, ?, ?, ?, ?, ?)";
        if (bean.getLettore() == null || bean.getLettore().getId() == null) {
            throw new SQLException("La sospensione deve essere associata a un lettore persistito.");
        }

        try (Connection conn = ds.getConnection()) {
            if (bean.getIdSospensione() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(8, bean.getIdSospensione());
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
        if (bean.getDataRestituzione() == null) ps.setDate(2, null);
        else ps.setDate(2, new java.sql.Date(bean.getDataRestituzione().getTime()));
        ps.setString(3, bean.getMotivazione());
        if (bean.getDataFine() == null) ps.setDate(4, null);
        else ps.setDate(4, new java.sql.Date(bean.getDataFine().getTime()));
        ps.setString(5, bean.getStatoSospensione().name());
        if (bean.getSospesoDa() == null) ps.setNull(6, java.sql.Types.INTEGER);
        else ps.setInt(6, bean.getSospesoDa().getIdAccount());
        ps.setLong(7, bean.getLettore().getId());
    }

    @Override
    public synchronized ArrayList<Sospensione> doRetrieveAll() throws SQLException {
        ArrayList<Sospensione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY s.DataInizio DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Sospensione doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE s.IdSospensione = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Sospensione> doRetrieveByCodiceFiscale(String codiceFiscale) throws SQLException {
        ArrayList<Sospensione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE l.CodiceFiscale = ? ORDER BY s.DataInizio DESC")) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    public synchronized boolean doExistsAttivaByCodiceFiscale(String codiceFiscale) throws SQLException {

        String query = "SELECT s.IdSospensione "
                + "FROM sospensione s "
                + "INNER JOIN lettore l ON s.IdLettore = l.IdLettore "
                + "WHERE l.CodiceFiscale = ? "
                + "AND s.StatoSospensione = 'ATTIVA' "
                + "AND (s.DataFine IS NULL OR s.DataFine >= CURRENT_DATE) " //magari lo scheduler non ha ancora controllato la fine della sospensione.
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
        String query = "DELETE FROM sospensione WHERE IdSospensione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Sospensione mapResultSetToBean(ResultSet rs) throws SQLException {
        Sospensione sospensione = new Sospensione();
        sospensione.setIdSospensione(rs.getInt("IdSospensione"));
        java.sql.Date dataInizio = rs.getDate("DataInizio");
        java.sql.Date dataRestituzione = rs.getDate("DataRestituzione");
        java.sql.Date dataFine = rs.getDate("DataFine");
        sospensione.setDataInizio(dataInizio == null ? null : new java.util.Date(dataInizio.getTime()));
        sospensione.setDataRestituzione(dataRestituzione == null ? null : new java.util.Date(dataRestituzione.getTime()));
        sospensione.setDataFine(dataFine == null ? null : new java.util.Date(dataFine.getTime()));
        sospensione.setMotivazione(rs.getString("Motivazione"));
        sospensione.setStatoSospensione(StatoSospensione.valueOf(rs.getString("StatoSospensione")));

        Lettore lettore = new LettoreRegistrato();
        lettore.setId(rs.getLong("LettoreId"));
        lettore.setCodiceFiscale(rs.getString("LettoreCF"));
        if (lettore instanceof LettoreRegistrato) {
            ((LettoreRegistrato) lettore).setNome(rs.getString("LettoreNome"));
            ((LettoreRegistrato) lettore).setCognome(rs.getString("LettoreCognome"));
        }
        sospensione.setLettore(lettore);

        int idOperatore = rs.getInt("OperatoreId");
        if (!rs.wasNull()) {
            sospensione.setSospesoDa(new AccountOperatore(idOperatore,
                    rs.getString("OperatoreEmail"), rs.getString("OperatorePassword")));
        }
        return sospensione;
    }
    
    public synchronized ArrayList<Sospensione> doRetrieveAttiveByCodiceFiscale(String codiceFiscale) // attive: aggettivo qualificativo, femminile, plurale.
             throws SQLException {
        String query = QUERY_JOIN
                + " WHERE l.CodiceFiscale = ? "
                + "AND s.StatoSospensione = 'ATTIVA' "
                + "AND (s.DataFine IS NULL OR s.DataFine >= CURRENT_DATE) "
                + "ORDER BY s.DataInizio DESC";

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
                + "SET StatoSospensione = ? "
                + "WHERE StatoSospensione = ? "
                + "AND DataFine IS NOT NULL "
                + "AND DataFine < CURRENT_DATE";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, StatoSospensione.TERMINATA.name());
            ps.setString(2, StatoSospensione.ATTIVA.name());

            return ps.executeUpdate();
        }
    }
    
}

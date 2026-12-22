package it.unisa.novabiblioteca.dao;

import it.unisa.novabiblioteca.model.AccountOperatore;
import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Edizione;
import it.unisa.novabiblioteca.model.LettoreRegistrato;
import it.unisa.novabiblioteca.model.Prestito;
import it.unisa.novabiblioteca.model.Restituzione;
import it.unisa.novabiblioteca.model.StatoCopia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

/** DAO JDBC per le restituzioni. */
public class RestituzioneDAO implements GenericDAO<Restituzione, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT r.*, p.DataInizio AS PrestitoDataInizio, p.DataScadenza, "
            + "p.IsAttiva, p.IdPrestito, p.IdLettore AS LettoreId, l.CodiceFiscale AS LettoreCF, "
            + "l.Nome AS LettoreNome, l.Cognome AS LettoreCognome, p.IdCopia, c.Stato AS CopiaStato, "
            + "c.IdEdizione, a.IdAccount AS OperatoreId, a.Email AS OperatoreEmail, a.Password AS OperatorePassword "
            + "FROM restituzione r INNER JOIN prestito p ON r.IdPrestito = p.IdPrestito "
            + "INNER JOIN lettore l ON p.IdLettore = l.IdLettore INNER JOIN copia c ON p.IdCopia = c.IdCopia "
            + "LEFT JOIN account a ON r.SospesoDa = a.IdAccount ";

    public RestituzioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Restituzione bean) throws SQLException {
        String queryUpdate = "UPDATE restituzione SET DataRestituzione = ?, GiorniRitardoRestituzioni = ?, SospesoDa = ?, IdPrestito = ? WHERE IdRestituzione = ?";
        String querySave = "INSERT INTO restituzione (DataRestituzione, GiorniRitardoRestituzioni, SospesoDa, IdPrestito) VALUES (?, ?, ?, ?)";
        if (bean.getPrestito() == null) throw new SQLException("La restituzione deve essere associata a un prestito.");

        try (Connection conn = ds.getConnection()) {
            if (bean.getIdRestituzione() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(5, bean.getIdRestituzione());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(querySave, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    impostaParametri(ps, bean);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) bean.setIdRestituzione(rs.getInt(1));
                    }
                }
            }
        }
    }

    private void impostaParametri(PreparedStatement ps, Restituzione bean) throws SQLException {
        if (bean.getDataRestituzione() == null) ps.setDate(1, null);
        else ps.setDate(1, new java.sql.Date(bean.getDataRestituzione().getTime()));
        ps.setInt(2, bean.getGiorniRitardoRestituzioni());
        if (bean.getSospesoDa() == null) ps.setNull(3, java.sql.Types.INTEGER);
        else ps.setInt(3, bean.getSospesoDa().getIdAccount());
        ps.setInt(4, bean.getPrestito().getIdPrestito());
    }

    @Override
    public synchronized ArrayList<Restituzione> doRetrieveAll() throws SQLException {
        ArrayList<Restituzione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY r.DataRestituzione DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Restituzione doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE r.IdRestituzione = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized Restituzione doRetrieveByPrestitoId(int idPrestito) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE r.IdPrestito = ?")) {
            ps.setInt(1, idPrestito);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Restituzione> doRetrieveByCodiceFiscale(String codiceFiscale) throws SQLException {
        ArrayList<Restituzione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE l.CodiceFiscale = ? ORDER BY r.DataRestituzione DESC")) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM restituzione WHERE IdRestituzione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Restituzione mapResultSetToBean(ResultSet rs) throws SQLException {
        Restituzione restituzione = new Restituzione();
        restituzione.setIdRestituzione(rs.getInt("IdRestituzione"));
        java.sql.Date dataRestituzione = rs.getDate("DataRestituzione");
        restituzione.setDataRestituzione(dataRestituzione == null ? null : new java.util.Date(dataRestituzione.getTime()));
        restituzione.setGiorniRitardoRestituzioni(rs.getInt("GiorniRitardoRestituzioni"));

        Prestito prestito = new Prestito();
        prestito.setIdPrestito(rs.getInt("IdPrestito"));
        java.sql.Date dataInizio = rs.getDate("PrestitoDataInizio");
        java.sql.Date dataScadenza = rs.getDate("DataScadenza");
        prestito.setDataInizio(dataInizio == null ? null : new java.util.Date(dataInizio.getTime()));
        prestito.setDataScadenza(dataScadenza == null ? null : new java.util.Date(dataScadenza.getTime()));
        prestito.setIsAttiva(rs.getBoolean("IsAttiva"));

        LettoreRegistrato lettore = new LettoreRegistrato();
        lettore.setId(rs.getLong("LettoreId"));
        lettore.setCodiceFiscale(rs.getString("LettoreCF"));
        lettore.setNome(rs.getString("LettoreNome"));
        lettore.setCognome(rs.getString("LettoreCognome"));
        prestito.setLettore(lettore);

        Copia copia = new Copia();
        copia.setIdCopia(rs.getInt("IdCopia"));
        copia.setStato(StatoCopia.valueOf(rs.getString("CopiaStato")));
        Edizione edizione = new Edizione();
        edizione.setIdEdizione(rs.getInt("IdEdizione"));
        copia.setEdizione(edizione);
        prestito.setCopia(copia);
        restituzione.setPrestito(prestito);

        int idOperatore = rs.getInt("OperatoreId");
        if (!rs.wasNull()) {
            restituzione.setSospesoDa(new AccountOperatore(idOperatore,
                    rs.getString("OperatoreEmail"), rs.getString("OperatorePassword")));
        }
        return restituzione;
    }
}

package it.unisa.novabiblioteca.dao;

import it.unisa.novabiblioteca.model.AccountOperatore;
import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Edizione;
import it.unisa.novabiblioteca.model.Lettore;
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

public class PrestitoDAO implements GenericDAO<Prestito, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT p.*, l.IdLettore AS LettoreId, l.CodiceFiscale AS LettoreCF, "
            + "l.Nome AS LettoreNome, l.Cognome AS LettoreCognome, c.IdCopia AS CopiaId, c.Stato AS CopiaStato, "
            + "c.IdEdizione, a.IdAccount AS OperatoreId, a.Email AS OperatoreEmail, a.Password AS OperatorePassword, "
            + "r.IdRestituzione, r.DataRestituzione, r.GiorniRitardoRestituzioni "
            + "FROM prestito p INNER JOIN lettore l ON p.IdLettore = l.IdLettore "
            + "INNER JOIN copia c ON p.IdCopia = c.IdCopia LEFT JOIN account a ON p.SospesoDa = a.IdAccount "
            + "LEFT JOIN restituzione r ON r.IdPrestito = p.IdPrestito ";

    public PrestitoDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Prestito bean) throws SQLException {
        String queryUpdate = "UPDATE prestito SET DataInizio = ?, DataScadenza = ?, IsAttiva = ?, IdLettore = ?, IdCopia = ?, SospesoDa = ? WHERE IdPrestito = ?";
        String querySave = "INSERT INTO prestito (DataInizio, DataScadenza, IsAttiva, IdLettore, IdCopia, SospesoDa) VALUES (?, ?, ?, ?, ?, ?)";
        if (bean.getLettore() == null || bean.getLettore().getId() == null || bean.getCopia() == null) {
            throw new SQLException("Il prestito deve avere un lettore e una copia associati.");
        }

        try (Connection conn = ds.getConnection()) {
            if (bean.getIdPrestito() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(7, bean.getIdPrestito());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(querySave, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    impostaParametri(ps, bean);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) bean.setIdPrestito(rs.getInt(1));
                    }
                }
            }
        }
    }

    private void impostaParametri(PreparedStatement ps, Prestito bean) throws SQLException {
        if (bean.getDataInizio() == null) ps.setDate(1, null);
        else ps.setDate(1, new java.sql.Date(bean.getDataInizio().getTime()));
        if (bean.getDataScadenza() == null) ps.setDate(2, null);
        else ps.setDate(2, new java.sql.Date(bean.getDataScadenza().getTime()));
        ps.setBoolean(3, bean.isAttiva());
        ps.setLong(4, bean.getLettore().getId());
        ps.setInt(5, bean.getCopia().getIdCopia());
        if (bean.getSospesoDa() == null) ps.setNull(6, java.sql.Types.INTEGER);
        else ps.setInt(6, bean.getSospesoDa().getIdAccount());
    }

    @Override
    public synchronized ArrayList<Prestito> doRetrieveAll() throws SQLException {
        ArrayList<Prestito> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY p.DataInizio DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Prestito doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE p.IdPrestito = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Prestito> doRetrieveByCodiceFiscale(String codiceFiscale) throws SQLException {
        ArrayList<Prestito> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE l.CodiceFiscale = ? ORDER BY p.DataInizio DESC")) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    public synchronized boolean doExistsByKey(Integer idPrestito) throws SQLException {
        String query = "SELECT IdPrestito FROM prestito WHERE IdPrestito = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idPrestito);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM prestito WHERE IdPrestito = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Prestito mapResultSetToBean(ResultSet rs) throws SQLException {
        Prestito prestito = new Prestito();
        prestito.setIdPrestito(rs.getInt("IdPrestito"));
        java.sql.Date dataInizio = rs.getDate("DataInizio");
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
        copia.setIdCopia(rs.getInt("CopiaId"));
        copia.setStato(StatoCopia.valueOf(rs.getString("CopiaStato")));
        Edizione edizione = new Edizione();
        edizione.setIdEdizione(rs.getInt("IdEdizione"));
        copia.setEdizione(edizione);
        prestito.setCopia(copia);

        int idOperatore = rs.getInt("OperatoreId");
        if (!rs.wasNull()) {
            prestito.setSospesoDa(new AccountOperatore(idOperatore,
                    rs.getString("OperatoreEmail"), rs.getString("OperatorePassword")));
        }
        int idRestituzione = rs.getInt("IdRestituzione");
        if (!rs.wasNull()) {
            Restituzione restituzione = new Restituzione();
            restituzione.setIdRestituzione(idRestituzione);
            java.sql.Date data = rs.getDate("DataRestituzione");
            restituzione.setDataRestituzione(data == null ? null : new java.util.Date(data.getTime()));
            restituzione.setGiorniRitardoRestituzioni(rs.getInt("GiorniRitardoRestituzioni"));
            prestito.setRestituzione(restituzione);
        }
        return prestito;
    }
}

package it.unisa.novabiblioteca.dao;

import it.unisa.novabiblioteca.model.Copia;
import it.unisa.novabiblioteca.model.Edizione;
import it.unisa.novabiblioteca.model.StatoCopia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

/** DAO JDBC per le copie fisiche. */
public class CopiaDAO implements GenericDAO<Copia, Integer> {

    private DataSource ds;

    public CopiaDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Copia bean) throws SQLException {
        String queryUpdate = "UPDATE copia SET Stato = ?, IdEdizione = ? WHERE IdCopia = ?";
        String querySave = "INSERT INTO copia (Stato, IdEdizione) VALUES (?, ?)";
        if (bean.getEdizione() == null) throw new SQLException("La copia deve essere associata a un'edizione.");

        try (Connection conn = ds.getConnection()) {
            if (bean.getIdCopia() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    ps.setString(1, bean.getStato().name());
                    ps.setInt(2, bean.getEdizione().getIdEdizione());
                    ps.setInt(3, bean.getIdCopia());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(querySave, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, bean.getStato().name());
                    ps.setInt(2, bean.getEdizione().getIdEdizione());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) bean.setIdCopia(rs.getInt(1));
                    }
                }
            }
        }
    }

    @Override
    public synchronized ArrayList<Copia> doRetrieveAll() throws SQLException {
        String query = "SELECT * FROM copia ORDER BY IdCopia";
        ArrayList<Copia> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Copia doRetrieveByKey(Integer key) throws SQLException {
        String query = "SELECT * FROM copia WHERE IdCopia = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Copia> doRetrieveByEdizione(int idEdizione) throws SQLException {
        String query = "SELECT * FROM copia WHERE IdEdizione = ? AND Stato <> 'INATTIVA' ORDER BY IdCopia";
        ArrayList<Copia> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idEdizione);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    public synchronized Copia doRetrievePrimaDisponibileByEdizione(int idEdizione) throws SQLException {
        String query = "SELECT * FROM copia WHERE IdEdizione = ? AND Stato = 'DISPONIBILE' ORDER BY IdCopia LIMIT 1";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idEdizione);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized boolean doExistsDisponibileByEdizione(int idEdizione) throws SQLException {
        String query = "SELECT IdCopia FROM copia WHERE IdEdizione = ? AND Stato = 'DISPONIBILE' LIMIT 1";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idEdizione);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM copia WHERE IdCopia = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Copia mapResultSetToBean(ResultSet rs) throws SQLException {
        Copia copia = new Copia();
        copia.setIdCopia(rs.getInt("IdCopia"));
        copia.setStato(StatoCopia.valueOf(rs.getString("Stato")));
        Edizione edizione = new Edizione();
        edizione.setIdEdizione(rs.getInt("IdEdizione"));
        copia.setEdizione(edizione);
        return copia;
    }
}

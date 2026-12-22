package it.unisa.novabiblioteca.dao;

import it.unisa.novabiblioteca.model.Edizione;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.sql.DataSource;

/** DAO JDBC per le edizioni e le relative liste di autori e categorie. */
public class EdizioneDAO implements GenericDAO<Edizione, Integer> {

    private DataSource ds;

    public EdizioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Edizione bean) throws SQLException {
        String queryUpdate = "UPDATE edizione SET ISBN = ?, Titolo = ?, Lingua = ?, DataPubblicazione = ?, Editore = ? WHERE IdEdizione = ?";
        String querySave = "INSERT INTO edizione (ISBN, Titolo, Lingua, DataPubblicazione, Editore) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ds.getConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (bean.getIdEdizione() > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                        ps.setString(1, bean.getIsbn());
                        ps.setString(2, bean.getTitolo());
                        ps.setString(3, bean.getLingua());
                        if (bean.getDataPubblicazione() == null) ps.setDate(4, null);
                        else ps.setDate(4, new java.sql.Date(bean.getDataPubblicazione().getTime()));
                        ps.setString(5, bean.getEditore());
                        ps.setInt(6, bean.getIdEdizione());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(querySave, PreparedStatement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, bean.getIsbn());
                        ps.setString(2, bean.getTitolo());
                        ps.setString(3, bean.getLingua());
                        if (bean.getDataPubblicazione() == null) ps.setDate(4, null);
                        else ps.setDate(4, new java.sql.Date(bean.getDataPubblicazione().getTime()));
                        ps.setString(5, bean.getEditore());
                        ps.executeUpdate();
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) bean.setIdEdizione(rs.getInt(1));
                        }
                    }
                }
                salvaValoriLista(conn, "edizione_autore", "Autore", bean.getIdEdizione(), bean.getAutore());
                salvaValoriLista(conn, "edizione_categoria", "Categoria", bean.getIdEdizione(), bean.getCategoria());
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }

    private void salvaValoriLista(Connection conn, String tabella, String colonna,
                                  int idEdizione, List<String> valori) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + tabella + " WHERE IdEdizione = ?")) {
            ps.setInt(1, idEdizione);
            ps.executeUpdate();
        }
        if (valori == null || valori.isEmpty()) return;

        String query = "INSERT INTO " + tabella + " (IdEdizione, " + colonna + ") VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            for (String valore : valori) {
                if (valore == null || valore.isBlank()) continue;
                ps.setInt(1, idEdizione);
                ps.setString(2, valore);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public synchronized ArrayList<Edizione> doRetrieveAll() throws SQLException {
        String query = "SELECT * FROM edizione ORDER BY Titolo";
        ArrayList<Edizione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Edizione edizione = mapResultSetToBean(rs);
                caricaAutoriCategorie(conn, edizione);
                lista.add(edizione);
            }
        }
        return lista;
    }

    @Override
    public synchronized Edizione doRetrieveByKey(Integer key) throws SQLException {
        String query = "SELECT * FROM edizione WHERE IdEdizione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Edizione edizione = mapResultSetToBean(rs);
                    caricaAutoriCategorie(conn, edizione);
                    return edizione;
                }
            }
        }
        return null;
    }

    public synchronized Edizione doRetrieveByISBN(String isbn) throws SQLException {
        String query = "SELECT * FROM edizione WHERE ISBN = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Edizione edizione = mapResultSetToBean(rs);
                    caricaAutoriCategorie(conn, edizione);
                    return edizione;
                }
            }
        }
        return null;
    }

    public synchronized boolean doExistISBN(String isbn) throws SQLException {
        String query = "SELECT IdEdizione FROM edizione WHERE ISBN = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public synchronized ArrayList<Edizione> doRetrieveByFilters(String titolo, String isbn,
            String editore, String autore, Set<String> categorie, String lingua,
            Boolean soloDisponibili) throws SQLException {

        StringBuilder query = new StringBuilder("SELECT DISTINCT e.* FROM edizione e WHERE 1 = 1");
        ArrayList<Object> parametri = new ArrayList<>();
        aggiungiFiltro(query, parametri, "e.Titolo", titolo);
        aggiungiFiltro(query, parametri, "e.ISBN", isbn);
        aggiungiFiltro(query, parametri, "e.Editore", editore);
        aggiungiFiltro(query, parametri, "e.Lingua", lingua);

        if (autore != null && !autore.isEmpty()) {
            query.append(" AND EXISTS (SELECT 1 FROM edizione_autore ea WHERE ea.IdEdizione = e.IdEdizione AND ea.Autore = ?)");
            parametri.add(autore);
        }
        ArrayList<String> categorieValide = new ArrayList<>();
        if (categorie != null) {
            for (String categoria : categorie) {
                if (categoria != null && !categoria.isBlank()) categorieValide.add(categoria);
            }
        }
        if (!categorieValide.isEmpty()) {
            query.append(" AND EXISTS (SELECT 1 FROM edizione_categoria ec WHERE ec.IdEdizione = e.IdEdizione AND ec.Categoria IN (");
            for (int i = 0; i < categorieValide.size(); i++) {
                if (i > 0) query.append(", ");
                query.append("?");
                parametri.add(categorieValide.get(i));
            }
            query.append("))");
        }
        if (Boolean.TRUE.equals(soloDisponibili)) {
            query.append(" AND EXISTS (SELECT 1 FROM copia c WHERE c.IdEdizione = e.IdEdizione AND c.Stato = 'DISPONIBILE')");
        }
        query.append(" ORDER BY e.Titolo");

        ArrayList<Edizione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query.toString())) {
            for (int i = 0; i < parametri.size(); i++) ps.setObject(i + 1, parametri.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Edizione edizione = mapResultSetToBean(rs);
                    caricaAutoriCategorie(conn, edizione);
                    lista.add(edizione);
                }
            }
        }
        return lista;
    }

    private void aggiungiFiltro(StringBuilder query, ArrayList<Object> parametri,
                                String colonna, String valore) {
        if (valore != null && !valore.isEmpty()) {
            query.append(" AND ").append(colonna).append(" = ?");
            parametri.add(valore);
        }
    }

    private void caricaAutoriCategorie(Connection conn, Edizione edizione) throws SQLException {
        ArrayList<String> autori = new ArrayList<>();
        String queryAutori = "SELECT Autore FROM edizione_autore WHERE IdEdizione = ? ORDER BY Autore";
        try (PreparedStatement ps = conn.prepareStatement(queryAutori)) {
            ps.setInt(1, edizione.getIdEdizione());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) autori.add(rs.getString("Autore"));
            }
        }
        ArrayList<String> categorie = new ArrayList<>();
        String queryCategorie = "SELECT Categoria FROM edizione_categoria WHERE IdEdizione = ? ORDER BY Categoria";
        try (PreparedStatement ps = conn.prepareStatement(queryCategorie)) {
            ps.setInt(1, edizione.getIdEdizione());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) categorie.add(rs.getString("Categoria"));
            }
        }
        edizione.setAutore(autori);
        edizione.setCategoria(categorie);
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM edizione WHERE IdEdizione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Edizione mapResultSetToBean(ResultSet rs) throws SQLException {
        Edizione edizione = new Edizione();
        edizione.setIdEdizione(rs.getInt("IdEdizione"));
        edizione.setIsbn(rs.getString("ISBN"));
        edizione.setTitolo(rs.getString("Titolo"));
        edizione.setLingua(rs.getString("Lingua"));
        java.sql.Date data = rs.getDate("DataPubblicazione");
        edizione.setDataPubblicazione(data == null ? null : new java.util.Date(data.getTime()));
        edizione.setEditore(rs.getString("Editore"));
        return edizione;
    }
}

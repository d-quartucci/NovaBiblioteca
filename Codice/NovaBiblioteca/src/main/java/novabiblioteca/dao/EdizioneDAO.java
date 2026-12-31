package novabiblioteca.dao;

import novabiblioteca.model.Edizione;
import novabiblioteca.model.LinguaEdizione;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import novabiblioteca.model.CategoriaEdizione;

/** DAO JDBC per le edizioni e le relative liste di autori e categorie. */
public class EdizioneDAO implements GenericDAO<Edizione, String> {

    private DataSource ds;

    public EdizioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Edizione bean) throws SQLException {
        String queryUpdate = "UPDATE edizione SET titolo = ?, lingua = ?, data_pubblicazione = ?, editore = ? WHERE isbn = ?";
        String querySave = "INSERT INTO edizione (isbn, titolo, editore, lingua, data_pubblicazione) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = ds.getConnection()) {
            boolean autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                boolean esiste;
                try (PreparedStatement ps = conn.prepareStatement("SELECT isbn FROM edizione WHERE isbn = ?")) {
                    ps.setString(1, bean.getIsbn());
                    try (ResultSet rs = ps.executeQuery()) {
                        esiste = rs.next();
                    }
                }

                if (esiste) {
                    try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                        ps.setString(1, bean.getTitolo());
                        ps.setString(2, bean.getLingua().name());
                        if (bean.getDataPubblicazione() == null) ps.setDate(3, null);
                        else ps.setDate(3, new java.sql.Date(bean.getDataPubblicazione().getTime()));
                        ps.setString(4, bean.getEditore());
                        ps.setString(5, bean.getIsbn());
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(querySave)) {
                        ps.setString(1, bean.getIsbn());
                        ps.setString(2, bean.getTitolo());
                        ps.setString(3, bean.getEditore());
                        ps.setString(4, bean.getLingua().name());
                        if (bean.getDataPubblicazione() == null) ps.setDate(5, null);
                        else ps.setDate(5, new java.sql.Date(bean.getDataPubblicazione().getTime()));
                        ps.executeUpdate();
                    }
                }
                salvaAutori(conn, bean.getIsbn(), bean.getAutore());
                salvaValoriLista(conn, "categoria_edizione", "categoria", bean.getIsbn(), bean.getCategoria());
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(autoCommit);
            }
        }
    }
    
    //Serve a inserire la lista di categorie nel database per l'edizione (veniva usato anche per gli autori, ma non segue l'ordine)
    private void salvaValoriLista(Connection conn, String tabella, String colonna,
                                  String isbn, List<?> valori) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + tabella + " WHERE isbn = ?")) {
            ps.setString(1, isbn);
            ps.executeUpdate();
        }
        if (valori == null || valori.isEmpty()) return;

        String query = "INSERT INTO " + tabella + " (isbn, " + colonna + ") VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            for (Object valore : valori) {
                if (valore == null || valore.toString().isBlank()) continue;
                ps.setString(1, isbn);
                //Non direttamente toString perché potrebbe essere un Enum
                ps.setString(2, valore instanceof Enum<?> en ? en.name() : valore.toString());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
    
    //Serve a salvare gli autori in ordine
    private void salvaAutori(Connection conn, String isbn, List<String> autori) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM autore_edizione WHERE isbn = ?")) {
            ps.setString(1, isbn);
            ps.executeUpdate();
        }

        String query = "INSERT INTO autore_edizione (isbn, autore, posizione) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            int posizione = 0;
            for (String autore : autori) {
                if (autore == null || autore.isBlank()) continue;
                ps.setString(1, isbn);
                ps.setString(2, autore);
                ps.setInt(3, posizione++);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public synchronized ArrayList<Edizione> doRetrieveAll() throws SQLException {
        String query = "SELECT * FROM edizione ORDER BY titolo";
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
    public synchronized Edizione doRetrieveByKey(String key) throws SQLException {
        String query = "SELECT * FROM edizione WHERE isbn = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, key);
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
        String query = "SELECT * FROM edizione WHERE isbn = ?";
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
        String query = "SELECT isbn FROM edizione WHERE isbn = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, isbn);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    public synchronized ArrayList<Edizione> doRetrieveByFilters(String titolo, String isbn, String editore, String autore, CategoriaEdizione categoria, LinguaEdizione lingua, Boolean soloDisponibili) throws SQLException {
    	//Costruisco la query sulla base dei filtri realmente immessi
        StringBuilder query = new StringBuilder("SELECT DISTINCT e.* FROM edizione e WHERE 1 = 1");

        ArrayList<Object> parametri = new ArrayList<>();

        aggiungiFiltro(query, parametri, "e.titolo", titolo);
        aggiungiFiltro(query, parametri, "e.isbn", isbn);
        aggiungiFiltro(query, parametri, "e.editore", editore);
        
        if (lingua != null) {
            query.append(" AND e.lingua = ?");
            parametri.add(lingua.name());
        }

        if (autore != null && !autore.isBlank()) {
            query.append(" AND EXISTS (SELECT 1 FROM autore_edizione ea WHERE ea.isbn = e.isbn AND ea.autore LIKE ?)");
            parametri.add("%" + autore + "%");
        }

        if (categoria != null) {
            query.append(" AND EXISTS (SELECT 1 FROM categoria_edizione ec WHERE ec.isbn = e.isbn AND ec.categoria = ?)");
            parametri.add(categoria.name());
        }

        if (Boolean.TRUE.equals(soloDisponibili)) {
            query.append(" AND EXISTS (SELECT 1 FROM copia c WHERE c.isbn = e.isbn AND c.stato = 'DISPONIBILE')");
        }

        query.append(" ORDER BY e.titolo");

        ArrayList<Edizione> lista = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query.toString())) {

            for (int i = 0; i < parametri.size(); i++) {
                ps.setObject(i + 1, parametri.get(i));
            }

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

    private void aggiungiFiltro(StringBuilder query, ArrayList<Object> parametri, String colonna, String valore) {
        if (valore != null && !valore.isEmpty()) {
            query.append(" AND ").append(colonna).append(" LIKE ?");
            parametri.add("%" + valore + "%");
        }
    }

    private void caricaAutoriCategorie(Connection conn, Edizione edizione) throws SQLException {
        ArrayList<String> autori = new ArrayList<>();
        String queryAutori = "SELECT autore FROM autore_edizione WHERE isbn = ? ORDER BY posizione";
        try (PreparedStatement ps = conn.prepareStatement(queryAutori)) {
            ps.setString(1, edizione.getIsbn());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) autori.add(rs.getString("autore"));
            }
        }
        ArrayList<CategoriaEdizione> categorie = new ArrayList<>();
        String queryCategorie = "SELECT categoria FROM categoria_edizione WHERE isbn = ? ORDER BY categoria";
        try (PreparedStatement ps = conn.prepareStatement(queryCategorie)) {
            ps.setString(1, edizione.getIsbn());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) categorie.add(CategoriaEdizione.valueOf(rs.getString("categoria")));
            }
        }
        edizione.setAutore(autori);
        edizione.setCategoria(categorie);
    }

    @Override
    public synchronized boolean doDeleteByKey(String key) throws SQLException {
        String query = "DELETE FROM edizione WHERE isbn = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, key);
            return ps.executeUpdate() > 0;
        }
    }
    
    public synchronized ArrayList<Edizione> doRetrieveRecenti() throws SQLException {
    	String query = "SELECT * FROM edizione ORDER BY data_pubblicazione DESC LIMIT 5";
    	ArrayList<Edizione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query.toString())) {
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
    
    public synchronized ArrayList<Edizione> doRetrieveRandom() throws SQLException {
    	String query = "SELECT * FROM edizione ORDER BY RAND() LIMIT 5";
    	ArrayList<Edizione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query.toString())) {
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

    @Override
    public Edizione mapResultSetToBean(ResultSet rs) throws SQLException {
        Edizione edizione = new Edizione();
        edizione.setIsbn(rs.getString("isbn"));
        edizione.setTitolo(rs.getString("titolo"));
        edizione.setLingua(LinguaEdizione.valueOf(rs.getString("lingua")));
        java.sql.Date data = rs.getDate("data_pubblicazione");
        edizione.setDataPubblicazione(data == null ? null : new java.util.Date(data.getTime()));
        edizione.setEditore(rs.getString("editore"));
        return edizione;
    }
}
package novabiblioteca.dao;

import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.StatoCopia;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

/** DAO JDBC per le prenotazioni. */
public class PrenotazioneDAO implements GenericDAO<Prenotazione, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT p.id_prenotazione, p.data_inizio, p.data_fine, "
            + "l.codice_fiscale AS LettoreCF, l.nome AS LettoreNome, l.cognome AS LettoreCognome, "
            + "c.id_copia, c.stato, c.isbn FROM prenotazione p "
            + "LEFT JOIN lettore_registrato l ON p.codice_fiscale = l.codice_fiscale "
            + "INNER JOIN copia c ON p.id_copia = c.id_copia "
            + "INNER JOIN edizione e ON c.isbn = e.isbn ";
    public PrenotazioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Prenotazione bean) throws SQLException {
        String queryUpdate = "UPDATE prenotazione SET data_inizio = ?, data_fine = ?, codice_fiscale = ?, id_copia = ? WHERE id_prenotazione = ?";
        String querySave = "INSERT INTO prenotazione (data_inizio, data_fine, codice_fiscale, id_copia) VALUES (?, ?, ?, ?)";
        if (bean.getPrenotante() == null || bean.getPrenotante().getCodiceFiscale() == null || bean.getCopiaPrenotata() == null) {
            throw new SQLException("Prenotazione priva di lettore o copia associata.");
        }

        try (Connection conn = ds.getConnection()) {
            if (bean.getIdPrenotazione() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(5, bean.getIdPrenotazione());
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(querySave, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    impostaParametri(ps, bean);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) bean.setIdPrenotazione(rs.getInt(1));
                    }
                }
            }
        }
    }

    private void impostaParametri(PreparedStatement ps, Prenotazione bean) throws SQLException {
        if (bean.getDataInizio() == null) ps.setDate(1, null);
        else ps.setDate(1, new java.sql.Date(bean.getDataInizio().getTime()));
        if (bean.getDataFine() == null) ps.setDate(2, null);
        else ps.setDate(2, new java.sql.Date(bean.getDataFine().getTime()));
        ps.setString(3, bean.getPrenotante().getCodiceFiscale());
        ps.setInt(4, bean.getCopiaPrenotata().getIdCopia());
    }

    @Override
    public synchronized ArrayList<Prenotazione> doRetrieveAll() throws SQLException {
        ArrayList<Prenotazione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY p.data_inizio ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Prenotazione doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE p.id_prenotazione = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Prenotazione> doRetrieveByData(Date data) throws SQLException {

        ArrayList<Prenotazione> lista = new ArrayList<>();

        String query = QUERY_JOIN + " WHERE p.data_inizio = ?";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setDate(1, data);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapResultSetToBean(rs));
                }
            }
        }
        return lista;
    }
    
    public synchronized ArrayList<Prenotazione> doRetrieveAttiveByCodiceFiscale(String codiceFiscale) throws SQLException {
        String query = QUERY_JOIN + " WHERE l.codice_fiscale = ? AND p.data_fine >= CURRENT_DATE ORDER BY p.data_inizio";
        ArrayList<Prenotazione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    public synchronized Prenotazione doRetrieveAttivaByCopia(int idCopia) throws SQLException {
        String query = QUERY_JOIN + " WHERE c.id_copia = ? AND p.data_fine >= CURRENT_DATE";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idCopia);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM prenotazione WHERE id_prenotazione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Prenotazione mapResultSetToBean(ResultSet rs) throws SQLException {
        Prenotazione prenotazione = new Prenotazione();
        prenotazione.setIdPrenotazione(rs.getInt("id_prenotazione"));
        java.sql.Date dataInizio = rs.getDate("data_inizio");
        java.sql.Date dataFine = rs.getDate("data_fine");
        prenotazione.setDataInizio(dataInizio == null ? null : new java.util.Date(dataInizio.getTime()));
        prenotazione.setDataFine(dataFine == null ? null : new java.util.Date(dataFine.getTime()));

        LettoreRegistrato lettore = new LettoreRegistrato();
        lettore.setCodiceFiscale(rs.getString("LettoreCF"));
        lettore.setNome(rs.getString("LettoreNome"));
        lettore.setCognome(rs.getString("LettoreCognome"));
        prenotazione.setPrenotante(lettore);

        Copia copia = new Copia();
        copia.setIdCopia(rs.getInt("id_copia"));
        copia.setStato(StatoCopia.valueOf(rs.getString("stato")));
        Edizione edizione = new Edizione();
        edizione.setIsbn(rs.getString("isbn"));
        copia.setEdizione(edizione);
        prenotazione.setCopiaPrenotata(copia);
        return prenotazione;
    }

    //per l'autodelete delle prenotazioni scadute
    public synchronized ArrayList<Prenotazione> doRetrieveScadute() throws SQLException {
        String query = QUERY_JOIN
                + " WHERE p.data_fine < CURRENT_DATE"
                + " ORDER BY p.data_fine";

        ArrayList<Prenotazione> lista = new ArrayList<>();

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query); //prendi le prenotazioni scadute dal database
             ResultSet rs = ps.executeQuery())/*end of try-with-resources resource initialization*/ {
            while (rs.next()) {
                lista.add(mapResultSetToBean(rs));
            }
        }

        return lista;
    }
}
package novabiblioteca.dao;

import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.model.StatoCopia;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

/** DAO JDBC per le prenotazioni. */
public class PrenotazioneDAO implements GenericDAO<Prenotazione, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT p.IdPrenotazione, p.DataInizio, p.DataFine, "
            + "l.IdLettore AS LettoreId, l.CodiceFiscale AS LettoreCF, l.Nome AS LettoreNome, l.Cognome AS LettoreCognome, "
            + "c.IdCopia, c.Stato, c.IdEdizione FROM prenotazione p "
            + "INNER JOIN lettore l ON p.IdLettore = l.IdLettore "
            + "INNER JOIN copia c ON p.IdCopia = c.IdCopia ";

    public PrenotazioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Prenotazione bean) throws SQLException {
        String queryUpdate = "UPDATE prenotazione SET DataInizio = ?, DataFine = ?, IdLettore = ?, IdCopia = ? WHERE IdPrenotazione = ?";
        String querySave = "INSERT INTO prenotazione (DataInizio, DataFine, IdLettore, IdCopia) VALUES (?, ?, ?, ?)";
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
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY p.DataInizio DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    @Override
    public synchronized Prenotazione doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE p.IdPrenotazione = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Prenotazione> doRetrieveAttiveByCodiceFiscale(String codiceFiscale) throws SQLException {
        String query = QUERY_JOIN + " WHERE l.CodiceFiscale = ? AND (p.DataFine IS NULL OR p.DataFine >= CURRENT_DATE) ORDER BY p.DataInizio";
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
        String query = QUERY_JOIN + " WHERE c.IdCopia = ? AND (p.DataFine IS NULL OR p.DataFine >= CURRENT_DATE)";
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
        String query = "DELETE FROM prenotazione WHERE IdPrenotazione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Prenotazione mapResultSetToBean(ResultSet rs) throws SQLException {
        Prenotazione prenotazione = new Prenotazione();
        prenotazione.setIdPrenotazione(rs.getInt("IdPrenotazione"));
        java.sql.Date dataInizio = rs.getDate("DataInizio");
        java.sql.Date dataFine = rs.getDate("DataFine");
        prenotazione.setDataInizio(dataInizio == null ? null : new java.util.Date(dataInizio.getTime()));
        prenotazione.setDataFine(dataFine == null ? null : new java.util.Date(dataFine.getTime()));

        LettoreRegistrato lettore = new LettoreRegistrato();
        lettore.setCodiceFiscale(rs.getString("LettoreCF"));
        lettore.setNome(rs.getString("LettoreNome"));
        lettore.setCognome(rs.getString("LettoreCognome"));
        prenotazione.setPrenotante(lettore);

        Copia copia = new Copia();
        copia.setIdCopia(rs.getInt("IdCopia"));
        copia.setStato(StatoCopia.valueOf(rs.getString("Stato")));
        Edizione edizione = new Edizione();
        edizione.setIdEdizione(rs.getInt("IdEdizione"));
        copia.setEdizione(edizione);
        prenotazione.setCopiaPrenotata(copia);
        return prenotazione;
    }
    
    //per l'autodelete delle prenotazioni scadute
    public synchronized ArrayList<Prenotazione> doRetrieveScadute() throws SQLException {
        String query = QUERY_JOIN
                + " WHERE p.DataFine IS NOT NULL AND p.DataFine < CURRENT_DATE"
                + " ORDER BY p.DataFine";
        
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

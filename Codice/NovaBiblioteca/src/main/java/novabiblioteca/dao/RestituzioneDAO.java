package novabiblioteca.dao;

import novabiblioteca.model.AccountOperatore;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.Restituzione;
import novabiblioteca.model.StatoCopia;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

public class RestituzioneDAO implements GenericDAO<Restituzione, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT r.*, p.data_inizio AS PrestitoDataInizio, p.data_scadenza, "
            + "p.attivo, p.id_prestito, p.codice_fiscale AS LettoreCF, "
            + "l.nome AS LettoreNome, l.cognome AS LettoreCognome, p.id_copia AS IdCopia, c.stato AS CopiaStato, "
            + "c.isbn, a.id_account AS OperatoreId, a.email AS OperatoreEmail, a.password_hash AS OperatorePassword "
            + "FROM restituzione r INNER JOIN prestito p ON r.id_prestito = p.id_prestito "
            + "LEFT JOIN lettore_registrato l ON p.codice_fiscale = l.codice_fiscale "
            + "INNER JOIN copia c ON p.id_copia = c.id_copia "
            + "INNER JOIN edizione e ON c.isbn = e.isbn "
            + "LEFT JOIN account_operatore ao ON r.id_operatore = ao.id_account "
            + "LEFT JOIN account a ON ao.id_account = a.id_account ";

    public RestituzioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Restituzione bean) throws SQLException {
        String queryUpdate = "UPDATE restituzione SET data_restituzione = ?, ritardo = ?, id_operatore = ?, id_prestito = ? WHERE id_restituzione = ?";
        String querySave = "INSERT INTO restituzione (data_restituzione, ritardo, id_operatore, id_prestito) VALUES (?, ?, ?, ?)";
        
        if (bean.getRegistrataDa() == null || bean.getRegistrataDa().getIdAccount() <= 0) {
            throw new SQLException("La restituzione deve essere associata a un operatore.");
        }
        
        if (bean.getDataRestituzione() == null) {
            throw new SQLException("La data di restituzione è obbligatoria.");
        }

        if (bean.getGiorniRitardoRestituzione() < 0) {
            throw new SQLException("Il ritardo non può essere negativo.");
        }
        
        if (bean.getPrestito() == null || bean.getPrestito().getIdPrestito() <= 0) {
            throw new SQLException("La restituzione deve essere associata a un prestito esistente.");
        }
        try (Connection conn = ds.getConnection()) {
            if (bean.getIdRestituzione() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(5, bean.getIdRestituzione());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Restituzione non trovata.");
                    }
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
        ps.setInt(2, bean.getGiorniRitardoRestituzione());
        ps.setInt(3, bean.getRegistrataDa().getIdAccount());
        ps.setInt(4, bean.getPrestito().getIdPrestito());
    }

    @Override
    public synchronized ArrayList<Restituzione> doRetrieveAll() throws SQLException {
        ArrayList<Restituzione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY r.data_restituzione DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }
    
    public synchronized ArrayList<Restituzione> doRetrieveByData(Date data) throws SQLException {

        ArrayList<Restituzione> lista = new ArrayList<>();

        String query = QUERY_JOIN + " WHERE r.data_restituzione = ?";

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

    @Override
    public synchronized Restituzione doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE r.id_restituzione = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized Restituzione doRetrieveByPrestitoId(int idPrestito) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE r.id_prestito = ?")) {
            ps.setInt(1, idPrestito);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM restituzione WHERE id_restituzione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Restituzione mapResultSetToBean(ResultSet rs) throws SQLException {
        Restituzione restituzione = new Restituzione();
        restituzione.setIdRestituzione(rs.getInt("id_restituzione"));
        java.sql.Date dataRestituzione = rs.getDate("data_restituzione");
        restituzione.setDataRestituzione(dataRestituzione == null ? null : new java.util.Date(dataRestituzione.getTime()));
        restituzione.setGiorniRitardoRestituzione(rs.getInt("ritardo"));

        Prestito prestito = new Prestito();
        prestito.setIdPrestito(rs.getInt("id_prestito"));
        java.sql.Date dataInizio = rs.getDate("PrestitoDataInizio");
        java.sql.Date dataScadenza = rs.getDate("data_scadenza");
        prestito.setDataInizio(dataInizio == null ? null : new java.util.Date(dataInizio.getTime()));
        prestito.setDataScadenza(dataScadenza == null ? null : new java.util.Date(dataScadenza.getTime()));
        prestito.setIsAttiva(rs.getBoolean("attivo"));

        String codiceFiscale = rs.getString("LettoreCF");

        Lettore lettore;

        String nome = rs.getString("LettoreNome");

        if (nome != null) {

            LettoreRegistrato registrato = new LettoreRegistrato();

            registrato.setCodiceFiscale(codiceFiscale);
            registrato.setNome(nome);
            registrato.setCognome(rs.getString("LettoreCognome"));

            lettore = registrato;

        } else {

            lettore = new Lettore(codiceFiscale);
        }

        prestito.setLettore(lettore);

        Copia copia = new Copia();
        copia.setIdCopia(rs.getInt("IdCopia"));
        copia.setStato(StatoCopia.valueOf(rs.getString("CopiaStato")));
        Edizione edizione = new Edizione();
        edizione.setIsbn(rs.getString("isbn"));
        copia.setEdizione(edizione);
        prestito.setCopia(copia);
        restituzione.setPrestito(prestito);
        prestito.setRestituzione(restituzione);

        int idOperatore = rs.getInt("OperatoreId");
        if (!rs.wasNull()) {
            restituzione.setRegistrataDa(new AccountOperatore(idOperatore,
                    rs.getString("OperatoreEmail"), rs.getString("OperatorePassword")));
        }
        return restituzione;
    }
}
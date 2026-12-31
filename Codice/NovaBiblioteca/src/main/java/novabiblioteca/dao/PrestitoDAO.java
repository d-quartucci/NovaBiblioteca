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

public class PrestitoDAO implements GenericDAO<Prestito, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT p.*, p.codice_fiscale AS LettoreCF, "
            + "l.nome AS LettoreNome, l.cognome AS LettoreCognome, c.id_copia AS CopiaId, c.stato AS CopiaStato, "
            + "c.isbn, a.id_account AS OperatoreId, a.email AS OperatoreEmail, a.password_hash AS OperatorePassword, "
            + "r.id_restituzione AS IdRestituzione, r.data_restituzione AS DataRestituzione, r.ritardo "
            + "FROM prestito p LEFT JOIN lettore_registrato l ON p.codice_fiscale = l.codice_fiscale "
            + "INNER JOIN copia c ON p.id_copia = c.id_copia "
            + "INNER JOIN edizione e ON c.isbn = e.isbn "
            + "LEFT JOIN account_operatore ao ON p.id_operatore = ao.id_account "
            + "LEFT JOIN account a ON ao.id_account = a.id_account "
            + "LEFT JOIN restituzione r ON r.id_prestito = p.id_prestito ";

    public PrestitoDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Prestito bean) throws SQLException {
        String queryUpdate = "UPDATE prestito SET data_inizio = ?, data_scadenza = ?, attivo = ?, codice_fiscale = ?, id_copia = ?, id_operatore = ? WHERE id_prestito = ?";
        String querySave = "INSERT INTO prestito (data_inizio, data_scadenza, attivo, codice_fiscale, id_copia, id_operatore) VALUES (?, ?, ?, ?, ?, ?)";
        String queryLettore = "INSERT INTO lettore (codice_fiscale) VALUES (?) " + "ON DUPLICATE KEY UPDATE " + "codice_fiscale = VALUES(codice_fiscale)";
        if (bean == null) {
            throw new SQLException("Prestito non valido.");
        }

        if (bean.getRegistratoDa() == null || bean.getRegistratoDa().getIdAccount() <= 0) {
            throw new SQLException("Il prestito deve essere associato a un operatore.");
        }
        
        if (bean.getLettore() == null || bean.getLettore().getCodiceFiscale() == null || bean.getCopia() == null) {
            throw new SQLException("Il prestito deve avere un lettore e una copia associati.");
        }

        try (Connection conn = ds.getConnection()) {
        	//Verifica che esiste il codice fiscale a cui fare riferimento
        	try (PreparedStatement ps = conn.prepareStatement(queryLettore)) {
                ps.setString(1, bean.getLettore().getCodiceFiscale());
                ps.executeUpdate();
            }
            if (bean.getIdPrestito() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(7, bean.getIdPrestito());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Prestito non trovato.");
                    }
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
        ps.setString(4, bean.getLettore().getCodiceFiscale());
        ps.setInt(5, bean.getCopia().getIdCopia());
        ps.setInt(6, bean.getRegistratoDa().getIdAccount());
    }

    @Override
    public synchronized ArrayList<Prestito> doRetrieveAll() throws SQLException {
        ArrayList<Prestito> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY p.data_inizio ASC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }

    public synchronized ArrayList<Prestito> doRetrieveByData(Date data) throws SQLException {

        ArrayList<Prestito> lista = new ArrayList<>();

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
    
    @Override
    public synchronized Prestito doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE p.id_prestito = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Prestito> doRetrieveByCodiceFiscale(String codiceFiscale) throws SQLException {
        ArrayList<Prestito> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE p.codice_fiscale = ? ORDER BY p.data_inizio DESC")) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    public synchronized boolean doExistsByKey(Integer idPrestito) throws SQLException {
        String query = "SELECT id_prestito FROM prestito WHERE id_prestito = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idPrestito);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public synchronized boolean doDeleteByKey(Integer key) throws SQLException {
        String query = "DELETE FROM prestito WHERE id_prestito = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Prestito mapResultSetToBean(ResultSet rs) throws SQLException {
        Prestito prestito = new Prestito();
        prestito.setIdPrestito(rs.getInt("id_prestito"));
        java.sql.Date dataInizio = rs.getDate("data_inizio");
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
        copia.setIdCopia(rs.getInt("CopiaId"));
        copia.setStato(StatoCopia.valueOf(rs.getString("CopiaStato")));
        Edizione edizione = new Edizione();
        edizione.setIsbn(rs.getString("isbn"));
        copia.setEdizione(edizione);
        prestito.setCopia(copia);

        int idOperatore = rs.getInt("OperatoreId");
        if (!rs.wasNull()) {
            prestito.setRegistratoDa(new AccountOperatore(idOperatore,
                    rs.getString("OperatoreEmail"), rs.getString("OperatorePassword")));
        }
        int idRestituzione = rs.getInt("IdRestituzione");
        if (!rs.wasNull()) {
            Restituzione restituzione = new Restituzione();
            restituzione.setIdRestituzione(idRestituzione);
            java.sql.Date data = rs.getDate("DataRestituzione");
            restituzione.setDataRestituzione(data == null ? null : new java.util.Date(data.getTime()));
            restituzione.setGiorniRitardoRestituzione(rs.getInt("ritardo"));
            prestito.setRestituzione(restituzione);
        }
        return prestito;
    }
}
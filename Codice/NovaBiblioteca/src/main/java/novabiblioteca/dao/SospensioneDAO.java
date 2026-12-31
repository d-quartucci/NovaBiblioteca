package novabiblioteca.dao;

import novabiblioteca.model.AccountOperatore;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.Sospensione;
import novabiblioteca.model.StatoSospensione;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import javax.sql.DataSource;

public class SospensioneDAO implements GenericDAO<Sospensione, Integer> {

    private DataSource ds;
    private static final String QUERY_JOIN = "SELECT s.*, s.codice_fiscale AS LettoreCF, "
            + "l.nome AS LettoreNome, l.cognome AS LettoreCognome, a.id_account AS OperatoreId, "
            + "a.email AS OperatoreEmail, a.password_hash AS OperatorePassword FROM sospensione s "
            + "LEFT JOIN lettore_registrato l ON s.codice_fiscale = l.codice_fiscale "
            + "LEFT JOIN account_operatore ao ON s.id_operatore = ao.id_account "
            + "LEFT JOIN account a ON ao.id_account = a.id_account ";

    public SospensioneDAO(DataSource ds) {
        this.ds = ds;
    }

    @Override
    public synchronized void doSaveOrUpdate(Sospensione bean) throws SQLException {
        String queryUpdate = "UPDATE sospensione SET data_inizio = ?, motivazione = ?, data_fine = ?, stato = ?, id_operatore = ?, codice_fiscale = ? WHERE id_sospensione = ?";
        String querySave = "INSERT INTO sospensione (data_inizio, motivazione, data_fine, stato, id_operatore, codice_fiscale) VALUES (?, ?, ?, ?, ?, ?)";
        String queryLettore = "INSERT INTO lettore (codice_fiscale) VALUES (?) " + "ON DUPLICATE KEY UPDATE " + "codice_fiscale = VALUES(codice_fiscale)";
        
        if (bean.getLettore() == null || bean.getLettore().getCodiceFiscale() == null) {
            throw new SQLException("La sospensione deve essere associata a un lettore persistito.");
        }
        
        if (bean.getDataInizio() == null || bean.getDataFine() == null) {
            throw new SQLException("La data di inizio e la data di fine sono obbligatorie.");
        }
        
        if (!bean.getDataFine().after(bean.getDataInizio())) {
            throw new SQLException("La data di fine deve essere successiva alla data di inizio.");
        }
        
        if (bean.getRegistrataDa() == null || bean.getRegistrataDa().getIdAccount() <= 0) {
            throw new SQLException("La sospensione deve essere associata a un operatore.");
        }

        try (Connection conn = ds.getConnection()) {
        	//Verifica che esiste il codice fiscale a cui fare riferimento
        	try (PreparedStatement ps = conn.prepareStatement(queryLettore)) {
                ps.setString(1, bean.getLettore().getCodiceFiscale());
                ps.executeUpdate();
            }
            if (bean.getIdSospensione() > 0) {
                try (PreparedStatement ps = conn.prepareStatement(queryUpdate)) {
                    impostaParametri(ps, bean);
                    ps.setInt(7, bean.getIdSospensione());
                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Sospensione non trovata.");
                    }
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
    	ps.setDate(1,new java.sql.Date(bean.getDataInizio().getTime()));
    	ps.setString(2, bean.getMotivazione());
    	ps.setDate(3,new java.sql.Date(bean.getDataFine().getTime()));
        ps.setString(4, bean.getStatoSospensione().name());
        ps.setInt(5, bean.getRegistrataDa().getIdAccount());
        ps.setString(6, bean.getLettore().getCodiceFiscale());
    }

    @Override
    public synchronized ArrayList<Sospensione> doRetrieveAll() throws SQLException {
        ArrayList<Sospensione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " ORDER BY s.data_inizio DESC");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapResultSetToBean(rs));
        }
        return lista;
    }
    
    public synchronized ArrayList<Sospensione> doRetrieveByData(Date data) throws SQLException {

        ArrayList<Sospensione> lista = new ArrayList<>();

        String query = QUERY_JOIN + " WHERE s.data_inizio = ?";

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
    public synchronized Sospensione doRetrieveByKey(Integer key) throws SQLException {
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE s.id_sospensione = ?")) {
            ps.setInt(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapResultSetToBean(rs);
            }
        }
        return null;
    }

    public synchronized ArrayList<Sospensione> doRetrieveByCodiceFiscale(String codiceFiscale) throws SQLException {
        ArrayList<Sospensione> lista = new ArrayList<>();
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(QUERY_JOIN + " WHERE s.codice_fiscale = ? ORDER BY s.data_inizio DESC")) {
            ps.setString(1, codiceFiscale);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapResultSetToBean(rs));
            }
        }
        return lista;
    }

    public synchronized boolean doExistsAttivaByCodiceFiscale(String codiceFiscale) throws SQLException {

        String query = "SELECT s.id_sospensione "
                + "FROM sospensione s "
                + "WHERE s.codice_fiscale = ? "
                + "AND s.stato = 'ATTIVA' "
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
        String query = "DELETE FROM sospensione WHERE id_sospensione = ?";
        try (Connection conn = ds.getConnection(); PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, key);
            return ps.executeUpdate() > 0;
        }
    }
    
    public synchronized Sospensione doRetrieveAttivaByCodiceFiscale(String codiceFiscale) throws SQLException {

        String query = QUERY_JOIN
                + " WHERE s.codice_fiscale = ? "
                + "AND s.stato = 'ATTIVA' "
                + "AND s.data_fine >= CURRENT_DATE "
                + "LIMIT 1";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, codiceFiscale);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapResultSetToBean(rs);
                }
            }
        }

        return null;
    }

    /**
     * Termina tutte le sospensioni attive con data di fine trascorsa.
     *
     * @return numero di sospensioni terminate
     */
    public synchronized int doTerminaScadute() throws SQLException {

        String query = "UPDATE sospensione "
                + "SET stato = ? "
                + "WHERE stato = ? "
                + "AND data_fine IS NOT NULL "
                + "AND data_fine < CURRENT_DATE";

        try (Connection conn = ds.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, StatoSospensione.TERMINATA.name());
            ps.setString(2, StatoSospensione.ATTIVA.name());

            return ps.executeUpdate();
        }
    }
    
    @Override
    public Sospensione mapResultSetToBean(ResultSet rs) throws SQLException {
        Sospensione sospensione = new Sospensione();
        sospensione.setIdSospensione(rs.getInt("id_sospensione"));
        java.sql.Date dataInizio = rs.getDate("data_inizio");
        java.sql.Date dataFine = rs.getDate("data_fine");
        sospensione.setDataInizio(dataInizio == null ? null : new java.util.Date(dataInizio.getTime()));
        sospensione.setDataFine(dataFine == null ? null : new java.util.Date(dataFine.getTime()));
        sospensione.setMotivazione(rs.getString("motivazione"));
        sospensione.setStatoSospensione(StatoSospensione.valueOf(rs.getString("stato")));
        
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

        sospensione.setLettore(lettore);
        
        int idOperatore = rs.getInt("OperatoreId");
        if (!rs.wasNull()) {
            sospensione.setRegistrataDa(new AccountOperatore(idOperatore,
                    rs.getString("OperatoreEmail"), rs.getString("OperatorePassword")));
        }
        return sospensione;
    }

}
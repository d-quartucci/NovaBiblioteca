package it.unisa.novabiblioteca.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

// Interfaccia generica per i DAO
public interface GenericDAO<E, K> {

    void doSaveOrUpdate(E bean) throws SQLException;

    ArrayList<E> doRetrieveAll() throws SQLException;

    E doRetrieveByKey(K key) throws SQLException;

    boolean doDeleteByKey(K key) throws SQLException;

    E mapResultSetToBean(ResultSet rs) throws SQLException;
}

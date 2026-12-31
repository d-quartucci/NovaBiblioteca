package novabiblioteca.service;

import novabiblioteca.dao.CopiaDAO;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.StatoCopia;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

public class GestoreCopia {

    private CopiaDAO copiaDAO;


    public GestoreCopia() {
    	try {
            Context env = (Context) new InitialContext().lookup("java:comp/env");
            DataSource ds = (DataSource) env.lookup("jdbc/NovaBibliotecaDB");
            this.copiaDAO = new CopiaDAO(ds);
        } catch (NamingException e) {
            throw new IllegalStateException("Configurazione JNDI mancante.", e);
        }
    }

    public void prestaCopia(Copia copia) throws SQLException, IllegalArgumentException, IllegalStateException {
    	if (copia == null) throw new IllegalArgumentException("Copia obbligatoria.");
    	if (copia.getStato() != StatoCopia.DISPONIBILE && copia.getStato() != StatoCopia.RISERVATA) {
            throw new IllegalStateException("La copia non è disponibile.");
        }
        copia.setStato(StatoCopia.PRESTATA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public Copia aggiungiCopia(Edizione edizione) throws SQLException, IllegalArgumentException {
        if (edizione == null || edizione.getIsbn() == null) {
            throw new IllegalArgumentException("È necessaria un'edizione già presente nel catalogo.");
        }
        Copia copia = new Copia(StatoCopia.DISPONIBILE, edizione);
        copiaDAO.doSaveOrUpdate(copia);
        return copia;
    }

    public void rimuoviCopia(Copia copia) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (copia == null) throw new IllegalArgumentException("Copia obbligatoria.");
        if (copia.getStato() != StatoCopia.DISPONIBILE) {
            throw new IllegalStateException("È possibile rimuovere soltanto una copia disponibile.");
        }
        copia.setStato(StatoCopia.INATTIVA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public boolean verificaDisponibilita(Copia copia) {
        return copia != null && copia.getStato() == StatoCopia.DISPONIBILE;
    }

    public void riservaCopia(Copia copia, LettoreRegistrato lettore) throws SQLException, IllegalArgumentException, IllegalStateException{
        if (copia == null || lettore == null) throw new IllegalArgumentException("Copia e lettore sono obbligatori.");
        if (copia.getStato() != StatoCopia.DISPONIBILE) {
            throw new IllegalStateException("La copia non è disponibile.");
        }

        copia.setStato(StatoCopia.RISERVATA);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public void rilasciaCopia(Copia copia) throws SQLException, IllegalArgumentException, IllegalStateException {
        if (copia == null) throw new IllegalArgumentException("Copia obbligatoria.");
        if (copia.getStato() == StatoCopia.INATTIVA) {
            throw new IllegalStateException("Una copia inattiva non può essere rilasciata.");
        }
        copia.setStato(StatoCopia.DISPONIBILE);
        copiaDAO.doSaveOrUpdate(copia);
    }

    public Set<Copia> getCopieByEdizione(Edizione edizione) throws SQLException, IllegalArgumentException {
        if (edizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        ArrayList<Copia> lista = copiaDAO.doRetrieveByEdizione(edizione.getIsbn());
        return new LinkedHashSet<>(lista);
    }
    
    public Set<Copia> getCopieAttiveByEdizione(Edizione edizione) throws SQLException, IllegalArgumentException {
        if (edizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        ArrayList<Copia> lista = copiaDAO.doRetrieveByEdizione(edizione.getIsbn());
        //Rimuove tutte le copia inattive
        lista.removeIf(c -> c.getStato() == StatoCopia.INATTIVA);
        return new LinkedHashSet<>(lista);
    }
    
    public Copia getCopiaById(int idCopia) throws SQLException, IllegalArgumentException {
    	if(idCopia <= 0) {
    		throw new IllegalArgumentException("ID copia non valido.");
    	}
    	return copiaDAO.doRetrieveByKey(idCopia);
    }
    
    public Copia ricercaCopiaDisponibile(Edizione edizione) throws SQLException, IllegalArgumentException {
        if (edizione == null) throw new IllegalArgumentException("Edizione obbligatoria.");
        return copiaDAO.doRetrievePrimaDisponibileByEdizione(edizione.getIsbn());
    }
}

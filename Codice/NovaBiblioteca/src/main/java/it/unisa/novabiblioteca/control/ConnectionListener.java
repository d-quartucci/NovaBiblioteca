package it.unisa.novabiblioteca.control;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Recupera il DataSource configurato in Tomcat e lo rende disponibile alle
 * servlet tramite ServletContext, seguendo il ConnectionListener di MelodiaCenter.
 */
@WebListener
public class ConnectionListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try {
            Context initCtx = new InitialContext();
            Context envCtx = (Context) initCtx.lookup("java:comp/env");
            DataSource ds = (DataSource) envCtx.lookup("jdbc/NovaBibliotecaDB");

            ServletContext context = sce.getServletContext();
            context.setAttribute("ds", ds);
            System.out.println("> ConnectionListener: DataSource NovaBiblioteca inizializzato con successo.\n");
        } catch (NamingException ex) {
            System.out.println("> ConnectionListener: errore di naming nell'inizializzazione del DataSource NovaBiblioteca.\n");
            ex.printStackTrace();
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // Il DataSource è gestito dal container Tomcat.
    }
}

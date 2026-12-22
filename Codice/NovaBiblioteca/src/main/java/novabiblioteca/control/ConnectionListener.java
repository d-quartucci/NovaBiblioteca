
package novabiblioteca.control;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import novabiblioteca.service.GestorePrenotazione;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Recupera il DataSource configurato in Tomcat, lo rende disponibile alle
 * servlet e avvia il controllo periodico delle prenotazioni scadute.
 */
@WebListener
public class ConnectionListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext(); // ottiene dall'evento di avvio (ServletContextEvent) il ServletContext.
        // serve a salvare il ds in application scope, le servlet lo recuperano con getServletContext().getAttribute("ds")
        
        try {
            Context initCtx = new InitialContext();
            Context envCtx = (Context) initCtx.lookup("java:comp/env");

            DataSource ds = (DataSource) envCtx.lookup("jdbc/NovaBibliotecaDB");

            if (ds == null) {
                throw new IllegalStateException("DataSource non disponibile.");
            }

            // Rende il DataSource disponibile anche alle Servlet.
            context.setAttribute("ds", ds);

            context.log("ConnectionListener: DataSource inizializzato.");

            // Recupera la durata configurata in web.xml.
            String giorniConfigurati =
                    context.getInitParameter("giorniValiditaPrenotazione");

            if (giorniConfigurati == null || giorniConfigurati.isBlank()) {
                throw new IllegalArgumentException(
                        "Parametro giorniValiditaPrenotazione mancante.");
            }

            int giorniValiditaPrenotazione =
                    Integer.parseInt(giorniConfigurati);

            GestorePrenotazione gestore =
                    new GestorePrenotazione(ds, giorniValiditaPrenotazione);

            avviaControlloPrenotazioniScadute(context, gestore);

        } catch (NamingException | RuntimeException ex) {
            context.log(
                    "ConnectionListener: errore durante l'inizializzazione.",
                    ex
            );
        }
    }

    private void avviaControlloPrenotazioniScadute(
            ServletContext context,
            GestorePrenotazione gestore) {

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(
                    r,
                    "NovaBiblioteca-PrenotazioniScadute"
            );
            thread.setDaemon(true);
            return thread;
        });

        // Primo controllo all'avvio, poi ogni 6 ore.
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                int eliminate = gestore.eliminaPrenotazioniScadute();

                if (eliminate > 0) {
                    context.log(
                            "ConnectionListener: eliminate "
                            + eliminate
                            + " prenotazioni scadute."
                    );
                }

            } catch (Exception ex) {
                context.log(
                        "ConnectionListener: errore durante "
                        + "l'eliminazione delle prenotazioni scadute.",
                        ex
                );
            }
        }, 0, 6, TimeUnit.HOURS);

        context.log(
                "ConnectionListener: controllo prenotazioni "
                + "pianificato ogni 6 ore."
        );
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
}
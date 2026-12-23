
package novabiblioteca.control;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import novabiblioteca.service.GestorePrenotazione;
import novabiblioteca.service.GestoreSospensione;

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

            int giorniValiditaPrenotazione =
                    leggiInteroPositivo(context, "giorniValiditaPrenotazione");
            int intervalloControlloPrenotazioniOre =
                    leggiInteroPositivo(context, "intervalloControlloPrenotazioniOre");
            int intervalloControlloSospensioniMinuti =
                    leggiInteroPositivo(context, "intervalloControlloSospensioniMinuti");

            GestorePrenotazione gestorePrenotazione =
                    new GestorePrenotazione(ds, giorniValiditaPrenotazione);
            GestoreSospensione gestoreSospensione =
                    new GestoreSospensione(ds);

            avviaControlliPeriodici(
                    context,
                    gestorePrenotazione,
                    gestoreSospensione,
                    intervalloControlloPrenotazioniOre,
                    intervalloControlloSospensioniMinuti
            );

        } catch (NamingException | RuntimeException ex) {
            context.log(
                    "ConnectionListener: errore durante l'inizializzazione.",
                    ex
            );
        }
    }
    
    
    private int leggiInteroPositivo(ServletContext context, String nomeParametro) {
        String valore = context.getInitParameter(nomeParametro);

        if (valore == null || valore.isBlank()) {
            throw new IllegalArgumentException(
                    "Parametro " + nomeParametro + " mancante."
            );
        }

        try {
            int numero = Integer.parseInt(valore);

            if (numero <= 0) {
                throw new IllegalArgumentException(
                        "Il parametro " + nomeParametro + " deve essere positivo."
                );
            }

            return numero;

        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Il parametro " + nomeParametro + " deve essere un numero intero.",
                    ex
            );
        }
    }
    

    private void avviaControlliPeriodici(
            ServletContext context,
            GestorePrenotazione gestorePrenotazione,
            GestoreSospensione gestoreSospensione,
            int intervalloPrenotazioniOre,
            int intervalloSospensioniMinuti) {

    	scheduler = Executors.newScheduledThreadPool(2, r -> {
    	    Thread thread = new Thread(
    	            r,
    	            "NovaBiblioteca-Scheduler"
    	    );
    	    thread.setDaemon(true);
    	    return thread;
    	});

        // Controllo prenotazioni.
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                int eliminate =
                        gestorePrenotazione.eliminaPrenotazioniScadute();

                if (eliminate > 0) {
                    context.log("Prenotazioni scadute eliminate: " + eliminate);
                }

            } catch (Exception ex) {
                context.log("Errore durante l'eliminazione delle prenotazioni.", ex);
            }
        }, 0, intervalloPrenotazioniOre, TimeUnit.HOURS);


        // Controllo sospensioni.
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                int terminate =
                        gestoreSospensione.terminaSospensioniScadute();

                if (terminate > 0) {
                    context.log("Sospensioni terminate: " + terminate);
                }

            } catch (Exception ex) {
                context.log("Errore durante la terminazione delle sospensioni.", ex);
            }
        }, 0, intervalloSospensioniMinuti, TimeUnit.MINUTES);


        context.log(
                "Controllo prenotazioni ogni "
                + intervalloPrenotazioniOre + " ore."
        );

        context.log(
                "Controllo sospensioni ogni "
                + intervalloSospensioniMinuti + " minuti."
        );
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdown();
        }
    }
}
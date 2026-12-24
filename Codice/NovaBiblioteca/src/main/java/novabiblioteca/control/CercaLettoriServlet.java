package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.service.GestoreAccount;
import novabiblioteca.service.GestorePrenotazione;
import novabiblioteca.service.GestorePrestito;
import novabiblioteca.service.GestoreRestituzione;
import novabiblioteca.service.GestoreSospensione;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Set;

import javax.sql.DataSource;

@WebServlet("/admin/CercaLettori")
public class CercaLettoriServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	private static final int GIORNI_VALIDITA_PRENOTAZIONE = 3;
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String codiceFiscale = request.getParameter("CFLettore");
		
		
        // 1) controllo solo sulla lunghezza, maiuscole/minuscole non contano
        if (codiceFiscale == null || codiceFiscale.trim().length() != 16) {
            request.setAttribute("errore", "Il codice fiscale deve avere 16 caratteri.");
            mostraPaginaLettore(request, response);
            return;
        }
        codiceFiscale = codiceFiscale.trim();
        
        DataSource ds = (DataSource) getServletContext().getAttribute("ds");
        GestoreAccount gestore = new GestoreAccount(ds);
        GestorePrenotazione prenotazione = new GestorePrenotazione(ds, GIORNI_VALIDITA_PRENOTAZIONE);
        GestorePrestito prestito = new GestorePrestito(ds);
        GestoreRestituzione restituzione = new GestoreRestituzione(ds);
        GestoreSospensione sospensione = new GestoreSospensione(ds);

        try {
            boolean registrato = gestore.verificaAccount(codiceFiscale);
            request.setAttribute("registrato", registrato);
            request.setAttribute("codiceFiscale", codiceFiscale);
            
            if(registrato) {
            	LettoreRegistrato lettoreReg = gestore.ricercaLettore(codiceFiscale);
            	request.setAttribute("lettore", lettoreReg);
                Set<Prenotazione> prenotazioni = prenotazione.ricercaPrenotazioni(lettoreReg);
                request.setAttribute("prenotazioni", prenotazioni);
            }
            
            request.setAttribute("prestiti", prestito.ricercaPrestiti(codiceFiscale));
            request.setAttribute("restituzioni", restituzione.ricercaRestituzione(codiceFiscale));
            request.setAttribute("sospensioni", sospensione.ricercaSospensione(codiceFiscale));
            request.setAttribute("statoSospensione", sospensione.verificaSospensione(codiceFiscale));

        } catch (SQLException e) {
            request.setAttribute("errore", "Errore durante la ricerca del lettore.");
            getServletContext().log("Errore nella ricerca del lettore", e);
        }
        mostraPaginaLettore(request, response);
    }

    private void mostraPaginaLettore(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/infoLettore.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
    
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}
}

package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.service.GestoreAccount;
import novabiblioteca.service.GestorePrenotazione;
import novabiblioteca.service.GestorePrestito;
import novabiblioteca.service.GestoreRestituzione;
import novabiblioteca.service.GestoreSospensione;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;



@WebServlet("/admin/cercaLettori")
public class CercaLettoriServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String codiceFiscale = request.getParameter("codiceFiscale");
		
        if (codiceFiscale == null || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
        	request.setAttribute("errore", "Codice fiscale non valido: deve essere tutto maiuscolo e nel formato del tipo: ABCDEF12A12A123A." );
		    mostraPaginaLettore(request, response);
		    return;
        }
        codiceFiscale = codiceFiscale.trim();
        
        GestoreAccount gestore = new GestoreAccount();
        GestorePrenotazione prenotazione = new GestorePrenotazione();
        GestorePrestito prestito = new GestorePrestito();
        GestoreRestituzione restituzione = new GestoreRestituzione();
        GestoreSospensione sospensione = new GestoreSospensione();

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
        	request.setAttribute("errorMessage", "Errore del database.");
            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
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

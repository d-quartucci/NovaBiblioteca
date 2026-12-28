package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.service.GestorePrenotazione;
import novabiblioteca.service.GestoreSospensione;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

@WebServlet("/user/listaPrenotazioni")
public class GestionePrenotazioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public GestionePrenotazioneServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String ruolo = request.getSession().getAttribute("ruolo").toString();
		if("lettore".equals(ruolo)) {
			AccountLettore utente = (AccountLettore) request.getSession().getAttribute("utente");
			GestoreSospensione gestoreSospensione = new GestoreSospensione();
			GestorePrenotazione gestorePrenotazione = new GestorePrenotazione();
			Set<Prenotazione> listaPrenotazioni;
			try {
				request.setAttribute("sospeso", gestoreSospensione.verificaSospensione(utente.getLettoreRegistrato().getCodiceFiscale()));
				listaPrenotazioni = gestorePrenotazione.ricercaPrenotazioni(utente.getLettoreRegistrato());
				request.setAttribute("listaPrenotazioni", listaPrenotazioni);
				request.getRequestDispatcher("/user/listaPrenotazioni.jsp").forward(request, response);
			} catch (IllegalArgumentException ex) {
				request.setAttribute("errorMessage", "Errore durante il caricamento della pagina della gestione prenotazioni: " + ex);
				request.getRequestDispatcher("/common/error.jsp").forward(request, response);
			} catch (SQLException ex) {
				ex.printStackTrace();
				request.setAttribute("errorMessage", "Errore durante il caricamento della pagina della gestione prenotazioni.");
				request.getRequestDispatcher("/common/error.jsp").forward(request, response);
			}	
		}
		else {
			response.sendRedirect(request.getContextPath() + "/home");
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

}

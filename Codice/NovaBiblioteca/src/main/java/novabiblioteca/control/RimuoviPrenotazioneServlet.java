package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.Prenotazione;
import novabiblioteca.service.GestorePrenotazione;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

@WebServlet("/user/rimuoviPrenotazione")
public class RimuoviPrenotazioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public RimuoviPrenotazioneServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		Object utente = (Object) request.getSession().getAttribute("utente");
		if (!(utente instanceof AccountLettore)) {
			response.sendRedirect(request.getContextPath() + "/home");
			return;
		}
		AccountLettore account = (AccountLettore) utente;
		try {
			int idPrenotazione = Integer.parseInt(request.getParameter("prenotazione"));
			GestorePrenotazione gestorePrenotazione = new GestorePrenotazione();
			Set<Prenotazione> prenotazioni = gestorePrenotazione.ricercaPrenotazioni(account.getLettoreRegistrato());
			Prenotazione trovato = null;
			for(Prenotazione p : prenotazioni) {
				if (p.getIdPrenotazione() == idPrenotazione) {
					trovato = p;
					break;
				}
			}
			if(trovato == null) {
				request.setAttribute("errorMessage", "Errore durante la rimozione della prenotazione: non hai il permesso.");
				request.getRequestDispatcher("/common/error.jsp").forward(request, response);
				return;
			}
			gestorePrenotazione.rimuoviPrenotazione(trovato);
			response.sendRedirect(request.getContextPath() + "/user/listaPrenotazioni");
		} catch (IllegalArgumentException | IllegalStateException ex) {
			request.setAttribute("errorMessage", "Errore durante la rimozione della prenotazione: " + ex);
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		} catch (SQLException ex) {
			log("Errore SQL durante la prenotazione", ex);
			request.setAttribute("errorMessage", "Errore durante la rimozione della prenotazione.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		}
	}

}

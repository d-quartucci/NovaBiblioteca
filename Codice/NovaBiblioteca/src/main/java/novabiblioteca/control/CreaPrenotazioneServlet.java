package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.Account;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.service.GestoreEdizione;
import novabiblioteca.service.GestorePrenotazione;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/user/prenota")
public class CreaPrenotazioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public CreaPrenotazioneServlet() {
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
		String isbn = request.getParameter("isbn");
		try {
			Edizione edizione = new GestoreEdizione().getEdizioneById(isbn);
			GestorePrenotazione gestorePrenotazione = new GestorePrenotazione();
			gestorePrenotazione.aggiungiPrenotazione(edizione, account.getLettoreRegistrato());
			response.sendRedirect(request.getContextPath() + "/user/listaPrenotazioni");
		} catch (IllegalArgumentException | IllegalStateException ex) {
			request.setAttribute("errorMessage", "Errore durante la creazione della prenotazione: " + ex);
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		} catch (SQLException ex) {
			log("Errore SQL durante la prenotazione", ex);
			request.setAttribute("errorMessage", "Errore durante la creazione della prenotazione.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		}
	}
}

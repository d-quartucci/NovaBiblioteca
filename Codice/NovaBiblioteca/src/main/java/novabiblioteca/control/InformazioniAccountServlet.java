package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.Sospensione;
import novabiblioteca.service.GestoreSospensione;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/user/infoAccount")
public class InformazioniAccountServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public InformazioniAccountServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession sessione = request.getSession();
		
		String ruolo = (String) sessione.getAttribute("ruolo");
		//Se non è un lettore, non mostro la pagina
		if(!"lettore".equals(ruolo)) {
			response.sendRedirect(request.getContextPath() + "/home");
			return;
		}
		
		//Verifico che la richiesta è fatta dall'utente per la propria pagina e non per quella di un altro utente
		try{
			int idRichiesto = Integer.parseInt(request.getParameter("id"));
			AccountLettore account = (AccountLettore) sessione.getAttribute("utente");
			String codiceFiscale = account.getLettoreRegistrato().getCodiceFiscale();
			int idAccount = account.getIdAccount();
			if(idRichiesto == idAccount) {
				request.setAttribute("account", account);
				//Ricerco un'eventuale sospensione
				GestoreSospensione gestoreSospensione = new GestoreSospensione();
				Sospensione sospensione = gestoreSospensione.ricercaSospensioneAttiva(codiceFiscale);
				request.setAttribute("sospensione", sospensione);
				request.getRequestDispatcher("/user/infoAccount.jsp").forward(request, response);
			}	else {
				request.getSession().setAttribute("errorMessage", "Errore durante il caricamento della pagina delle informazioni del lettore: l'ID non è quello associato al lettore.");
				request.getRequestDispatcher("/common/error.jsp").forward(request, response);
			}
		} catch(NumberFormatException ex) {
			request.getSession().setAttribute("errorMessage", "Errore durante il caricamento della pagina delle informazioni del lettore: l'ID non è valido.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		} catch (SQLException ex) {
			ex.printStackTrace();
			request.getSession().setAttribute("errorMessage", "Errore durante il caricamento della pagina delle informazioni del lettore.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		}
		
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

}

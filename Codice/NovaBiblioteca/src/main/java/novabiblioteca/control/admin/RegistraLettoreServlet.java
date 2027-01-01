package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.service.GestoreAccount;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/registraLettore")
public class RegistraLettoreServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    //Prepara la pagina di registrazione  o mostra la pagina con la password temporanea
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession sessione = request.getSession();
		String passwordTemporanea = (String) sessione.getAttribute("passwordTemporanea");
		if(passwordTemporanea != null) {
			request.setAttribute("passwordTemporanea", passwordTemporanea);
			sessione.removeAttribute("passwordTemporanea");
		} else {
			request.setAttribute("codiceFiscale", request.getParameter("codiceFiscale"));
		}
		mostraPagina(request, response);
		return;
	}

	//Viene chiamata quando premo sul tasto per registrare e passa la password temporanea o ricorda il codice fiscale in caso di errore
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//Per le lettere accentate
		request.setCharacterEncoding("UTF-8");
		String codiceFiscale = request.getParameter("codiceFiscale");
		String email = request.getParameter("email");
		String nome = request.getParameter("nome");
		String cognome = request.getParameter("cognome");
		boolean consenso = request.getParameter("consenso") != null;

		request.setAttribute("codiceFiscale", codiceFiscale);
		request.setAttribute("email", email);
		request.setAttribute("nome", nome);
		request.setAttribute("cognome", cognome);
		request.setAttribute("consenso", consenso);
		
		request.setAttribute("codiceFiscale", codiceFiscale);
		GestoreAccount gestoreAccount = new GestoreAccount();
		if(consenso) {
			try {
				String passwordTemporanea = gestoreAccount.registraLettore(codiceFiscale, email, nome, cognome);
				HttpSession sessione = request.getSession();
				sessione.setAttribute("passwordTemporanea", passwordTemporanea);
				response.sendRedirect(request.getContextPath() + "/admin/registraLettore");
				return;	
			} catch (IllegalArgumentException | IllegalStateException ex) {
				request.setAttribute("log", ex.getMessage());
			} catch (SQLException ex) {
				request.setAttribute("log", "Errore di creazione dell'account:" + ex);
			}
		} else {
			request.setAttribute("log", "È necessario il consenso al trattamento dei dati.");
		}
		//In caso di errore, viene mostrato di nuovo il form
		request.setAttribute("codiceFiscale", codiceFiscale);
		mostraPagina(request, response);
	}
	
	private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/registraLettore.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }

}

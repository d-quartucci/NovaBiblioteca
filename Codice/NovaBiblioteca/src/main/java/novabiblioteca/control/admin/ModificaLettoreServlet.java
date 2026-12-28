package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.service.GestoreAccount;
import novabiblioteca.model.AccountLettore;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/modificaLettore")
public class ModificaLettoreServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public ModificaLettoreServlet() {
        super();
    }

    //Prepara la pagina di modifica o mostra la pagina con la password temporanea
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String codiceFiscale = request.getParameter("codiceFiscale");
		request.setAttribute("codiceFiscale", codiceFiscale);
		HttpSession sessione = request.getSession();
		String passwordTemporanea = (String) sessione.getAttribute("passwordTemporanea");
		if(passwordTemporanea != null) {
			request.setAttribute("passwordTemporanea", passwordTemporanea);
			sessione.removeAttribute("passwordTemporanea");
		}
		
		//Serve a rimuovere il log dalla sessione per evitare che resti anche dopo che riapro la pagina in un altro momento
		String log = (String) sessione.getAttribute("log");
		if(log != null) {
		    request.setAttribute("log", log);
		    sessione.removeAttribute("log");
		}
		
		//Recupera l'account da modificare
		try {
			AccountLettore account =  new GestoreAccount().ricercaAccountLettore(codiceFiscale);
			if(account == null) {
				response.sendRedirect(request.getContextPath() + "/admin/GestioneAccount");
				return;
			}
			request.setAttribute("account", account);
		} catch(SQLException ex) {
			request.setAttribute("log", "Errore di lettura dell'account: " + ex);
		}
		mostraPagina(request, response);
	}

	//Viene chiamata quando premo sul tasto per modificare e passa la password temporanea o ricorda il codice fiscale in caso di errore
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String codiceFiscale = request.getParameter("codiceFiscale");
		String email = request.getParameter("email");
		String nome = request.getParameter("nome");
		String cognome = request.getParameter("cognome");
		String tipoModifica = request.getParameter("tipo");
		
		request.setAttribute("codiceFiscale", codiceFiscale);
		
		GestoreAccount gestoreAccount = new GestoreAccount();
		
		try {
			//Recupera l'account da modificare
			AccountLettore account = gestoreAccount.ricercaAccountLettore(codiceFiscale);
			
			if(account == null) {
				response.sendRedirect(request.getContextPath() + "/admin/GestioneAccount");
				return;
			}
			
			request.setAttribute("account", account);
			if("resetPassword".equals(tipoModifica)) {
				String passwordTemporanea = gestoreAccount.impostaPasswordTemp(account);
				HttpSession sessione = request.getSession();
				sessione.setAttribute("passwordTemporanea", passwordTemporanea);
				response.sendRedirect(request.getContextPath() + "/admin/modificaLettore?codiceFiscale=" + codiceFiscale);
				return;	
			}
			
			if("modifica".equals(tipoModifica)) {
				account.setEmail(email);
				account.getLettoreRegistrato().setNome(nome);
				account.getLettoreRegistrato().setCognome(cognome);	
				gestoreAccount.modificaAccount(account);
				//Lo setto in sessione perché faccio redirect
				request.getSession().setAttribute("log", "Account modificato con successo!");
				//Non lo salvo in sessione per evitare problemi con altre possibili operazioni con altri account
				response.sendRedirect(request.getContextPath() + "/admin/modificaLettore?codiceFiscale=" + codiceFiscale);
				return;	
			}
			
			} catch (IllegalArgumentException | IllegalStateException ex) {
				request.setAttribute("log", ex.getMessage());
			} catch (SQLException ex) {
				request.setAttribute("log", "Errore di modifica dell'account:" + ex);
			}
		mostraPagina(request, response);
	}
	
	private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/modificaLettore.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }

}

package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.Account;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.AccountOperatore;
import novabiblioteca.service.GestoreAccount;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public LoginServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		
		//Non manteniamo il messaggio di errore ogni volta che accedo alla pagina di login (per essere scrupolosi)
		if(session != null && session.getAttribute("errorLogin") != null) {
			request.setAttribute("errorLogin", session.getAttribute("errorLogin"));
			session.removeAttribute("errorLogin");
		}
		
		//Controllo se l'utente ha già fatto login
		if(session != null && session.getAttribute("utente") != null) {
			response.sendRedirect(request.getContextPath() + "/home");
			return;
		}
		request.getRequestDispatcher("/common/login.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String email = request.getParameter("email");
		String password = request.getParameter("password");
		GestoreAccount gestoreAccount = new GestoreAccount();
		
		try {
			Account u = gestoreAccount.verificaCredenziali(email, password);	
			if(u == null) {
				request.getSession().setAttribute("errorLogin", "Email o password non validi!");
				response.sendRedirect(request.getContextPath() + "/login");
			}
			else {
				HttpSession sessione = request.getSession(); //Prendiamo la sessione per salvare le informazioni dell'utente
				sessione.setAttribute("utente", u);
				if(u instanceof AccountOperatore) {
					sessione.setAttribute("ruolo", "operatore");
					response.sendRedirect(request.getContextPath() + "/admin/dashboard");
				} else if (u instanceof AccountLettore && ((AccountLettore) u).getIsPasswordTemp()) {
					sessione.setAttribute("ruolo", "lettore");
					response.sendRedirect(request.getContextPath() + "/user/changePassword");
				} else {
					sessione.setAttribute("ruolo", "lettore");
					response.sendRedirect(request.getContextPath() + "/home");
				}
			}
		} catch(SQLException ex) {
			ex.printStackTrace();
			request.getSession().setAttribute("errorMessage", "Errore durante il login.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		}
	}

}

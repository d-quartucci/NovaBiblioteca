package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

import novabiblioteca.model.Account;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.model.AccountOperatore;
import novabiblioteca.service.GestoreAccount;

@WebServlet("/DoLoginServlet")
public class DoLoginServlet extends HttpServlet {

	private static final long serialVersionUID = 1L;

	public DoLoginServlet() {
        super();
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
					response.sendRedirect(request.getContextPath() + "/changePassword");
				} else {
					sessione.setAttribute("ruolo", "lettore");
					response.sendRedirect(request.getContextPath() + "/home");
				}
			}
		} catch(SQLException ex) {
			ex.printStackTrace();
			request.getSession().setAttribute("errorMessage", "Errore durante il login: " + ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/common/error.jsp");
		}
	}
	
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException{
		doPost(request, response);
	}
}
package novabiblioteca.control;

import javax.sql.DataSource;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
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
		String password = toHash(request.getParameter("password"));
		
		DataSource ds = (DataSource) request.getServletContext().getAttribute("ds");
		GestoreAccount gestoreAccount = new GestoreAccount(ds);
		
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
					response.sendRedirect(request.getContextPath() + "/cambiaPassword");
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
	
	private String toHash(String password) {
		String hashString = null;
		try {
			java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-512");
			byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
			hashString = "";
			for (int i = 0; i < hash.length; i++) {
				hashString += Integer.toHexString((hash[i] & 0xFF) | 0x100).substring(1, 3);
			}
		} catch (java.security.NoSuchAlgorithmException e) {
			System.out.println(e);
		}
		return hashString;
	}
}
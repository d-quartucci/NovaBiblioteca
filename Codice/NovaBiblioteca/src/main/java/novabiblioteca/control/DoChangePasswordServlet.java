package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.AccountLettore;
import novabiblioteca.service.GestoreAccount;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

@WebServlet("/doChangePassword")
public class DoChangePasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public DoChangePasswordServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);	
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		GestoreAccount gestoreAccount = new GestoreAccount();
		String nuovaPassword = request.getParameter("password");
		HttpSession session = request.getSession(false);
		AccountLettore accountLettore = (AccountLettore) session.getAttribute("utente");
		try{
			gestoreAccount.impostaPassword(accountLettore, nuovaPassword);
		} catch(SQLException ex) {
			ex.printStackTrace();
			request.getSession().setAttribute("errorMessage", "Errore durante il cambiamento della password: " + ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/common/error.jsp");
		}
		session.invalidate();
		request.getSession().setAttribute("errorLogin", "Effettua l'accesso con la nuova password.");
		response.sendRedirect(request.getContextPath() + "/login");
	}

}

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
import java.sql.SQLException;

@WebServlet("/user/doChangePassword")
public class DoChangePasswordServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public DoChangePasswordServlet() {
        super();
    }
    
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String nuovaPassword = request.getParameter("password");
		HttpSession session = request.getSession(false);
		AccountLettore accountLettore = (AccountLettore) session.getAttribute("utente");
		try{
			GestoreAccount gestoreAccount = new GestoreAccount();
			gestoreAccount.impostaPassword(accountLettore, nuovaPassword);
		} catch(IllegalArgumentException ex) {
			session.setAttribute("errorPassword", ex.getMessage());
	        response.sendRedirect(request.getContextPath() + "/changePassword");
	        return;
		} catch(IllegalStateException ex) {
			session.invalidate();
	        request.getSession().setAttribute("errorLogin", ex.getMessage());
	        response.sendRedirect(request.getContextPath() + "/login");
	        return;
		} catch(SQLException ex) {
			ex.printStackTrace();
			request.setAttribute("errorMessage", "Errore durante il cambiamento della password.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
		}
		session.invalidate();
		request.getSession().setAttribute("errorLogin", "Effettua l'accesso con la nuova password.");
		response.sendRedirect(request.getContextPath() + "/login");
	}
}

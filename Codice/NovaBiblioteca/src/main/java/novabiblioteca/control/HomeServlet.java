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
import java.io.IOException;

@WebServlet("/home")
public class HomeServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public HomeServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		//Controllo se l'utente è loggato, in tal caso passo alla servlet le informazioni sull'utente
		if(session != null && session.getAttribute("utente") != null) {
			Account user = (Account) session.getAttribute("utente");
			request.setAttribute("utente", user);
			if(user instanceof AccountLettore) {
				request.setAttribute("ruolo", "lettore");
			} else if (user instanceof AccountOperatore) {
				request.setAttribute("ruolo", "operatore");
			}
		}

		request.getRequestDispatcher("/common/home.jsp").forward(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

}
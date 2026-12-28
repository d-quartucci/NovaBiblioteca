package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;


@WebServlet("/admin/SospendiLettoreServlet")
public class SospendiLettoreServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public SospendiLettoreServlet() {
        super();
    }
    
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String codiceFiscale = request.getParameter("codiceFiscale");
        request.setAttribute("codiceFiscale", codiceFiscale);
		
        request.setAttribute("contenuto", "/admin/creaSospensione.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
	}


	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}


}

package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;


@WebServlet("/admin/registraPrestito")
public class RegistraPrestitoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String codiceFiscale = request.getParameter("codiceFiscale");
        request.setAttribute("codiceFiscale", codiceFiscale);
        
        String copia = request.getParameter("idCopia");
        request.setAttribute("idCopia", copia);
		
        request.setAttribute("contenuto", "/admin/registraPrestito.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
	}


	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}

}

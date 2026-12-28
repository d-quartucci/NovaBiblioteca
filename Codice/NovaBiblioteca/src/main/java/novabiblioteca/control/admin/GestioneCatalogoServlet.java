package novabiblioteca.control.admin;
 
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.CategoriaEdizione;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LinguaEdizione;
import novabiblioteca.service.GestoreEdizione;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

 
@WebServlet("/admin/gestioneCatalogo")
public class GestioneCatalogoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
 
    protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
    	GestoreEdizione gestoreEdizione = new GestoreEdizione();
		try{
			Set<Edizione> listaEdizioni = null;
			
			//Leggo i filtri nel caso in cui ci siano, altrimenti sono inseriti valori di default
			String ISBN = request.getParameter("barraISBN"); 
			String titolo = request.getParameter("barraTitolo"); 
			String autore = request.getParameter("barraAutore"); 
			String editore = request.getParameter("barraEditore"); 
			String categoria = request.getParameter("categoria");
			String lingua = request.getParameter("lingua"); 
			String soloDisponibili = request.getParameter("soloDisponibili");

			//Applico i filtri
			listaEdizioni = gestoreEdizione.getEdizioniByFilters(titolo, ISBN, editore, autore, categoria, lingua, soloDisponibili);
			request.setAttribute("listaEdizioni", listaEdizioni);
			request.setAttribute("listaCategorie", CategoriaEdizione.values());
			request.setAttribute("listaLingue", LinguaEdizione.values());
			
			request.setAttribute("contenuto", "/admin/gestioneCatalogo.jsp");
	        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
		} catch(SQLException ex) {
			ex.printStackTrace();
			request.getSession().setAttribute("errorMessage", "Errore di accesso al catalogo: " + ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/common/error.jsp");
		}
        
    }
 
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
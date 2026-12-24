package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Set;
import javax.sql.DataSource;

import novabiblioteca.model.CategoriaEdizione;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LinguaEdizione;
import novabiblioteca.service.GestoreEdizione;

@WebServlet("/catalog")
public class CatalogServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public CatalogServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		DataSource ds = (DataSource) request.getServletContext().getAttribute("ds");
		GestoreEdizione gestoreEdizione = new GestoreEdizione(ds);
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
			
			request.getRequestDispatcher("/common/catalog.jsp").forward(request, response);
		} catch(SQLException ex) {
			ex.printStackTrace();
			request.getSession().setAttribute("errorMessage", "Errore di accesso al catalogo: " + ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/common/error.jsp");
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

}

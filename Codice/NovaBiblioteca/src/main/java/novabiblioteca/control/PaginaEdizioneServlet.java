package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.Edizione;
import novabiblioteca.service.GestoreEdizione;

import java.io.IOException;
import java.sql.SQLException;

import javax.sql.DataSource;

@WebServlet("/edizione")
public class PaginaEdizioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public PaginaEdizioneServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String isbn = request.getParameter("isbn").toString();
		if(isbn == null || isbn.isBlank()) {
			request.getSession().setAttribute("errorMessage", "Errore durante il caricamento della pagina dell'edizione: ISBN non valido.");
            response.sendRedirect(request.getContextPath() + "/common/error.jsp");
		}
		DataSource ds = (DataSource) request.getServletContext().getAttribute("ds");
		GestoreEdizione gestoreEdizione = new GestoreEdizione(ds);
		try {
			Edizione edizione = gestoreEdizione.getEdizioneById(isbn);
			if(edizione == null) {
				request.getSession().setAttribute("errorMessage", "Errore durante il caricamento della pagina dell'edizione: Edizione non trovata.");
		        response.sendRedirect(request.getContextPath() + "/common/error.jsp");
			}
			request.setAttribute("edizione", edizione);
			request.getRequestDispatcher("/common/edizione.jsp").forward(request, response);
		} catch (SQLException ex) {
			ex.printStackTrace();
			request.getSession().setAttribute("errorMessage", "Errore durante il caricamento della pagina dell'edizione.");
	           response.sendRedirect(request.getContextPath() + "/common/error.jsp");
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

}

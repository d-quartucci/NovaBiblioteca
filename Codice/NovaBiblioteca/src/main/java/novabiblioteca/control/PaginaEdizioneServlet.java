package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.Edizione;
import novabiblioteca.service.GestoreEdizione;

import java.io.IOException;
import java.sql.SQLException;


@WebServlet("/edizione")
public class PaginaEdizioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    public PaginaEdizioneServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession sessione = request.getSession();
		String log = (String) sessione.getAttribute("log");
		if (log != null) {
	        request.setAttribute("log", log);
	        sessione.removeAttribute("log");
	    }
		
		String isbn = request.getParameter("isbn");
		if(isbn == null || isbn.isBlank()) {
			request.setAttribute("errorMessage", "Errore durante il caricamento della pagina dell'edizione: ISBN non valido.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
			return;
		}
		GestoreEdizione gestoreEdizione = new GestoreEdizione();
		try {
			Edizione edizione = gestoreEdizione.getEdizioneById(isbn);
			if(edizione == null) {
				request.setAttribute("errorMessage", "Errore durante il caricamento della pagina dell'edizione: Edizione non trovata.");
				request.getRequestDispatcher("/common/error.jsp").forward(request, response);
				return;
			}
			request.setAttribute("edizione", edizione);
			request.getRequestDispatcher("/common/edizione.jsp").forward(request, response);
		} catch (SQLException ex) {
			ex.printStackTrace();
			request.setAttribute("errorMessage", "Errore durante il caricamento della pagina dell'edizione.");
			request.getRequestDispatcher("/common/error.jsp").forward(request, response);
		}
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doGet(request, response);
	}

}

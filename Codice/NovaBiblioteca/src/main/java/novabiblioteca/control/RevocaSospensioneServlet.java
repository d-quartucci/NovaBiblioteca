package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.Lettore;
import novabiblioteca.service.GestoreSospensione;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet implementation class RevocaSospensioneServlet
 */
@WebServlet("/admin/RevocaSospensione")
public class RevocaSospensioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
       
    public RevocaSospensioneServlet() {
        super();
    }

    private static final String PAGINA_INFO_LETTORE = "/admin/cercaLettori";
    
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String codiceFiscale = request.getParameter("codiceFiscale");
		
		GestoreSospensione sospensione = new GestoreSospensione();
		
	      if (codiceFiscale == null || codiceFiscale.isBlank()) {
	            request.setAttribute("errore", "Codice fiscale mancante.");
	            request.getRequestDispatcher("/admin/infoLettore.jsp").forward(request, response);
	            return;
	        }
	      
	      try {

	            Lettore lettore = new Lettore();
	            lettore.setCodiceFiscale(codiceFiscale);

	            sospensione.revocaSospensione(lettore);

	            // Successo: ricarico le informazioni del lettore, ora con stato "Attivo"
	            response.sendRedirect(request.getContextPath() + PAGINA_INFO_LETTORE
	                    + "?codiceFiscale=" + codiceFiscale);

	        } catch (IllegalArgumentException | IllegalStateException e) {
	            // Errori "attesi": lettore nullo o nessuna sospensione attiva
	            request.setAttribute("errore", e.getMessage());
	            request.getRequestDispatcher(PAGINA_INFO_LETTORE).forward(request, response);

	        } catch (SQLException e) {
	            // Errore del database
	            request.setAttribute("errore", "Errore durante l'aggiornamento del database.");
	            request.getRequestDispatcher(PAGINA_INFO_LETTORE).forward(request, response);
	        }
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}

}

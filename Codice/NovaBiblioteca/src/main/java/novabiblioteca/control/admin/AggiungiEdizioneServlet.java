package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.CategoriaEdizione;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LinguaEdizione;
import novabiblioteca.service.GestoreCopia;
import novabiblioteca.service.GestoreEdizione;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

@WebServlet("/admin/aggiungiEdizione")
public class AggiungiEdizioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
 
    public AggiungiEdizioneServlet() {
        super();
    }

    //Mostra la pagina di aggiunta dell'edizione
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession sessione = request.getSession();
        request.setAttribute("autori", List.of(""));
        request.setAttribute("categorie", List.of(""));
        // Recupera il messaggio dalla sessione
        String log = (String) sessione.getAttribute("log");
        if (log != null) {
            request.setAttribute("log", log);
            sessione.removeAttribute("log");
        }
        mostraPagina(request, response);
	}
	
	//Effettua l'aggiunta dell'edizione
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//Per le lettere accentate
		request.setCharacterEncoding("UTF-8");
		String[] autori = request.getParameterValues("autore");
	    String[] categorie = request.getParameterValues("categoria");
	    List<CategoriaEdizione> categorieScelte = new ArrayList<>();
	    for (String c : categorie) {
	        if (!c.isEmpty()) {
	            categorieScelte.add(CategoriaEdizione.valueOf(c));
	        }
	    }
	    try {
	    	//Creo l'edizione prendendo tutto quello che è stato passato
			//Arrays.asList trasforma l'array di stringhe in una lista
			Edizione edizione = new Edizione(request.getParameter("isbn"), request.getParameter("titolo"), 
					Arrays.asList(autori), LinguaEdizione.valueOf(request.getParameter("lingua")), categorieScelte, 
					Date.valueOf(request.getParameter("dataPubblicazione")), request.getParameter("editore"));
			GestoreEdizione gestoreEdizione = new GestoreEdizione();
			gestoreEdizione.aggiungiEdizione(edizione);
			request.getSession().setAttribute("log", "Edizione aggiunta con successo");
			response.sendRedirect(request.getContextPath() + "/admin/aggiungiEdizione");
			return;
	    } catch (IllegalStateException ex) {        // ISBN già presente
	        request.setAttribute("log", ex.getMessage());
	    } catch (IllegalArgumentException ex) {     // valori non validi
	        request.setAttribute("log", "Dati non validi");
	    } catch (SQLException ex) {
	        ex.printStackTrace();
	        request.setAttribute("log", "Errore di accesso al database");
	    }

	    request.setAttribute("autori", autori);
	    request.setAttribute("categorie", categorie);
		mostraPagina(request, response);
	}
	
	private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setAttribute("listaLingue", LinguaEdizione.values());
		request.setAttribute("listaCategorie", CategoriaEdizione.values());
		request.setAttribute("contenuto", "/admin/aggiungiEdizione.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}

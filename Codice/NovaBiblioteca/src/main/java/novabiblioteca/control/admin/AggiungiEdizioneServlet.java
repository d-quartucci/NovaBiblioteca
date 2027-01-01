package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.CategoriaEdizione;
import novabiblioteca.model.Edizione;
import novabiblioteca.model.LinguaEdizione;
import novabiblioteca.service.GestoreEdizione;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/admin/aggiungiEdizione")
public class AggiungiEdizioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
 
    public AggiungiEdizioneServlet() {
        super();
    }

    //Mostra la pagina di aggiunta dell'edizione
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession sessione = request.getSession();
		String log = (String) sessione.getAttribute("log");
	    if (log != null) {
	        request.setAttribute("log", log);
	        sessione.removeAttribute("log");
	    }
        request.setAttribute("autori", List.of(""));
        request.setAttribute("categorie", List.of(""));
        mostraPagina(request, response);
	}
	
	//Effettua l'aggiunta dell'edizione
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		//Per le lettere accentate
		request.setCharacterEncoding("UTF-8");
		String isbn = request.getParameter("isbn");
		String titolo = request.getParameter("titolo");
		String lingua = request.getParameter("lingua");
		String dataPubblicazione = request.getParameter("dataPubblicazione");
		String editore = request.getParameter("editore");
		String[] autori = request.getParameterValues("autore");
	    String[] categorie = request.getParameterValues("categoria");
	    List<CategoriaEdizione> categorieScelte = new ArrayList<>();
	    for (String c : categorie) {
	        if (!c.isEmpty()) {
	            categorieScelte.add(CategoriaEdizione.valueOf(c));
	        }
	    }
	    
	    request.setAttribute("isbn", isbn);
	    request.setAttribute("titolo", titolo);
	    request.setAttribute("lingua", lingua);
	    request.setAttribute("dataPubblicazione", dataPubblicazione);
	    request.setAttribute("editore", editore);
	    request.setAttribute("autori", autori != null ? Arrays.asList(autori) : List.of(""));
	    request.setAttribute("categorie", categorie != null ? Arrays.asList(categorie) : List.of(""));
	    
	    if(!Edizione.isIsbnValido(isbn)) {
	    	request.setAttribute("log", "L'ISBN non è valido.");
	    	mostraPagina(request, response);
	    	return;
	    }

	    try {
	    	//Creo l'edizione prendendo tutto quello che è stato passato
			//Arrays.asList trasforma l'array di stringhe in una lista
			Edizione edizione = new Edizione(isbn, titolo, Arrays.asList(autori), LinguaEdizione.valueOf(lingua), 
					categorieScelte, Date.valueOf(dataPubblicazione), editore);
			GestoreEdizione gestoreEdizione = new GestoreEdizione();
			gestoreEdizione.aggiungiEdizione(edizione);
			request.getSession().setAttribute("log", "Edizione aggiunta con successo");
			response.sendRedirect(request.getContextPath() + "/admin/aggiungiEdizione");
			return;
	    } catch (IllegalArgumentException | IllegalStateException ex) {
	        request.setAttribute("log", "Dati non validi: " + ex.getMessage());
	    } catch (SQLException ex) {
	        ex.printStackTrace();
	        request.setAttribute("errorMessage", "Errore durante la creazione dell'edizione: " + ex.getMessage());
	        request.getRequestDispatcher("/common/error.jsp").forward(request, response);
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

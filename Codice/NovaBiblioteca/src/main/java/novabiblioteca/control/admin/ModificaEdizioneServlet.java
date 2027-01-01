package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.service.GestoreEdizione;
import novabiblioteca.model.LinguaEdizione;
import novabiblioteca.model.CategoriaEdizione;
import novabiblioteca.model.Edizione;

import java.io.IOException;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@WebServlet("/admin/modificaEdizione")
public class ModificaEdizioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    //Prepara la pagina di modifica
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		HttpSession sessione = request.getSession();
		
		//Serve a rimuovere il log dalla sessione per evitare che resti anche dopo che riapro la pagina in un altro momento
		String log = (String) sessione.getAttribute("log");
		if(log != null) {
		    request.setAttribute("log", log);
		    sessione.removeAttribute("log");
		}
		
		String isbn = request.getParameter("isbn");
		request.setAttribute("isbn", isbn);
		request.setAttribute("autori", List.of(""));
        request.setAttribute("categorie", List.of(""));
		//Recupera l'edizione da modificare
		try {
			Edizione edizione =  new GestoreEdizione().getEdizioneById(isbn);
			if(edizione == null) {
				response.sendRedirect(request.getContextPath() + "/admin/gestioneCatalogo");
				return;
			}
			request.setAttribute("edizione", edizione);
			//Edizione ha data util.Date, quindi per mostrarla nel form utilizzo SimpleDataFormat
			request.setAttribute("dataPubblicazione", new SimpleDateFormat("yyyy-MM-dd").format(edizione.getDataPubblicazione()));
			if (!edizione.getAutore().isEmpty()) request.setAttribute("autori", edizione.getAutore());
			if (!edizione.getCategoria().isEmpty()) request.setAttribute("categorie", edizione.getCategoria());
		} catch(SQLException ex) {
			request.setAttribute("log", "Errore di lettura dell'edizione: " + ex);
		}
		mostraPagina(request, response);
	}

	//Viene chiamata quando premo sul tasto per modificare e ricorda l'isbn in caso di errore
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");
		String isbn = request.getParameter("isbn");
		String titolo = request.getParameter("titolo");
		String lingua = request.getParameter("lingua");
		String editore = request.getParameter("editore");
		String dataPubblicazione = request.getParameter("dataPubblicazione");
		String[] autori = request.getParameterValues("autore");
		String[] categorie = request.getParameterValues("categoria");
		request.setAttribute("isbn", isbn);
		request.setAttribute("titolo", titolo);
		request.setAttribute("lingua", lingua);
		request.setAttribute("editore", editore);
		request.setAttribute("dataPubblicazione", dataPubblicazione);
		request.setAttribute("autori", autori);
		request.setAttribute("categorie", categorie);
		
		GestoreEdizione gestoreEdizione = new GestoreEdizione();
		
		try {
			//Recupera l'edizione da modificare
			Edizione edizione =  gestoreEdizione.getEdizioneById(isbn);
			if(edizione == null) {
				response.sendRedirect(request.getContextPath() + "/admin/gestioneCatalogo");
				return;
			}
			request.setAttribute("edizione", edizione);
			List<CategoriaEdizione> categorieScelte = new ArrayList<>();
			for (String c : categorie) {
			    categorieScelte.add(CategoriaEdizione.valueOf(c));
			}
			edizione.setTitolo(titolo);
			edizione.setLingua(LinguaEdizione.valueOf(lingua));
			edizione.setDataPubblicazione(java.sql.Date.valueOf(dataPubblicazione));
			edizione.setEditore(editore);
			edizione.setAutore(Arrays.asList(autori));
			edizione.setCategoria(categorieScelte);
			gestoreEdizione.modificaEdizione(edizione);
			//Lo setto in sessione perché faccio redirect
			request.getSession().setAttribute("log", "Edizione modificata con successo!");
			//L'ISBN invece lo passo nell'URL, così non si confonde con altre edizioni aperte
			response.sendRedirect(request.getContextPath() + "/admin/modificaEdizione?isbn=" + isbn);
			return;	
			
			
			} catch (IllegalArgumentException | IllegalStateException ex) {
				request.setAttribute("log", ex.getMessage());
			} catch (SQLException ex) {
				request.setAttribute("log", "Errore di modifica dell'edizione:" + ex);
			}
		mostraPagina(request, response);
	}
	
	private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		request.setAttribute("listaLingue", LinguaEdizione.values());
		request.setAttribute("listaCategorie", CategoriaEdizione.values());
        request.setAttribute("contenuto", "/admin/modificaEdizione.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }

}

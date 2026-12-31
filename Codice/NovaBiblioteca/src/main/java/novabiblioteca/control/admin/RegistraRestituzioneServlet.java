package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import novabiblioteca.model.AccountOperatore;
import novabiblioteca.model.Prestito;
import novabiblioteca.model.Restituzione;
import novabiblioteca.service.GestorePrestito;
import novabiblioteca.service.GestoreRestituzione;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Date;

@WebServlet("/admin/registraRestituzione")
public class RegistraRestituzioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
	    String codiceFiscale = request.getParameter("codiceFiscale");
	    request.setAttribute("codiceFiscale", codiceFiscale);
	    try{
	    	int idPrestito = Integer.parseInt(request.getParameter("idPrestito"));
	    	Prestito prestitoDaCompletare = new GestorePrestito().getPrestitoById(idPrestito);
	    	if(prestitoDaCompletare == null) {
	    		request.setAttribute("errorMessage", "Prestito non trovato.");
	    		request.getRequestDispatcher("/common/error.jsp").forward(request, response);
	    		return;
	    	}
	    	request.setAttribute("prestito", prestitoDaCompletare);
	    	int ritardo = new GestoreRestituzione().calcolaRitardo(prestitoDaCompletare.getDataScadenza(), new Date());
	    	request.setAttribute("giorniRitardo", ritardo);
		    mostraPagina(request, response);
	    } catch (NumberFormatException ex){
	    	request.setAttribute("errorMessage", "Errore: " + ex);
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
	    } catch (SQLException ex) {
	    	request.setAttribute("errorMessage", "Errore di accesso alla pagina di restituzione.");
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
	    }
	}

	//Viene chiamata quando premo sul tasto per registrare e passa la password temporanea o ricorda il codice fiscale in caso di errore
	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// L'operatore che sta creando la sospensione (id_operatore nel DB)
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("utente") instanceof AccountOperatore)) {
            response.sendRedirect(request.getContextPath() + "/common/login");
            return;
        }
        
        try {
        	int idPrestito = Integer.parseInt(request.getParameter("idPrestito"));
        	GestorePrestito gestorePrestito = new GestorePrestito();
        	Prestito prestito = gestorePrestito.getPrestitoById(idPrestito);
            if(prestito == null) {
            	request.setAttribute("errorMessage", "Prestito non trovato.");
            	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            	return;
            }
            request.setAttribute("prestito", prestito);
            
            int ritardo = new GestoreRestituzione().calcolaRitardo(prestito.getDataScadenza(), new Date());
	    	request.setAttribute("giorniRitardo", ritardo);
	    	
	    	GestoreRestituzione gestoreRestituzione = new GestoreRestituzione();
	    	AccountOperatore operatore = (AccountOperatore) session.getAttribute("utente");
	    	Restituzione restituzione = new Restituzione(new Date(), 0);
	    	restituzione.setPrestito(prestito);
	    	restituzione.setRegistrataDa(operatore);
	    	new GestoreRestituzione().aggiungiRestituzione(restituzione);
	    	
	    	session.setAttribute("logSession", "Restituzione registrata con successo");
	    	response.sendRedirect(request.getContextPath() + "/admin/gestioneRestituzioni");
	    	
        } catch (NumberFormatException ex) {
        	request.setAttribute("errorMessage", "Id del prestito non valido.");
            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            request.setAttribute("log", "Errore: " + ex.getMessage());
            mostraPagina(request, response);
        } catch (SQLException ex) {
            log("Errore nella registrazione della restituzione", ex);
            request.setAttribute("errorMessage", "Errore del database. Riprova più tardi.");
            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        }
	}
	
	private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/registraRestituzione.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }

}

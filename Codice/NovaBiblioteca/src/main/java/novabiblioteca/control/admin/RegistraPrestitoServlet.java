package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.AccountOperatore;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.Prestito;
import novabiblioteca.service.GestoreAccount;
import novabiblioteca.service.GestoreCopia;
import novabiblioteca.service.GestorePrestito;
import novabiblioteca.service.GestoreSospensione;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

//Funziona sia per prestito di copia disponibile che per prestito di copia riservata
@WebServlet("/admin/registraPrestito")
public class RegistraPrestitoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
   
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String codiceFiscale = request.getParameter("codiceFiscale");
	    String copia = request.getParameter("idCopia");
	    //Serve a capire se rendere readonly il campo del codice fiscale oppure no
	    String tipo = request.getParameter("tipo");
	    if(codiceFiscale == null) {
	    	codiceFiscale = "";
	    }
	    request.setAttribute("codiceFiscale", codiceFiscale);
	    request.setAttribute("idCopia", copia);
	    request.setAttribute("tipo", tipo);
	    mostraPagina(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		// L'operatore che sta creando la sospensione (id_operatore nel DB)
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute("utente") instanceof AccountOperatore)) {
            response.sendRedirect(request.getContextPath() + "/common/login");
            return;
        }
        // "operatore" è il nome con cui DoLoginServlet salva l'utente
        Object utente = session.getAttribute("utente");
        AccountOperatore operatore = (AccountOperatore) utente;
        
        String id = request.getParameter("idCopia");
        String data = request.getParameter("dataFine");
        String codiceFiscale = request.getParameter("codiceFiscale");
        String tipo = request.getParameter("tipo");
        request.setAttribute("codiceFiscale", codiceFiscale);
        request.setAttribute("idCopia", id);
        request.setAttribute("dataFine", data);  
        request.setAttribute("tipo", tipo);
        
	    if (codiceFiscale == null || codiceFiscale.isBlank()) {
	    	request.setAttribute("log", "Errore: il codice fiscale non può essere vuoto.");
        	mostraPagina(request, response);
	        return;
	    }
	    codiceFiscale = codiceFiscale.trim();

	    int idCopia;
	    try {
	        idCopia = Integer.parseInt(id);
	    } catch (NumberFormatException ex) {
	    	request.setAttribute("log", "Errore: L'id della copia non è valido.");
	    	mostraPagina(request, response);
	        return;
	    }

	    if (idCopia <= 0) {
	    	request.setAttribute("log", "Errore: L'id della copia non è valido.");
	    	mostraPagina(request, response);
	        return;
	    }
        
	    if (data == null || data.isBlank()) {
	    	request.setAttribute("log", "Errore: Inserisci una data.");
	    	mostraPagina(request, response);
	        return;
	    }
		
        LocalDate dataFine;
        try {
            dataFine = LocalDate.parse(data.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
        	request.setAttribute("log", "Errore: Inserisci una data di restituzione valida.");
        	mostraPagina(request, response);
            return;
        }
        
		if (!dataFine.isAfter(LocalDate.now())) {
			request.setAttribute("log", "Errore: La data di restituzione deve essere successiva a oggi.");
			mostraPagina(request, response);
			return;
		}
        
        try {
        	GestoreAccount gestoreAccount = new GestoreAccount();
        	GestoreSospensione gestoreSospensione = new GestoreSospensione();
        	GestorePrestito gestorePrestito = new GestorePrestito();
        	GestoreCopia gestoreCopia = new GestoreCopia();        	
        	Copia copia = gestoreCopia.getCopiaById(idCopia);
        	Prestito prestito = new Prestito();
        			
            if(gestoreSospensione.verificaSospensione(codiceFiscale)) {
            	request.setAttribute("log", "Errore: Il lettore è temporaneamente sospeso!");
            	mostraPagina(request, response);
    			return;
            }
            
            // Se il lettore è registrato lo carico dal DB, così il gestore
            // può rimuovere le sue prenotazioni (lo fa solo per LettoreRegistrato)
            Lettore lettore;
            if (gestoreAccount.verificaAccount(codiceFiscale)) {
                lettore = gestoreAccount.ricercaLettore(codiceFiscale);
            } else {
                lettore = new Lettore();
                lettore.setCodiceFiscale(codiceFiscale);
            }
            
        	prestito.setLettore(lettore);
        	prestito.setCopia(copia);
        	prestito.setRegistratoDa(operatore); 
            prestito.setDataInizio(Date.valueOf(LocalDate.now()));
            prestito.setDataScadenza(Date.valueOf(dataFine));
        	
            gestorePrestito.aggiungiPrestito(prestito);
            request.getSession().setAttribute("logSession", "Prestito aggiunto con successo.");
            response.sendRedirect(request.getContextPath() + "/admin/gestionePrestiti");
        	
        }catch (IllegalArgumentException | IllegalStateException ex) {
        	request.setAttribute("log", "Errore: " + ex.getMessage());
        	mostraPagina(request, response);
        } catch (SQLException ex) {
        	request.setAttribute("errorMessage", ex);
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
        } 
	}
	
	//mostraPagina viene utilizzato quando l'errore può essere risolto semplicemente cambiando quello che c'è nei form
	private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/registraPrestito.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}
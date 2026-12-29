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


@WebServlet("/admin/registraPrestito")
public class RegistraPrestitoServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
   
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String codiceFiscale = request.getParameter("codiceFiscale");
	    String copia = request.getParameter("idCopia");
	    request.setAttribute("codiceFiscale", codiceFiscale);
	    request.setAttribute("idCopia", copia);

	    request.setAttribute("contenuto", "/admin/registraPrestito.jsp");
	    request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String codiceFiscale = request.getParameter("codiceFiscale");
        String id = request.getParameter("idCopia");
        String data = request.getParameter("dataFine");
        request.setAttribute("codiceFiscale", codiceFiscale);
        request.setAttribute("idCopia", id);
        request.setAttribute("dataFine", data);
        
	    if (codiceFiscale == null || codiceFiscale.isBlank()) {
	    	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
	        return;
	    }
	    codiceFiscale = codiceFiscale.trim();

	    int idCopia;

	    try {
	        idCopia = Integer.parseInt(id);
	    } catch (NumberFormatException e) {
	        request.getRequestDispatcher("/common/error.jsp").forward(request, response);
	        return;
	    }

	    if (idCopia <= 0) {
	        request.getRequestDispatcher("/common/error.jsp").forward(request, response);
	        return;
	    }
        
	    if (data == null || data.isBlank()) {
	        request.getRequestDispatcher("/common/error.jsp").forward(request, response);
	        return;
	    }
		
        LocalDate dataFine;
        try {
            dataFine = LocalDate.parse(data.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
        }
        
		if (!dataFine.isAfter(LocalDate.now())) {
			request.setAttribute("errore", "La data di restituzione deve essere successiva a oggi.");
		    request.setAttribute("contenuto", "/admin/registraPrestito.jsp");
		    request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
			return;
		}
        
        // L'operatore che sta creando la sospensione (id_operatore nel DB)
        HttpSession session = request.getSession(false);
        if (session == null) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
        }
        
        // "operatore" è il nome con cui DoLoginServlet salva l'utente
        Object utente = session.getAttribute("utente");
        if (!(utente instanceof AccountOperatore)) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
        }
		
        AccountOperatore operatore = (AccountOperatore) utente;
        
        try {

        	GestoreAccount gestoreAccount = new GestoreAccount();
        	GestoreSospensione gestoreSospensione = new GestoreSospensione();
        	GestorePrestito gestorePrestito = new GestorePrestito();
        	GestoreCopia gestoreCopia = new GestoreCopia();        	
        	Copia copia = gestoreCopia.getCopiaById(idCopia);
        	Prestito prestito = new Prestito();
        			
            if(gestoreSospensione.verificaSospensione(codiceFiscale)) {
            	request.setAttribute("errore", "il lettore è temporaneamente sospeso!");
    		    request.setAttribute("contenuto", "/admin/registraPrestito.jsp");
    		    request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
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
            
            response.sendRedirect(request.getContextPath() + "/admin/cercaLettori?codiceFiscale=" + codiceFiscale);
        	
        }catch (IllegalArgumentException e) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Errore nella creazione della sospensione", e);
            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        } 
	}
}
package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.AccountOperatore;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.Sospensione;
import novabiblioteca.service.GestoreAccount;
import novabiblioteca.service.GestoreSospensione;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

@WebServlet("/admin/registraSospensione")
public class RegistraSospensioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    
    public RegistraSospensioneServlet() {
        super();
    }

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String codiceFiscale = request.getParameter("codiceFiscale");
        request.setAttribute("codiceFiscale", codiceFiscale);
		mostraPagina(request, response);
	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		String codiceFiscale = request.getParameter("codiceFiscale");
		String messaggio = request.getParameter("messaggio");
		String data = request.getParameter("dataFine");
		request.setAttribute("codiceFiscale", codiceFiscale);
        request.setAttribute("messaggio", messaggio);
        request.setAttribute("dataFine", data);
		
	    if (codiceFiscale == null || codiceFiscale.isBlank() || !Lettore.isCodiceFiscaleValido(codiceFiscale)) {
	    	request.setAttribute("log", "Il codice fiscale deve essere valido.");
	    	mostraPagina(request, response);
	        return;
	    }   
	    
        if (messaggio == null || messaggio.isBlank() || messaggio.length() > 500) {
        	request.setAttribute("log", "Il messaggio della sospensione non può essere vuoto e deve essere al massimo di 500 caratteri.");
        	mostraPagina(request, response);
            return;
        }
        
        if (data == null || data.isBlank()) {
        	request.setAttribute("log", "La data deve essere valida.");
        	mostraPagina(request, response);
            return;
        }
        
        LocalDate dataFine;
        
        try {
            dataFine = LocalDate.parse(data.trim(), FORMATO_DATA);
        } catch (DateTimeParseException e) {
        	request.setAttribute("log", "La data inserita non è valida.");
            mostraPagina(request, response);
            return;
        }
        
        // L'operatore che sta creando la sospensione (id_operatore nel DB)
        HttpSession session = request.getSession(false);  
        if (session == null) {
        	response.sendRedirect(request.getContextPath() + "/common/login");
            return;
        }
        
        // "operatore" è il nome con cui DoLoginServlet salva l'utente:
        Object utente = session.getAttribute("utente");
        if (!(utente instanceof AccountOperatore)) {
        	response.sendRedirect(request.getContextPath() + "/common/login");
            return;
        }
        
        AccountOperatore operatore = (AccountOperatore) utente;
        
        try {
            GestoreAccount gestoreAccount = new GestoreAccount();
            GestoreSospensione gestoreSospensione = new GestoreSospensione();

            // Se il lettore è registrato lo carico dal DB, così il gestore
            // può rimuovere le sue prenotazioni (lo fa solo per LettoreRegistrato)
            Lettore lettore;
            if (gestoreAccount.verificaAccount(codiceFiscale)) {
                lettore = gestoreAccount.ricercaLettore(codiceFiscale);
            } else {
                lettore = new Lettore();
                lettore.setCodiceFiscale(codiceFiscale);
            }

            Sospensione sospensione = new Sospensione();
            sospensione.setLettore(lettore);
            sospensione.setRegistrataDa(operatore);
            sospensione.setMotivazione(messaggio);
            sospensione.setDataInizio(Date.valueOf(LocalDate.now()));  // oggi
            sospensione.setDataFine(Date.valueOf(dataFine));

            gestoreSospensione.aggiungiSospensione(sospensione);
            session.setAttribute("logSession", "Sospensione registrata con successo");
            // Successo: ricarico le informazioni del lettore
            response.sendRedirect(request.getContextPath() + "/admin/cercaLettori?codiceFiscale=" + codiceFiscale);

        } catch (IllegalArgumentException | IllegalStateException ex) {
        	request.setAttribute("log", "Errore: " + ex.getMessage());
        	mostraPagina(request, response);
        } catch(SQLException ex) {
        	request.setAttribute("errorMessage", "Errore nella creazione della sospensione: " + ex.getMessage());
            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        }
	}
	
	private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/registraSospensione.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }

}

package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.Lettore;
import novabiblioteca.model.Sospensione;
import novabiblioteca.model.AccountOperatore;
import novabiblioteca.service.GestoreAccount;
import novabiblioteca.service.GestoreSospensione;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

@WebServlet("/admin/CreaSospensione")
public class DoSpensioneServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);
    private static final String PAGINA_INFO_LETTORE = "/admin/cercaLettori";
    
    public DoSpensioneServlet() {
        super();
    }

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		
		String codiceFiscale = request.getParameter("codiceFiscale");
		String messaggio = request.getParameter("messaggio");
		String data = request.getParameter("dataFine");
		
	    if (codiceFiscale == null || codiceFiscale.isBlank()) {
	    	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
	        return;
	    }
	    
	    codiceFiscale = codiceFiscale.trim();
	    
        if (messaggio == null || messaggio.isBlank() || messaggio.length() > 500) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
        }
        
        if (data == null) {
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
        
        // L'operatore che sta creando la sospensione (id_operatore nel DB)
        HttpSession session = request.getSession(false);
        if (session == null) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
            return;
        }
        // "operatore" è il nome con cui DoLoginServlet salva l'utente: <-- ADATTA
        Object utente = session.getAttribute("utente");
        if (!(utente instanceof AccountOperatore)) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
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
            sospensione.setRegistrataDa(operatore);                       // <-- ADATTA
            sospensione.setMotivazione(messaggio);
            sospensione.setDataInizio(Date.valueOf(LocalDate.now()));  // oggi
            sospensione.setDataFine(Date.valueOf(dataFine));

            gestoreSospensione.aggiungiSospensione(sospensione);

            // 7) Successo: ricarico le informazioni del lettore
            response.sendRedirect(request.getContextPath() + "/admin/cercaLettori?codiceFiscale=" + codiceFiscale);

        } catch (IllegalArgumentException e) {
        	request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        } catch (SQLException e) {
            getServletContext().log("Errore nella creazione della sospensione", e);
            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        }
	}

	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}

}

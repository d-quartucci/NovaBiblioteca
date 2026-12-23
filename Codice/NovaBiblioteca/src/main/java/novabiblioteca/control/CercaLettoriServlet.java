package novabiblioteca.control;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.LettoreRegistrato;
import novabiblioteca.service.GestoreAccount;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.sql.DataSource;

@WebServlet("/admin/CercaLettori")
public class CercaLettoriServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

		String codiceFiscale = request.getParameter("CFLettore");
		
		
        // 1) controllo solo sulla lunghezza, maiuscole/minuscole non contano
        if (codiceFiscale == null || codiceFiscale.trim().length() != 16) {
            request.setAttribute("errore", "Il codice fiscale deve avere 16 caratteri.");
            request.setAttribute("lettori", new ArrayList<LettoreRegistrato>());
            mostraListaLettori(request, response);
            return;
        }
        
        codiceFiscale = codiceFiscale.trim();
        DataSource ds = (DataSource) getServletContext().getAttribute("ds");
        GestoreAccount gestore = new GestoreAccount(ds);

        LettoreRegistrato lettore = null;
        try {
            // 2) cerca il lettore registrato (non l'account) con quel CF
            lettore = gestore.ricercaLettore(codiceFiscale);
            if (lettore == null) {
            	request.setAttribute("errore", "Nessun lettore registrato con questo codice fiscale.");
            }
        } catch (SQLException e) {
            request.setAttribute("errore", "Errore durante la ricerca del lettore.");
            getServletContext().log("Errore nella ricerca del lettore", e);
        }
        request.setAttribute("lettore", lettore);
        mostraListaLettori(request, response);
    }

    private void mostraListaLettori(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/infoLettore.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
    
	protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
		doPost(request, response);
	}
}

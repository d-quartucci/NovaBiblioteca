package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.Prestito;
import novabiblioteca.service.GestorePrestito;

import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Set;

@WebServlet("/admin/gestionePrestiti")
public class GestionePrestitiServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request,HttpServletResponse response)throws ServletException, IOException {
    	
        caricaPagina(request, response, null);
    }

    protected void doPost(HttpServletRequest request,HttpServletResponse response)throws ServletException, IOException {

        String dataParametro = request.getParameter("data");

        Date data = null;

        if (dataParametro != null && !dataParametro.isBlank()) {

            try {
                data = Date.valueOf(LocalDate.parse(dataParametro));
            } catch (IllegalArgumentException | DateTimeParseException e) {

                request.setAttribute("errore","La data inserita non è valida.");
                caricaPagina(request, response, null);
                return;
            }
        }
       
        caricaPagina(request, response, data);
    }

    private void caricaPagina(HttpServletRequest request,HttpServletResponse response,Date data )throws ServletException, IOException {

        try {
        	GestorePrestito gestorePrestiti = new GestorePrestito();
            Set<Prestito> prestiti = gestorePrestiti.ricercaTuttePrestiti(data);

            request.setAttribute("listaPrestiti", prestiti);

            if (data != null) {
                request.setAttribute("data", data.toString());
            }

            request.setAttribute("contenuto","/admin/gestionePrestiti.jsp");

            request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);

        } catch (SQLException e) {

            request.setAttribute("errorMessage","Errore durante il recupero delle prenotazioni.");

            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        }
    }
}

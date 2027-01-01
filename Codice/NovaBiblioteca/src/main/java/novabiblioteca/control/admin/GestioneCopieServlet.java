package novabiblioteca.control.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.Copia;
import novabiblioteca.model.Edizione;
import novabiblioteca.service.GestoreCopia;
import novabiblioteca.service.GestoreEdizione;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Set;

@WebServlet("/admin/gestioneCopie")
public class GestioneCopieServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    //Carica l'edizione e le relative copie attive
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {

        String isbn = request.getParameter("isbn");

        HttpSession sessione = request.getSession();

        // Recupera il messaggio dalla sessione
        String log = (String) sessione.getAttribute("log");
        if (log != null) {
            request.setAttribute("log", log);
            sessione.removeAttribute("log");
        }
        
        try {
            GestoreEdizione gestoreEdizione = new GestoreEdizione();
            GestoreCopia gestoreCopia = new GestoreCopia();

            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);

            if (edizione == null) {
                sessione.setAttribute("errorMessage", "L'edizione richiesta non esiste.");
                request.getRequestDispatcher("/common/error.jsp").forward(request, response);
                return;
            }

            Set<Copia> listaCopie = gestoreCopia.getCopieAttiveByEdizione(edizione);

            request.setAttribute("edizione", edizione);
            request.setAttribute("listaCopie", listaCopie);
            
        } catch (SQLException ex) {
            ex.printStackTrace();
            sessione.setAttribute("errorMessage", "Errore nel caricamento della pagina delle copie richiesta.");
            request.getRequestDispatcher("/common/error.jsp").forward(request, response);
        }

        mostraPagina(request, response);
    }

    // Gestisce l'aggiunta e la rimozione delle copie
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String isbn = request.getParameter("isbn");
        String tipo = request.getParameter("tipo");
        try {
            GestoreEdizione gestoreEdizione = new GestoreEdizione();
            GestoreCopia gestoreCopia = new GestoreCopia();
            
            Edizione edizione = gestoreEdizione.getEdizioneById(isbn);
            if (edizione == null) {
                throw new IllegalArgumentException("L'edizione richiesta non esiste.");
            }

            if ("aggiungiCopia".equals(tipo)) {
                gestoreCopia.aggiungiCopia(edizione);
                request.getSession().setAttribute("log", "Copia aggiunta con successo!");
            } else if ("eliminaCopia".equals(tipo)) {
                String parametroId = request.getParameter("idCopia");
                int idCopia = Integer.parseInt(parametroId);
                Copia copia = gestoreCopia.getCopiaById(idCopia);
                gestoreCopia.rimuoviCopia(copia);
                request.getSession().setAttribute("log", "Copia rimossa con successo!");
            } else {
                throw new IllegalArgumentException("Operazione non riconosciuta.");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            request.getSession().setAttribute("log", ex.getMessage());
        } catch (SQLException ex) {
            ex.printStackTrace();
            request.getSession().setAttribute("log", "Errore durante l'operazione richiesta: " + ex.getMessage());
        }
        
        response.sendRedirect(request.getContextPath() + "/admin/gestioneCopie?isbn=" + isbn);
    }

    private void mostraPagina(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setAttribute("contenuto", "/admin/gestioneCopie.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}

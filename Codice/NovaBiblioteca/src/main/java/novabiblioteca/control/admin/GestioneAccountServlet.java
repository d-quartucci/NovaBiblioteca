package novabiblioteca.control.admin;
 
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

 
@WebServlet("/admin/GestioneAccount")
public class GestioneAccountServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
 
    protected void doGet(HttpServletRequest request, HttpServletResponse response)throws ServletException, IOException {
        // pagina da mostrare dentro la dashboard
        request.setAttribute("contenuto", "/admin/gestioneAccount.jsp");
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
 
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
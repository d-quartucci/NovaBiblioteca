package novabiblioteca.control;
 
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import novabiblioteca.model.Account;
import novabiblioteca.service.GestoreAccount;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;

import javax.sql.DataSource;
 
@WebServlet("/admin/GestoreAccount")
public class GestoreAccountServlet extends HttpServlet {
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
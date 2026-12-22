package novabiblioteca.control.filter;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import novabiblioteca.model.Account;
import novabiblioteca.model.AccountLettore;

import java.io.IOException;

@WebFilter("/*")
public class AuthFilter extends HttpFilter implements Filter {

	private static final long serialVersionUID = 1L;

	public AuthFilter() {
        super();
    }

	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		
		Account account = null;
		String ruolo = null;
		HttpSession sessione = httpRequest.getSession(false);
		if(sessione != null) {
			account = (Account) sessione.getAttribute("utente");
			ruolo = (String) sessione.getAttribute("ruolo");
		}
		
		String path = httpRequest.getServletPath();
		
		//Blocco l'accesso diretto alle JSP
        if (httpRequest.getDispatcherType() == DispatcherType.REQUEST && path.endsWith(".jsp")) {
            httpResponse.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        
		//Controllo per le pagine user
		if(path.contains("/user/") && account == null) {
			sessione = httpRequest.getSession();
			sessione.setAttribute("errorLogin", "Effettua l'accesso per continuare!");
			httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
			return;
		} 
		
		//Controllo per le pagine admin
		if(path.contains("/admin/") && (account == null || !"Operatore".equals(ruolo))) {
			httpResponse.sendRedirect(httpRequest.getContextPath() + "/home");
			return;
		}
		
		if (path.equals("/changePassword")) {

		    if (account == null || !(account instanceof AccountLettore)) {
		        httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
		        return;
		    }

		    AccountLettore lettore = (AccountLettore) account;

		    if (!Boolean.TRUE.equals(lettore.getIsPasswordTemp())) {
		        httpResponse.sendRedirect(httpRequest.getContextPath() + "/home");
		        return;
		    }
		}
		
		chain.doFilter(request, response);
	}
}
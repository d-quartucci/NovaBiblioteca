<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
 <!-- Sezione ricerca Utente-->
 	<section class= "contenitore" id="filtriUtentiAdmin" >
    	<form id= "formFiltriAdmin"  name= "formFiltriAdmin" method="POST" action="${pageContext.request.contextPath}/admin/CercaLettori">
    		<label for = "CFlettore">Codice Fiscale:  </label>
    		<input type= "text" id= "CFlettore" name = "CFLettore">
    		<button type="submit" class="bottoneCerca">Cerca</button>
    	</form>
    </section>
 <section class= "contenitore" id="listaLettori">
    		<h1>Lista Lettori</h1>
    	<c:if test="${not empty lettori}">
    			<table class= "tabellaAdmin">
    				<thead>
    						<tr>
    							<th>Codice Fiscale</th>
								<th>Nome</th>
								<th>Cognome</th>
								<th>Email</th>
								<th></th>
    						</tr>
    				</thead>
    				<tbody>
						<c:forEach var="l" items="${lettori}">			
								<tr>
									<td>${l.codiceFiscale}</td>
									<td>${l.nome}</td>
									<td>${l.cognome}</td>
									<td>${l.email}</td>
    								<td>
    								 <!-- Usato il post per nascondere il CF del lettore-->
									    <form action="${pageContext.request.contextPath}/admin/InfoLettoreServlet" method="POST">
									        <input type="hidden"  name="codiceFiscale"  value="${l.codiceFiscale}">
									        <button type="submit" class="bottoneCerca">
									            Visualizza
									        </button>
									    </form>
								    </td>
    							</tr>
						</c:forEach>
    				</tbody>
    			</table>
    	 </c:if>
    	 <c:if test="${empty lettori}">
               <h2 class="emptyTable">Nessun lettore presente!</h2>
    	</c:if>
  </section>

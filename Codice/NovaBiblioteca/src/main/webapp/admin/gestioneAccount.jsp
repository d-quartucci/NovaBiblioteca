<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
 <!-- Sezione ricerca Utente-->
 	<section class= "contenitored" id="filtriUtentiAdmin" >
    	<form id= "formFiltriAdmin"  name= "formFiltriAdmin" method="POST" action="${pageContext.request.contextPath}/admin/cercaLettori">
    		<label for = "CFlettore">Codice Fiscale: </label>
    		<input type= "text" id= "CFlettore" name = "CFLettore">
    		<button type="submit" class="bottoneCerca">Cerca</button>
    	</form>
    	<c:if test="${not empty errore}">
    		<p class="erroreRicerca">${errore}</p>
		</c:if>
    </section>
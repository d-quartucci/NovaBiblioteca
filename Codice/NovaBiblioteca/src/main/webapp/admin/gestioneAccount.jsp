<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
 <!-- Sezione ricerca Utente-->
 	<section class= "contenitored" id="filtriUtentiAdmin" >
    	<form id= "formFiltriAdmin"  name= "formFiltriAdmin" method="POST" action="${pageContext.request.contextPath}/admin/cercaLettori">
			<div class="input-group w-75 mx-auto my-3">
	    		<input type="text" id="codiceFiscale" placeholder="Codice Fiscale del lettore" name="codiceFiscale" class="form-control">
	    		<button type="submit" class="bottoneCerca btn-solid theme-primary">Cerca</button>
    		</div>
    	</form>
    	<c:if test="${not empty errore}">
    		<p class="erroreRicerca">${errore}</p>
		</c:if>
    </section>
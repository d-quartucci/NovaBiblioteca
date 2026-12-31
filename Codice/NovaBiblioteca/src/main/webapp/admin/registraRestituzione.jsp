<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
	
<h1>Registrazione restituzione per il prestito con ID <c:out value="${prestito.idPrestito}"/></h1>

<section id="informazioniPrestito">
	<c:if test="${giorniRitardo <= 0}"> 
		<h3>Restituzione avvenuta nei tempi stabiliti</h3>
	</c:if>
	<c:if test="${giorniRitardo > 0}"> 
		<h3>Restituzione avvenuta con un ritardo di ${giorniRitardo} giorni</h3>
	</c:if>
	
	<p>Preso in prestito da: ${prestito.lettore.codiceFiscale}</p>
	<p>Effettuato in data: <fmt:formatDate value="${prestito.dataInizio}" pattern="dd/MM/yyyy"/></p>
	<p>Scade in data: <fmt:formatDate value="${prestito.dataScadenza}" pattern="dd/MM/yyyy"/></p>
	<p>Per la copia con ID: ${prestito.copia.idCopia}</p>
	<p>Dell'edizione: ${prestito.copia.edizione.titolo}</p>
</section>

<section id="sezioneRegister">
	<form action="${pageContext.request.contextPath}/admin/registraRestituzione" method="POST">
		 <fieldset>
		 	<input type="hidden" name="idPrestito" value="${prestito.idPrestito}">
			<button type="submit" class="conferma">Conferma</button>
		 </fieldset>
	</form>
	<div class= "Annulla">
        <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}"
           class="btn btn-solid theme-danger">Annulla</a>
	</div> 
</section>

<section id="log">
	${log}
</section>
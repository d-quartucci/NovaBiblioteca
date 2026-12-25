<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
	
<section id="sezioneRegister">
	<form action="${pageContext.request.contextPath}/admin/DoRegistraRestituzioneServlet" method="POST">
		 <fieldset>
			  <label for="idCopai">ID Copia:</label>
			  <input type="text" id="idCopia" name="idCopia" value="${idCopia}" readonly><br><br>
			  <button type="submit" class="conferma">Conferma</button>
		 </fieldset>
	</form>
	<c:if test="${giorniRitardo <= 0}"> 
		<p>Restituzione avvenuta nei tempi stabiliti</p>
	</c:if>
	<c:if test="${giorniRitardo > 0}"> 
		<p>Restituzione avvenuta con un ritardo di ${giorniRitardo} giorni</p>
	</c:if>
	<div class= "Annulla">
		<form action="${pageContext.request.contextPath}/admin/CercaLettoriServlet" method="POST">
		    <input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
		      <button type="submit" class="annulla">Annulla</button>
		</form>
	</div> 
</section>
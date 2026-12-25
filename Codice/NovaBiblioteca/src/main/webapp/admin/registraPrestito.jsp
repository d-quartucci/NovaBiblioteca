<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
	
<section id="sezioneRegister">
	<form action="${pageContext.request.contextPath}/admin/DoRegistraPrestitoServlet" method="POST">
		 <fieldset>
			  <c:if test="${empty codiceFiscale}">				
				    <label for="codiceFiscale">Codice Fiscale:</label>
				    <input type="text" id="codiceFiscale" name="codiceFiscale" required> <!-- Lettore non registrato quindi non ha una prenotazione -->
			  </c:if>
			  <c:if test="${not empty codiceFiscale}">
				    <label for="codiceFiscale">Codice Fiscale:</label>	
				    <input type="text" id="codiceFiscale" value="${codiceFiscale}" readonly><!-- Lettore registrato quindi ha una prenotazione -->
				    <input type="hidden" name="codiceFiscale" value="${codiceFiscale}">				
			  </c:if>
			  <label for="idCopai">ID Copia:</label>
			  <input type="text" id="idCopia" name="idCopia" value="${idCopia}" readonly><br><br>
			  <label for="finePrestitoy">Da restituire entro:</label>
			  <input type="date" id="finePrestito" name="finePrestito" required><br><br>
			  <button type="submit" class="conferma">Conferma</button>
		 </fieldset>
	</form>
	<div class= "Annulla">
		<form action="${pageContext.request.contextPath}/admin/AnnullaRegPrestitoServlet" method="POST">
		      <input type="hidden"name="idCopia"value="${idCopia}">
		      <button type="submit" class="annulla">Annulla</button>
		</form>
	</div>
</section>
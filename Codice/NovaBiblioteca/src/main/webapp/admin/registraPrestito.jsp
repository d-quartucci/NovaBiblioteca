<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
	
	

<section id="log">
<c:if test="${not empty log}">
	<div class="card mx-auto p-4 shadow">
		<p>${log}</p>
	</div>	
</c:if>
</section>	
	
<section id="sezioneRegister">
<div class="card mx-auto p-4 shadow">
	<form action="${pageContext.request.contextPath}/admin/registraPrestito" method="POST">
		 <fieldset>
			  <c:if test="${empty codiceFiscale}">		
				  <label class="form-label" for="codiceFiscale">
				  	<i class="bi bi-person"></i>
				  	Codice Fiscale
				  </label>
				  <input type="text" class="form-control" placeholder="Codice Fiscale" id="codiceFiscale" name="codiceFiscale" required pattern="[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]$"> <!-- Lettore non registrato quindi non ha una prenotazione -->
			  </c:if>
			  <c:if test="${not empty codiceFiscale}">
				    <label for="codiceFiscale">Codice Fiscale:</label>	
				    <input type="text" id="codiceFiscale" value="${codiceFiscale}" readonly><!-- Lettore registrato quindi ha una prenotazione -->
				    <input type="hidden" name="codiceFiscale" value="${codiceFiscale}">				
			  </c:if>
			  <label for="idCopia">ID Copia:</label>
			  <input type="text" id="idCopia" name="idCopia" value="${idCopia}" readonly><br><br>
			  <section class="dataFine">
				<div class="form-field mb-4">
				  <label for="datepickerInput" class="form-label">Da restituire entro:</label>
				  <div class="form-control form-adorn">
				    <input type="text" name="dataFine" class="form-ghost" id="dataFine" data-bs-locale="en-US" data-bs-toggle="datepicker" 
				    	data-bs-toggle-element="#datepickerButton" data-bs-show-on-focus="false" autocomplete="off" placeholder="MM/DD/YYYY" required>
				    <button type="button" class="btn-icon" id="datepickerButton" aria-label="Choose departure date">
				      <i class="bi bi-calendar-week" aria-hidden="true"></i>
				    </button>
				  </div>
				</div>
			  </section>
			  <button type="submit" class="conferma">Conferma</button>
		 </fieldset>
	</form>
	<div class= "Annulla">
		<c:if test="${codiceFiscale}">
	       <a href="${pageContext.request.contextPath}/admin/cercaLettori?CFLettore=${codiceFiscale}"
				class="btn btn-solid theme-danger">Annulla</a>
		</c:if>
		<c:if test="${empty codiceFiscale}">
			<a href="${pageContext.request.contextPath}/admin/dashboard"
				class="btn btn-solid theme-danger">Annulla</a>
		</c:if>
	</div>
</div>
</section>
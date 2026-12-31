<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section id="sezioneRegister">
	<c:if test="${not empty passwordTemporanea}">
		<h1 class="presentazione">Registrazione completata</h1>
		<p>Password temporanea: <strong><c:out value="${passwordTemporanea}"/></strong></p>
		<p>Comunicala al lettore: non verrà mostrata di nuovo.</p>
		<form method="GET" action="${pageContext.request.contextPath}/admin/gestioneAccount">
			<button type="submit">Conferma</button>
		</form>
	</c:if>
	
	<c:if test="${empty passwordTemporanea}">
		<section class="contenitore" id="sezioneRegister">
		<form id="registerForm" name="registerForm" method="POST" action="${pageContext.request.contextPath}/admin/registraLettore">
		
			<fieldset>
			<div>
				<label for="codiceFiscale">Codice Fiscale:</label>
				<input name="codiceFiscale" id="codiceFiscale" value="${codiceFiscale}" readonly/>
			</div>
			</fieldset>
			
			<fieldset>
				<legend>Credenziali di accesso</legend>
				<div class="riga">
					<label for="email">Email:</label>
					<input name="email" id="email" type="text" pattern="^\S+@\S+\.\S+$" required/>
				</div>	
			</fieldset>

			<fieldset>
				<legend>Informazioni</legend>
				<div class="riga">
					<label for="nome">Nome:</label>
					<input name="nome" id="nome" type="text" required/>
				</div>
				
	   			<div class="riga">
					<label for="cognome">Cognome:</label>
					<input name="cognome" id="cognome" type="text" required/>
				</div>
			</fieldset>
			<div class="riga">
				<label for="consenso">Il lettore acconsente al trattamento dei dati personali</label>
				<input name="consenso" id="consenso" type="checkbox" required>
			</div>
			<div class="riga">
				<button type="submit" id="submit">Registra</button>
				<a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}">Annulla</a>
			</div>
		</form>
		<section id="log">
		<c:if test="${not empty log}">
			<p>${log}</p>
		</c:if>
		</section>	
	</section>
	</c:if>
	

</section>
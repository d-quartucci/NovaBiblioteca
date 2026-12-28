<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section id="sezioneRegister">
		<section class="contenitore" id="sezioneRegister">
		<form id="registerForm" name="registerForm" method="POST" action="${pageContext.request.contextPath}/admin/registraEdizione">
		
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
				<a href="${pageContext.request.contextPath}/admin/cercaLettori?CFLettore=${codiceFiscale}">Annulla</a>
			</div>
		</form>
		<section id="log">
		<c:if test="${not empty log}">
			<p>${log}</p>
		</c:if>
		</section>	
	</section>
</section>
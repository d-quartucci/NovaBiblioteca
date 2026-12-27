<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section id="sezioneRegister">
	<c:if test="${not empty passwordTemporanea}">
		<h1 class="presentazione">Reset della password completato</h1>
		<p>Password temporanea: <strong><c:out value="${passwordTemporanea}"/></strong></p>
		<p>Comunicala al lettore: non verrà mostrata di nuovo.</p>
		<form method="GET" action="${pageContext.request.contextPath}/admin/GestioneAccount">
			<button type="submit">Conferma</button>
		</form>
	</c:if>
	
	<c:if test="${empty passwordTemporanea}">
	<h1 class="presentazione">Modificando ${codiceFiscale}</h1>
		<section class="contenitore" id="sezioneRegister">
		<form id="modifyForm" name="modifyForm" method="POST" action="${pageContext.request.contextPath}/admin/modificaLettore">
		<input type="hidden" name="tipo" value="modifica">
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
					<input name="email" id="email" type="text" pattern="^\S+@\S+\.\S+$" value="${account.email}" required/>
				</div>	
			</fieldset>

			<fieldset>
				<legend>Informazioni</legend>
				<div class="riga">
					<label for="nome">Nome:</label>
					<input name="nome" id="nome" type="text" value="${account.lettoreRegistrato.nome}" required/>
				</div>
				
	   			<div class="riga">
					<label for="cognome">Cognome:</label>
					<input name="cognome" id="cognome" type="text" value="${account.lettoreRegistrato.cognome}" required/>
				</div>
			</fieldset>

			<div class="riga">
				<button type="submit" id="submitModifica">Conferma</button>
				<a href="${pageContext.request.contextPath}/admin/cercaLettori?CFLettore=${codiceFiscale}">Annulla</a>
			</div>
		</form>
		
		<form id="resetPassword" name="resetPassword" method="POST" action="${pageContext.request.contextPath}/admin/modificaLettore">
			<input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
			<input type="hidden" name="tipo" value="resetPassword">
			<button type="submit" id="submitReset">Reset Password</button>
		</form>
	</section>
	
	<section id="log">
		<c:if test="${not empty log}">
			<p>${log}</p>
		</c:if>
	</section>	
	
	</c:if>
</section>
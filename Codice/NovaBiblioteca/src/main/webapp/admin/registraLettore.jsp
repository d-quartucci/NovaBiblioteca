<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
	
<section id="sezioneRegister">
	<h1 class="presentazione">Registra un lettore</h1>
	<section class="contenitore" id="sezioneRegister">
		<form id="registerForm" name="registerForm" method="POST" action="${pageContext.request.contextPath}/DoRegisterServlet">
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
					<span id="errorEmail" class="error"></span><br/>
				</div>	
			</fieldset>

			<fieldset>
				<legend>Informazioni</legend>
				<div class="riga">
					<label for="nome">Nome:</label>
					<input name="nome" id="nomeUtente" type="text" required/>
					<span id="errorNome" class="error"></span><br/>
				</div>
				
	   			<div class="riga">
					<label for="cognome">Cognome:</label>
					<input name="cognome" id="cognome" type="text" required/>
					<span id="errorCognome" class="error"></span><br/>
				</div>
		
			</fieldset>
			<div class="rigaExtra">
				<button type="submit" id="submit">Registra</button>
			</div>
		</form>
	</section>
</section>
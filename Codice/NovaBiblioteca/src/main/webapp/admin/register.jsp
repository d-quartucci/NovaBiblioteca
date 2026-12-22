<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>

<head>
	<meta charset="UTF-8">
	<title>Effettua la registrazione</title>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>
<section id="sezioneRegister">
	<h1 class="presentazione">Registra un lettore</h1>
	<section class="contenitore" id="sezioneRegister">

		<form id="registerForm" name="registerForm" method="POST" action="${pageContext.request.contextPath}/DoRegisterServlet" onsubmit="return validateRegister()">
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
				
				<div class="riga">
					<label for="password">Password:</label>
					<input name="password" id="password" type="password" pattern="\d" minlength=8 required/>
					<span id="errorPassword" class="error"></span><br/>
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

<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
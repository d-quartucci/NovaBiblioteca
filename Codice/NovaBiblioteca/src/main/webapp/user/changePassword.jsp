<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Cambia password</title>
</head>
<body>
<h1>Inserisci la nuova password</h1>
<p>In seguito alla registrazione o ad una richiesta di cambio password, devi inserire una nuova password permanente per il tuo account!<p>
<p>La password deve rispettare i seguenti parametri:</p>
	<ul>
		<li>Deve avere almeno 8 caratteri.</li>
		<li>Deve contenere almeno un numero.</li>
	</ul>
	<form id="changePasswordForm" name="changePasswordForm" method="POST" action="${pageContext.request.contextPath}/doChangePassword">		
		<div class="riga">
			<label for="password">Password:</label>
			<input name="password" id="password" type="password" pattern="(?=.*\d).{8,}" minlength=8 required/>
		</div>	
		<div>
				<button type="submit" id="submit">Conferma</button>
		</div>
	</form>
</body>
</html>
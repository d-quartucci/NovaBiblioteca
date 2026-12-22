<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>NovaBiblioteca – Ora anche online!</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>

<section id="informazioniRegistrazione" class="contenitore">
	<h1>Registrati al nostro sistema!</h1>
	<h3>La registrazione ti permetterà di accedere al nostro sistema di prenotazioni online!</h3>
	<p>Per registrarti al nostro sistema, basterà recarsi in biblioteca a richiedere la registrazione ad uno dei nostri operatori. 
	In seguito alla registrazione, ti sarà assegnata una password temporanea che potrai cambiare durante il primo accesso.</p>
	<h3>Sei già registrato? Fai <a href="${pageContext.request.contextPath}/login">qui</a> il login!</h3>
</section>

<jsp:include page="/fragments/footer.jsp"/>
</body>
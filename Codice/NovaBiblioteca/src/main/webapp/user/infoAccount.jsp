<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Catalogo bibliotecario</title>
	<jsp:include page="/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>
	
<section id="sezioneInformazioniLettore">
	<h1>Informazioni del tuo account:</h1>
		<fieldset>
			<legend>Informazioni di servizio</legend>
			<div class="riga">
				<p><b>E-mail:</b> ${account.email}</p>
			</div>
			<div class="riga">
				<p><b>Stato sospensione:</b>
				<c:if test="${not empty sospensione}">
					sospeso fino al <b><i>${sospensione.dataFine}</i></b>.
				</c:if>
				<c:if test="${empty sospensione}">
					non sei sospeso.
				</c:if>
				</p>
			</div>
		</fieldset>

		<fieldset>
			<legend>Dati personali</legend>
			<div class="riga">
				<p><b>Nome:</b> ${account.lettoreRegistrato.nome}</p>
			</div>
	   		<div class="riga">
				<p><b>Cognome:</b> ${account.lettoreRegistrato.cognome}</p>
			</div>
		</fieldset>
		<br><p>Questi dati sono visibili solo a te e agli operatori, secondo le norme di sicurezza.</p>
	</section>
<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Le tue prenotazioni</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>

	<section id="presentazione" class="contenitore">
		<h1>Le tue prenotazioni</h1>
	</section>
	
	<section id="sezionePrenotazioni" class="contenitore">
		<c:if test="${sospeso}">
			<h3>Sei temporaneamente sospeso. <br>A causa della sospensione, le tue prenotazioni attive sono state annullate e non potrai effettuarne altre.</h3>
		</c:if>
		<c:if test="${!sospeso}">
			<c:if test="${empty listaPrenotazioni}">
				<h3>Nessuna prenotazione attiva.</h3>
			</c:if>
			<c:if test="${not empty listaPrenotazioni}">
				<c:forEach var="p" items="${listaPrenotazioni}">
					<div class="contenitore">
						<h3>Copia di "<a href="${pageContext.request.contextPath}/edizione?isbn=${p.copiaPrenotata.edizione.isbn}">${p.copiaPrenotata.edizione.titolo}</a>" prenotata fino al <i>${p.dataFine}</i> in data <i>${p.dataInizio}</i></h3><br>
						<form action="${pageContext.request.contextPath}/user/rimuoviPrenotazione" method="POST">
							<input type="hidden" name="prenotazione" value="${p.idPrenotazione}">
							<button type="submit">Cancella prenotazione</button>
						</form>
					</div>
				</c:forEach>
			</c:if>
		</c:if>
	</section>

<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
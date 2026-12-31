<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>Le tue prenotazioni</title>
	<jsp:include page="/fragments/head.jsp"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>

	<header id="presentazione" class="container text-center py-5">
	    <h1 class="display-6 fw-bold">Le tue prenotazioni</h1>
	    <p class="text-body-secondary">
	        Consulta e gestisci le prenotazioni delle tue copie.
	    </p>
	</header>
	
	<section id="sezionePrenotazioni" class="contenitore">
		<!-- caso del essere sospesi -->
		<c:if test="${sospeso}">
			<h3>Sei temporaneamente sospeso. <br>A causa della sospensione, le tue prenotazioni attive sono state annullate e non potrai effettuarne altre.</h3>
		</c:if>
		<!-- se invece non si e' sospesi -->
		<c:if test="${!sospeso}">
			<!-- Messaggio del se non ci sono prenotazioni -->
			<c:if test="${empty listaPrenotazioni}">
				<h3>Nessuna prenotazione attiva.</h3>
			</c:if>
			<!-- mostra le card delle prenotazioni se ci sono prenotazioni attive -->
			<c:if test="${not empty listaPrenotazioni}">
				<c:forEach var="p" items="${listaPrenotazioni}">
					<!-- dentro al foreach -->
					<div class="contenitore card theme-info">
						<div class="card-header">Prenotazione</div>
						<div class="card-body">
							<h4 class="card-title">Copia di "<a href="${pageContext.request.contextPath}/edizione?isbn=${p.copiaPrenotata.edizione.isbn}">${p.copiaPrenotata.edizione.titolo}</a>"</h4>
							<p class="card-text">prenotata fino al <i><fmt:formatDate value="${p.dataFine}" pattern="dd/MM/yyyy"/></i> 
							<br>prenotata in data <i><fmt:formatDate value="${p.dataInizio}" pattern="dd/MM/yyyy"/></i><br>
							<form action="${pageContext.request.contextPath}/user/rimuoviPrenotazione" method="POST">
								<input type="hidden" name="prenotazione" value="${p.idPrenotazione}">
								<button type="submit" class = "btn-solid theme-danger">Cancella prenotazione</button>
							</form>
						</div>
					</div>
				</c:forEach>
			</c:if>
		</c:if>
	</section>

<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>${edizione.titolo}</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>
<section id="presentazione" class="contenitore">
	<h2>${edizione.titolo}</h2>
	<h3>
    	<c:forEach var="a" items="${edizione.autore}" varStatus="stato"><c:out value="${a}"/>${stato.last ? '.' : ', '}</c:forEach>
	</h3>
	<h4>ISBN: ${edizione.isbn}</h4>
	<p>Editore: ${edizione.editore}.
		<br>Data di pubblicazione: <fmt:formatDate value="${edizione.dataPubblicazione}" pattern="dd/MM/yyyy"/>
		<br>Lingua: ${edizione.lingua}.
		<br>Categoria: <c:forEach var="c" items="${edizione.categoria}" varStatus="stato"><c:out value="${c}"/>${stato.last ? '.' : ', '}</c:forEach> 
	</p>
</section>
<section id="prenotazione" class="contenitore">
	<c:if test="${sessionScope.ruolo == 'lettore'}">	
		<form action="${pageContext.request.contextPath}/user/prenota" method="POST">
			<input type="hidden" name="isbn" value="${edizione.isbn}">
			<button type="submit">Prenota una copia!</button>
		</form>
	</c:if>
	<c:if test="${empty sessionScope.utente}">	
		<h3><a href="${pageContext.request.contextPath}/login">Accedendo</a> al tuo account NovaBiblioteca, puoi prenotare una copia online!</h3>
	</c:if>
</section>

<jsp:include page="/fragments/footer.jsp"/>
</body>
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

<section id="benvenuto" class="contenitore">
	<c:if test="${empty sessionScope.utente}">	
		<h1>Benvenuto su NovaBiblioteca.</h1>
	</c:if>
	<c:if test="${not empty sessionScope.utente}">	
		<h1>Bentornato, ${utente.nome} su NovaBiblioteca.</h1>
	</c:if>
</section>

<jsp:include page="/fragments/footer.jsp"/>
</body>
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">

<head>
    <meta charset="UTF-8">
    <title>NovaBiblioteca – Ora anche online!</title>    
    
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    
	<jsp:include page="/fragments/head.jsp"/>
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>

<section id="benvenuto" class="contenitore text-center">
	<!-- non sei loggato => benvenuto! -->
	<c:if test="${empty sessionScope.utente}">	
		<h1>Benvenuto su NovaBiblioteca</h1>
	<!-- sei loggato => bentornato! -->
	</c:if>
	<c:if test="${not empty sessionScope.utente}">	
		<h1>Bentornato su NovaBiblioteca</h1>
	</c:if>
	<p>Esplora comodamente il nostro catalogo online, scopri i libri disponibili e trova la tua prossima lettura.<br>
	Effettuando la <a href="${pageContext.request.contextPath}/registerInfo">registrazione</a> potrai anche prenotare i libri di tuo interesse in modo semplice e veloce.</p>
</section>

<section id="ultimiArrivi">
	<h2>I libri più recenti:</h2>
	<c:forEach var="e" items="${nuoviArrivi}" varStatus="stato">
	<a href="${pageContext.request.contextPath}/edizione?isbn=${e.isbn}">
		${e.titolo} - 
		<c:forEach var="a" items="${e.autore}" varStatus="stato">
	    	<c:out value="${a}"/>${stato.last ? '' : ', '}
	   	</c:forEach> (${e.editore})
    </a><br>
	</c:forEach>
</section>

<section id="random">
	<h2>Alcune delle nostre edizioni:</h2>
	<c:forEach var="e" items="${listaRandom}" varStatus="stato">
	<a href="${pageContext.request.contextPath}/edizione?isbn=${e.isbn}">
		${e.titolo} - 
		<c:forEach var="a" items="${e.autore}" varStatus="stato">
	    	<c:out value="${a}"/>${stato.last ? '' : ', '}
	   	</c:forEach> (${e.editore})
    </a><br>
	</c:forEach>
</section>

<section id="categorie">
	<h2>Esplora le categorie:</h2>
	<ul>
        <c:forEach var="cat" items="${listaCategorie}">
            <li>
                <a href="${pageContext.request.contextPath}/catalog?categoria=${cat}">
                    <c:out value="${cat}"/>
                </a>
            </li>
        </c:forEach>
    </ul>
</section>
<jsp:include page="/fragments/footer.jsp"/>
</body>
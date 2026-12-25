<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Amministrazione NovaBiblioteca</title>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>
	
	<!-- MENU -->
	<nav class="MenuGestione">
		<ul>
			<li class="selettore"><a href="${pageContext.request.contextPath}/admin/GestioneAccount">Gestione Lettori</a></li>
			<li class="selettore"><a href="${pageContext.request.contextPath}/admin/GestioneCatalogo">Gestione Catalogo</a></li>
	        <li class="selettore"><a href="${pageContext.request.contextPath}/admin/GestionePrenotazione">Gestione Prenotazioni</a></li>
	        <li class="selettore"><a href="${pageContext.request.contextPath}/admin/GestionePrestiti">Gestione Prestiti</a></li>
	        <li class="selettore"><a href="${pageContext.request.contextPath}/admin/GestioneRestituzioni">Gestione Restituzioni</a></li>
	        <li class="selettore"><a href="${pageContext.request.contextPath}/admin/GestioneSospensioni">Gestione Sospensioni</a></li>
        </ul>
    </nav>
    
    <!-- CONTENUTO DINAMICO 
    la pagina cambia in base a ciò che il Bibliotecario sceglie dal menu -->
    <main class="contenitore">
        <c:if test="${not empty contenuto}">
            <jsp:include page="${contenuto}"/>
        </c:if>
    </main>
<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
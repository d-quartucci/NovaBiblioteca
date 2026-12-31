<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Catalogo bibliotecario</title>
	<jsp:include page="/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>
	

<main class="container flex-grow-1 py-5">
    <div id="profilo-lettore" class="card w-75 mx-auto shadow">
        <h3 class="card-header text-center">
            <i class="bi bi-person"></i> Il mio profilo
        </h3>

		<div class="card m-4">
        <div class="card-body">
            <h5 class="card-title">Informazioni di servizio</h5>
        </div>
        <ul class="list-group list-group-flush text-center">
            <li class="list-group-item">
                <b>E-mail:</b> <c:out value="${account.email}"/>
            </li>
            <li class="list-group-item">
                <b>Stato sospensione:</b>
                <c:choose>
                    <c:when test="${not empty sospensione}">
                        sospeso fino al <b><i><fmt:formatDate value="${sospensione.dataFine}" pattern="dd/MM/yyyy"/></i></b>
                    </c:when>
                    <c:otherwise>non sei sospeso</c:otherwise>
                </c:choose>
            </li>
        </ul>
        </div>


		<div class="card m-4">
        <div class="card-body">
            <h5 class="card-title">Dati personali</h5>
        </div>
        <ul class="list-group list-group-flush text-center">
            <li class="list-group-item">
                <b>Nome:</b> <c:out value="${account.lettoreRegistrato.nome}"/>
            </li>
            <li class="list-group-item">
                <b>Cognome:</b> <c:out value="${account.lettoreRegistrato.cognome}"/>
            </li>
        </ul>
        </div>	
        
        <div class="card-footer fg-3 text-center">
            Questi dati sono visibili solo a te e agli operatori autorizzati
        </div>
    </div>
</main>

<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
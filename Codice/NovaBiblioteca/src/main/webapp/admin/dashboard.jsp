<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Amministrazione NovaBiblioteca</title>
	<jsp:include page="/fragments/head.jsp"/>
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>
	<div id="admin-layout">
	
	<!-- sidebar -->
    <nav id="${empty contenuto ? 'admin-contenuto' : 'admin-sidebar'}" 
    	class="card p-3 shadow"
    >
        <div id="admin-menu" class="d-grid gap-3">
            <a class="btn-solid theme-primary" href="${pageContext.request.contextPath}/admin/gestioneAccount">Gestione Lettori</a>
            <a class="btn-solid theme-primary" href="${pageContext.request.contextPath}/admin/gestioneCatalogo">Gestione Catalogo</a>
            <a class="btn-solid theme-primary" href="${pageContext.request.contextPath}/admin/gestionePrenotazione">Gestione Prenotazioni</a>
            <a class="btn-solid theme-primary" href="${pageContext.request.contextPath}/admin/gestionePrestiti">Gestione Prestiti</a>
            <a class="btn-solid theme-primary" href="${pageContext.request.contextPath}/admin/gestioneRestituzioni">Gestione Restituzioni</a>
            <a class="btn-solid theme-primary" href="${pageContext.request.contextPath}/admin/gestioneSospensioni">Gestione Sospensioni</a>
        </div>
    </nav>

    <!-- CONTENUTO DINAMICO -->
	<c:if test="${not empty contenuto}">
       	<main id="admin-contenuto">
            <jsp:include page="${contenuto}"/>
        </main>	
	</c:if>

</div>
<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
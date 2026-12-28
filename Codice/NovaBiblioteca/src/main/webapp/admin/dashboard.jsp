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
	
	<!-- MENU -->
	<nav class="MenuGestione">
	<div class = "card w-75 mt-5 mx-auto p-4 shadow">
	<div class="d-grid gap-3">
		<a class="btn-solid theme-primary btn-lg"
		 href="${pageContext.request.contextPath}/admin/GestioneAccount">
		 	Gestione Lettori
		 </a>
		<a class="btn-solid theme-primary btn-lg"
		 href="${pageContext.request.contextPath}/admin/GestioneCatalogo">
		 	Gestione Catalogo
		</a>
        <a class="btn-solid theme-primary btn-lg"
         href="${pageContext.request.contextPath}/admin/GestionePrenotazione">
         	Gestione Prenotazioni
       	</a>
        <a class="btn-solid theme-primary btn-lg"
         href="${pageContext.request.contextPath}/admin/GestionePrestiti">
         	Gestione Prestiti
       	</a>
        <a class="btn-solid theme-primary btn-lg"
         href="${pageContext.request.contextPath}/admin/GestioneRestituzioni">
         	Gestione Restituzioni
       	</a>
        <a class="btn-solid theme-primary btn-lg"
         href="${pageContext.request.contextPath}/admin/GestioneSospensioni">
        	Gestione Sospensioni
       	</a>
    </div>
    </div>
    </nav>
    
    <!-- CONTENUTO DINAMICO 
    la pagina cambia in base a ciò che il Bibliotecario sceglie dal menu -->
    <main class="contenitore m-10">
        <c:if test="${not empty contenuto}">
        	
            	<jsp:include page="${contenuto}"/>

        </c:if>
    </main>
<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Errore</title>
	<jsp:include page="/fragments/head.jsp"/>
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>

	<div class="card theme-danger w-75 mx-auto mt-6 mb-6">
	  <div class="card-header">
	  	<i class="bi bi-exclamation-triangle-fill me-2">
         È stato riscontrato un errore!</i>
	  </div>
	  <div class="card-body">
	    <h4 class="card-title">${errorMessage}</h4>
	    <p class="card-text">Riprova più tardi, o contatta un operatore.</p>
	  </div>
	</div>
	
<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
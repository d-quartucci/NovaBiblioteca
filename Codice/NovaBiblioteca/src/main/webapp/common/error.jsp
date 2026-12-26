<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Errore</title>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>

<h1 class="presentazione">C'è stato un errore!</h1>
<section>
<p>${errorMessage}<br>Riprova più tardi, o contatta un operatore.</p>
</section>

<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
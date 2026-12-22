<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<header id="headerPrincipale">
	<div class="logo">
		<h1>NovaBiblioteca</h1>
	</div>

	<nav>
		<ul class="navLinks">
			<li><a href="${pageContext.request.contextPath}/home">Home</a></li>
			<li><a href="${pageContext.request.contextPath}/catalog">Catalogo</a></li>
		</ul>
	</nav>

        <!-- Area utente -->
	<div class="userArea">

		 <!-- Se l'utente non ha fatto il login, mostro le opzioni di login -->
		<c:if test="${empty sessionScope.utente}">
			<a href="${pageContext.request.contextPath}/login">Login</a>
			<a href="${pageContext.request.contextPath}/common/registerInfo.jsp">Registrati</a>
		</c:if>
		
		<!-- Mostro le opzioni sulla base del ruolo di chi ha fatto il login -->
		<c:if test="${sessionScope.utente.ruolo=='Utente'}">
			<a href="${pageContext.request.contextPath}/user/userInfo">Account</a>
			<a href="${pageContext.request.contextPath}/user/orderList">Le mie prenotazioni</a>
		</c:if>
		
		<c:if test="${sessionScope.utente.ruolo=='Operatore'}">
			<a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
		</c:if>
		
		<c:if test="${not empty sessionScope.utente}">
			<a href="${pageContext.request.contextPath}/DoLogoutServlet">Logout</a>
		</c:if>
	</div>
</header>

</html>
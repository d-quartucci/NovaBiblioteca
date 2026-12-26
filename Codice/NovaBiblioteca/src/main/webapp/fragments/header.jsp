<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<nav id="headerPrincipale"
     class="navbar navbar-expand-lg bg-primary"
     data-bs-theme="dark">

    <div class="container-fluid">
		<!-- Cliccare il logo ti porta alla home -->
        <a class="navbar-brand fw-semibold"
           href="${pageContext.request.contextPath}/home">
            📚 NovaBiblioteca
        </a>

        <button class="navbar-toggler" type="button"
                data-bs-toggle="collapse"
                data-bs-target="#navbarNovaBiblioteca"
                aria-controls="navbarNovaBiblioteca"
                aria-expanded="false"
                aria-label="Apri o chiudi il menu">

            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse"
             id="navbarNovaBiblioteca">

			<!-- Home e Catalogo -->
            <ul class="navbar-nav me-auto mb-2 mb-lg-0">

                <li class="nav-item">
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/home">
                        Home
                    </a>
                </li>

                <li class="nav-item">
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/catalog">
                        Catalogo
                    </a>
                </li>

            </ul>

			<!-- Area utente -->
            <div class="navbar-nav ms-lg-auto">
				<!-- Se l'utente non ha fatto il login, mostro le opzioni di login -->
                <c:if test="${empty sessionScope.utente}">
                	<!-- login -->
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/login">
                        Login
                    </a>
                    <!-- registrazione -->
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/registerInfo">
                        Registrati
                    </a>
                </c:if>
                
				<!-- Mostro le opzioni sulla base del ruolo di chi ha fatto il login -->
				<!-- lettore -->
                <c:if test="${sessionScope.ruolo == 'lettore'}">
                	<!-- account -->
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/user/userInfo">
                        Account
                    </a>
					<!-- gestione prenotazioni -->
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/user/listaPrenotazioni">
                        Gestisci prenotazioni
                    </a>
                </c:if>

				<!-- operatore -->
                <c:if test="${sessionScope.ruolo == 'operatore'}">
                	<!-- dashboard -->
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/admin/dashboard">
                        Dashboard
                    </a>
                </c:if>

				<!-- sei loggato => puoi fare il logout -->
                <c:if test="${not empty sessionScope.utente}">
                    <a class="nav-link"
                       href="${pageContext.request.contextPath}/logout">
                        Logout
                    </a>
                </c:if>

            </div>
        </div>
    </div>
</nav>
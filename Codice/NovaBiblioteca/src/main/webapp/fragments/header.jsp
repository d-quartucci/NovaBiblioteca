<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<nav id="headerPrincipale"
     class="navbar lg:navbar-expand bg-primary fg-contrast-primary"
     data-bs-theme="dark">

    <div class="container-fluid">
        <!-- Cliccare il logo ti porta alla home -->
        <a class="navbar-brand fw-semibold"
           href="${pageContext.request.contextPath}/home">
            📚 NovaBiblioteca
        </a>

        <!-- Menu compatto: su schermi piccoli apre il Drawer -->
        <button class="btn-icon navbar-toggler" type="button"
                data-bs-toggle="drawer"
                data-bs-target="#navbarDrawer"
                aria-controls="navbarDrawer"
                aria-expanded="false"
                aria-label="Apri o chiudi il menu">
            <span class="navbar-toggler-icon" aria-hidden="true"></span>
        </button>

        <!-- Navigazione: Drawer su schermi piccoli, inline su schermi larghi -->
        <dialog class="drawer drawer-end" id="navbarDrawer"
                aria-labelledby="navbarDrawerLabel">

            <div class="drawer-header">
                <h5 class="drawer-title" id="navbarDrawerLabel">Navigazione</h5>
                <button type="button" class="btn-close"
                        data-bs-dismiss="drawer"
                        aria-label="Chiudi il menu"></button>
            </div>

            <div class="drawer-body">
                <!-- Home e Catalogo -->
                <ul class="nav navbar-nav me-auto mb-2 lg:mb-0">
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
                <div class="navbar-nav lg:ms-auto">
                    <!-- Utente non autenticato -->
                    <c:if test="${empty sessionScope.utente}">
                        <a class="nav-link"
                           href="${pageContext.request.contextPath}/login">
                            Login
                        </a>
                        <a class="nav-link"
                           href="${pageContext.request.contextPath}/registerInfo">
                            Registrati
                        </a>
                    </c:if>

                    <!-- Lettore -->
                    <c:if test="${sessionScope.ruolo == 'lettore'}">
                        <a class="nav-link"
                           href="${pageContext.request.contextPath}/user/infoAccount?id=${utente.idAccount}">
                            Account
                        </a>
                        <a class="nav-link"
                           href="${pageContext.request.contextPath}/user/listaPrenotazioni">
                            Gestisci prenotazioni
                        </a>
                    </c:if>

                    <!-- Operatore -->
                    <c:if test="${sessionScope.ruolo == 'operatore'}">
                        <a class="nav-link"
                           href="${pageContext.request.contextPath}/admin/dashboard">
                            Dashboard
                        </a>
                    </c:if>

                    <!-- Logout -->
                    <c:if test="${not empty sessionScope.utente}">
                        <a class="nav-link"
                           href="${pageContext.request.contextPath}/logout">
                            Logout
                        </a>
                    </c:if>
                </div>
            </div>
        </dialog>
    </div>
</nav>

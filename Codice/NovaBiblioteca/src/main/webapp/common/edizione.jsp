
<%@ page contentType="text/html; charset=UTF-8" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="it">

<head>
    <meta charset="UTF-8">
    <title><c:out value="${edizione.titolo}"/> – NovaBiblioteca</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <jsp:include page="/fragments/head.jsp"/>
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>
<main class="container py-5">

    <div class="row justify-content-center">
        <div class="col-12 lg:col-10">

            <!-- SCHEDA EDIZIONE -->
            <section id="presentazione" class="card shadow-sm mb-4">

                <div class="card-body p-4">

                    <!-- Titolo e autori -->
                    <header class="mb-4">

                        <p class="text-body-secondary small fw-semibold text-uppercase mb-2">
                            Dettaglio edizione
                        </p>

                        <h1 class="display-6 fw-bold mb-3">
                            <c:out value="${edizione.titolo}"/>
                        </h1>

                        <p class="lead text-body-secondary mb-0">

                            <c:forEach var="a" items="${edizione.autore}" varStatus="stato">
                                <c:out value="${a}"/>${stato.last ? '' : ', '}
                            </c:forEach>

                        </p>

                    </header>

                    <hr class="mb-4">

                    <!-- Informazioni bibliografiche -->
                    <h2 class="h5 mb-3">Informazioni sull'edizione</h2>

                    <div class="row g-3">

                        <!-- ISBN -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    ISBN
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:out value="${edizione.isbn}"/>
                                </p>
                            </div>
                        </div>

                        <!-- Editore -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    Editore
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:out value="${edizione.editore}"/>
                                </p>
                            </div>
                        </div>

                        <!-- Data pubblicazione -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    Data di pubblicazione
                                </p>
                                <p class="fw-semibold mb-0">
                                    <fmt:formatDate
                                        value="${edizione.dataPubblicazione}"
                                        pattern="dd/MM/yyyy"/>
                                </p>
                            </div>
                        </div>

                        <!-- Lingua -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    Lingua
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:out value="${edizione.lingua}"/>
                                </p>
                            </div>
                        </div>

                        <!-- Categorie -->
                        <div class="col-12">
                            <div class="border rounded-3 p-3">
                                <p class="small text-body-secondary mb-1">
                                    Categorie
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:forEach var="c"
                                               items="${edizione.categoria}"
                                               varStatus="stato">
                                        <c:out value="${c}"/>${stato.last ? '' : ', '}
                                    </c:forEach>
                                </p>
                            </div>
                        </div>

                    </div>

                </div>
            </section>


            <!-- PRENOTAZIONE PER LETTORI -->
            <c:if test="${sessionScope.ruolo == 'lettore'}">

                <section id="prenotazione" class="card shadow-sm">

                    <div class="card-body p-4">

                        <div class="row g-3 align-items-center">

                            <div class="col-12 md:col-8">

                                <h2 class="h4 fw-bold mb-2">
								Prenota una copia di questa edizione
                                </h2>

                                <p class="text-body-secondary mb-0">
                                    direttamente online.
                                </p>

                            </div>

                            <div class="col-12 md:col-4">

                                <form
                                    action="${pageContext.request.contextPath}/user/prenota"
                                    method="POST">

                                    <input type="hidden"
                                           name="isbn"
                                           value="${edizione.isbn}">

                                    <div class="d-grid">

                                        <button type="submit"
                                                class="btn-solid theme-secondary">
                                            Prenota una copia!
                                        </button>

                                    </div>

                                </form>

                            </div>

                        </div>

                    </div>

                </section>

            </c:if>
            <c:if test="${not empty log}">
    			<div class="alert alert-info text-center mt-4 mb-4" role="alert">
					 <i class="bi bi-info-circle me-2"></i><c:out value="${log}"/>
    			</div>
			</c:if>


            <!-- INVITO AL LOGIN -->
            <c:if test="${empty sessionScope.utente}">

                <section id="prenotazione" class="alert alert-info mt-4">
                    <p class="mb-0">
                    <b>Vuoi prenotare questa edizione?</b>
                        <a class="alert-link"
                           href="${pageContext.request.contextPath}/login">
                            Accedi
                        </a>
                        al tuo account NovaBiblioteca per poter prenotare
                        una copia online!
                    </p>

                </section>

            </c:if>

        </div>
    </div>

</main>

<jsp:include page="/fragments/footer.jsp"/>

</body>
</html>

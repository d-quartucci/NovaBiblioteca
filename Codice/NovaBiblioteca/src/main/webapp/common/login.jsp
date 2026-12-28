<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Accedi – NovaBiblioteca</title>

    <jsp:include page="/fragments/head.jsp"/>
</head>

<body>

<jsp:include page="/fragments/header.jsp"/>

<main id="sezioneLogin" class="container py-5">

    <div class="row justify-content-center">

        <div class="col-12 sm:col-10 md:col-7 lg:col-5 xl:col-4">

            <!-- Heading -->
            <h1 class="text-center mb-4">Accedi!</h1>

            <!-- Messaggio di errore -->
            <c:if test="${not empty errorLogin}">
                <div class="alert theme-danger" role="alert">
                    <p>${errorLogin}</p>
                    <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
                </div>
            </c:if>

            <!-- Card login -->
            <div class="card shadow-sm">
                <div class="card-body p-4">

                    <form id="loginForm"
                          name="loginForm"
                          method="POST"
                          action="${pageContext.request.contextPath}/DoLoginServlet"
                          onsubmit="return validateLogin()">

                        <!-- Email -->
                        <div class="mb-3">

                            <label for="email" class="form-label">
                                Email
                            </label>

                            <div class="form-control form-adorn form-adorn-end">
                                <span class="form-adorn-icon" aria-hidden="true">
                                    <i class="bi bi-envelope"></i>
                                </span>

                                <input
                                    type="email"
                                    id="email"
                                    name="email"
                                    class="form-ghost"
                                    placeholder="nome@esempio.it"
                                    autocomplete="email"
                                    required
                                >
                            </div>

                        </div>

                        <!-- Password -->
                        <div class="mb-4">

                            <label for="password" class="form-label">
                                Password
                            </label>

                            <input
                                type="password"
                                id="password"
                                name="password"
                                class="form-control"
                                placeholder="Inserisci la password"
                                autocomplete="current-password"
                                required
                            >

                        </div>

                        <!-- Pulsante accedi -->
                        <button type="submit"
                                id="submit"
                                class="btn btn-primary w-100">
                            Accedi
                        </button>

                    </form>

                </div>
            </div>

            <!-- Registrazione -->
            <p class="text-center mt-4">
                Non sei ancora registrato?
                <a href="${pageContext.request.contextPath}/registerInfo">
                    Scopri come registrarti!
                </a>
            </p>

        </div>

    </div>

</main>

<jsp:include page="/fragments/footer.jsp"/>

</body>
</html>
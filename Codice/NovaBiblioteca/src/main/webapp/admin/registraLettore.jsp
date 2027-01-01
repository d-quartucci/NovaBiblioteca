<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="card mx-auto my-4 shadow" style="max-width: 650px;">

    <div class="card-header text-center py-3">
        <h3 class="mb-0">Registra lettore</h3>
    </div>

    <div class="card-body p-4">

        <%-- PASSWORD TEMPORANEA --%>
        <c:if test="${not empty passwordTemporanea}">

            <div class="alert alert-success text-center
                        d-flex flex-column align-items-center gap-3"
                 role="alert">

                <h5 class="alert-heading mb-0">
                    Registrazione completata!
                </h5>

                <div class="card p-4 shadow-sm w-100">

                    <p class="mb-2">Password temporanea:</p>

                    <h4 class="mb-0">
                        <code>
                            <c:out value="${passwordTemporanea}"/>
                        </code>
                    </h4>

                </div>

                <hr class="w-100">

                <p class="mb-0">
                    Comunicala al lettore:
                    non verrà mostrata nuovamente.
                </p>

            </div>

            <div class="d-flex justify-content-center mt-3">

                <a href="${pageContext.request.contextPath}/admin/gestioneAccount"
                   class="btn btn-solid theme-success">

                    <i class="bi bi-check-lg"></i>
                    Conferma

                </a>

            </div>

        </c:if>


        <%-- FORM DI REGISTRAZIONE --%>
        <c:if test="${empty passwordTemporanea}">

            <p class="text-center text-body-secondary mb-4">

                Stai registrando il lettore

                <strong>
                    <c:out value="${codiceFiscale}"/>
                </strong>

            </p>

            <form id="registerForm"
                  name="registerForm"
                  method="POST"
                  action="${pageContext.request.contextPath}/admin/registraLettore">

                <%-- CODICE FISCALE --%>
                <div class="mb-3">

                    <label for="codiceFiscale" class="form-label">
                        Codice fiscale
                    </label>

                    <input type="text"
                           name="codiceFiscale"
                           id="codiceFiscale"
                           class="form-control"
                           value="<c:out value='${codiceFiscale}'/>"
                           readonly
                           required>

                </div>

                <hr class="my-4">


                <%-- CREDENZIALI --%>
                <h5 class="mb-3">
                    Credenziali di accesso
                </h5>

                <div class="mb-3">

                    <label for="email" class="form-label">
                        Email
                    </label>

                    <input type="email"
                           name="email"
                           id="email"
                           class="form-control"
                           value="<c:out value='${email}'/>"
                           required>

                </div>

                <hr class="my-4">


                <%-- INFORMAZIONI PERSONALI --%>
                <h5 class="mb-3">
                    Informazioni personali
                </h5>

                <div class="mb-3">

                    <label for="nome" class="form-label">
                        Nome
                    </label>

                    <input type="text"
                           name="nome"
                           id="nome"
                           class="form-control"
                           value="<c:out value='${nome}'/>"
                           required>

                </div>

                <div class="mb-4">

                    <label for="cognome" class="form-label">
                        Cognome
                    </label>

                    <input type="text"
                           name="cognome"
                           id="cognome"
                           class="form-control"
                           value="<c:out value='${cognome}'/>"
                           required>

                </div>


                <%-- CONSENSO --%>
                <div class="form-check mb-4">

                    <input class="form-check-input"
                           name="consenso"
                           id="consenso"
                           type="checkbox"
                           value="true"
                           <c:if test="${consenso}">checked</c:if>
                           required>

                    <label class="form-check-label" for="consenso">
                        Il lettore acconsente al trattamento
                        dei dati personali.
                    </label>

                </div>


                <%-- PULSANTI --%>
                <div class="d-flex justify-content-center gap-2 flex-wrap">

                    <button type="submit"
                            id="submitRegistrazione"
                            class="btn btn-solid theme-success">

                        <i class="bi bi-check-lg"></i>
                        Registra

                    </button>

                    <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}"
                       class="btn btn-solid theme-danger">

                        <i class="bi bi-x-lg"></i>
                        Annulla

                    </a>

                </div>

            </form>

        </c:if>


        <%-- MESSAGGI --%>
        <c:if test="${not empty log}">

            <div class="alert alert-danger text-center mt-4 mb-0"
                 role="alert">

                <i class="bi bi-exclamation-circle"></i>

                <c:out value="${log}"/>

            </div>

        </c:if>

    </div>

</div>
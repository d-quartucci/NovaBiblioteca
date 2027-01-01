<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="card mx-auto my-4 shadow" style="max-width: 650px;">

    <div class="card-header text-center py-3">
        <h3 class="mb-0">
            <c:choose>
                <c:when test="${not empty passwordTemporanea}">
                    Reset della password completato
                </c:when>
                <c:otherwise>
                    Modifica lettore
                </c:otherwise>
            </c:choose>
        </h3>
    </div>

    <div class="card-body p-4">

        <%-- PASSWORD TEMPORANEA --%>
        <c:if test="${not empty passwordTemporanea}">

			<div class="alert alert-success text-center d-flex flex-column align-items-center gap-3"
			     role="alert">
			
			    <h5 class="alert-heading mb-0">Nuova password generata!</h5>
			
			    <div class="card p-4">
			        <p class="mb-2">Password temporanea:</p>
			        <h4 class="mb-0">
			            <code><c:out value="${passwordTemporanea}"/></code>
			        </h4>
			    </div>
			
			    <hr class="w-100">

			    <p class="mb-0">
			        Comunicala al lettore: non verrà mostrata nuovamente.
			    </p>
			</div>
			
			<div class="d-flex justify-content-center mt-3">

                <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}"
                   class="btn btn-solid theme-success">

                    <i class="bi bi-check-lg"></i>
                    Conferma

                </a>

            </div>

        </c:if>


        <%-- MODIFICA ACCOUNT --%>
        <c:if test="${empty passwordTemporanea}">

            <p class="text-center text-body-secondary mb-4">
                Stai modificando il lettore
                <strong><c:out value="${codiceFiscale}"/></strong>
            </p>

            <form id="modifyForm" name="modifyForm" method="POST"
                  action="${pageContext.request.contextPath}/admin/modificaLettore">

                <input type="hidden" name="tipo" value="modifica">

                <%-- CODICE FISCALE --%>
                <div class="mb-3">
                    <label for="codiceFiscale" class="form-label">
                        Codice Fiscale
                    </label>

                    <input type="text"
                           name="codiceFiscale"
                           id="codiceFiscale"
                           class="form-control"
                           value="${codiceFiscale}"
                           readonly>
                </div>

                <hr class="my-4">

                <%-- CREDENZIALI --%>
                <h5 class="mb-3">Credenziali di accesso</h5>

                <div class="mb-3">
                    <label for="email" class="form-label">Email</label>

                    <input name="email"
                           id="email"
                           type="email"
                           class="form-control"
                           value="${account.email}"
                           required>
                </div>

                <hr class="my-4">

                <%-- INFORMAZIONI --%>
                <h5 class="mb-3">Informazioni personali</h5>

                <div class="mb-3">
                    <label for="nome" class="form-label">Nome</label>

                    <input name="nome"
                           id="nome"
                           type="text"
                           class="form-control"
                           value="${account.lettoreRegistrato.nome}"
                           required>
                </div>

                <div class="mb-4">
                    <label for="cognome" class="form-label">Cognome</label>

                    <input name="cognome"
                           id="cognome"
                           type="text"
                           class="form-control"
                           value="${account.lettoreRegistrato.cognome}"
                           required>
                </div>

                <%-- PULSANTI --%>
                <div class="d-flex justify-content-center gap-2 flex-wrap">

                    <button type="submit" id="submitModifica"
                            class="btn btn-solid theme-success">
                        <i class="bi bi-check-lg"></i> Salva modifiche
                    </button>

                    <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}"
                       class="btn btn-solid theme-danger">
                        Annulla
                    </a>

                </div>

            </form>

            <hr class="my-4">

            <%-- RESET PASSWORD --%>
            <div class="text-center">

                <p class="text-body-secondary mb-3">
                    Vuoi generare una nuova password temporanea per questo lettore?
                </p>

                <form id="resetPassword" name="resetPassword" method="POST"
                      action="${pageContext.request.contextPath}/admin/modificaLettore">

                    <input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
                    <input type="hidden" name="tipo" value="resetPassword">

                    <button type="submit" id="submitReset"
                            class="btn btn-outline-danger">
                        <i class="bi bi-key"></i> Reset password
                    </button>

                </form>

            </div>

        </c:if>

        <%-- MESSAGGI --%>
        <c:if test="${not empty log}">
            <div class="alert alert-info text-center mt-4 mb-0" role="alert">
                <c:out value="${log}"/>
            </div>
        </c:if>

    </div>
</div>
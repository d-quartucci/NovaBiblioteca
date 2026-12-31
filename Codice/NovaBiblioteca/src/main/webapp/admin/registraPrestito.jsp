<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section id="log">
    <c:if test="${not empty log}">
        <div class="alert theme-danger mb-6" role="alert">
            <p class="mb-0">${log}</p>
            <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </c:if>
</section>

<section id="sezioneRegister">
    <div class="card mx-auto p-4 shadow">

        <form action="${pageContext.request.contextPath}/admin/registraPrestito"
              method="POST">
			<!-- SERVE A RICORDARE IL TIPO DI PRESTITO (PER COPIA DISPONIBILE O DA PRENOTAZIONE) -->
			<input type="hidden" name="tipo" value="${tipo}">
			
            <fieldset>

				<!-- SEZIONE ALTA CODICE FISCALE E ID COPIA AFFIANCATE -->
                <div class="row g-3">
                <!-- CODICE FISCALE -->
    				<div class="col-6">
                        <div class="form-field">
                            <label class="form-label" for="codiceFiscale">
                                <i class="bi bi-person"></i>
                                Codice Fiscale
                            </label>

                            <input type="text"
                                   class="form-control"
                                   id="codiceFiscale"
                                   name="codiceFiscale"
                                   value="${codiceFiscale}"
                                   placeholder="Codice Fiscale"
                                   ${tipo eq 'riservata' ? 'readonly' : 'required'}
                                   pattern="[A-Z]{6}[0-9]{2}[A-Z][0-9]{2}[A-Z][0-9]{3}[A-Z]">
                        </div>
                    </div>

                    <!-- ID COPIA -->
					 <div class="col-6">
                        <div class="form-field">
                            <label class="form-label" for="idCopia">
                                <i class="bi bi-book"></i>
                                ID Copia
                            </label>

                            <input type="text"
                                   class="form-control"
                                   id="idCopia"
                                   name="idCopia"
                                   value="${idCopia}"
                                   placeholder="ID Copia"
                                   readonly
								   required>
                        </div>
                    </div>

                    <!-- DATA RESTITUZIONE -->
                    <div class="col-12">
                        <section class="dataFine">
                            <div class="form-field">
                                <label for="dataFine" class="form-label">
                                    <i class="bi bi-calendar-week"></i>
                                    Da restituire entro
                                </label>

                                <div class="form-control form-adorn">
                                    <input type="text"
                                           name="dataFine"
                                           class="form-ghost"
                                           id="dataFine"
                                           data-bs-locale="en-US"
                                           data-bs-toggle="datepicker"
                                           data-bs-toggle-element="#datepickerButton"
                                           data-bs-show-on-focus="false"
                                           autocomplete="off"
                                           placeholder="MM/DD/YYYY"
                                           required>

                                    <button type="button"
                                            class="btn-icon"
                                            id="datepickerButton"
                                            aria-label="Scegli data di restituzione">
                                        <i class="bi bi-calendar-week" aria-hidden="true"></i>
                                    </button>
                                </div>
                            </div>
                        </section>
                    </div>

                </div>

                <!-- PULSANTI CONFERMA/ANNULLA -->
                <div class="d-flex justify-content-center gap-3 mt-4">

                    <button type="submit" class="conferma btn btn-solid theme-success">
                        <i class="bi bi-check-lg"></i>
                        Conferma
                    </button>

                    <c:choose>
                        <c:when test="${not empty codiceFiscale}">
                            <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}"
                               class="btn btn-solid theme-danger">
                                <i class="bi bi-x-lg"></i>
                                Annulla
                            </a>
                        </c:when>

                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/admin/dashboard"
                               class="btn btn-solid theme-danger">
                                <i class="bi bi-x-lg"></i>
                                Annulla
                            </a>
                        </c:otherwise>
                    </c:choose>

                </div>

            </fieldset>

        </form>

    </div>
</section>

<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

	<section class= "contenitore" id="filtri">
		<h1 >Prenotazioni</h1> <!-- heading -->
					
	    		<form id="formFiltriAdmin" name="formFiltriAdmin"
				      class="d-flex flex-wrap align-items-center gap-2"
				      action="${pageContext.request.contextPath}/admin/gestionePrenotazione" method="POST">
				
				    <span id="dataLabel">Prenotato il:</span>
				   
				    <input type="hidden" id="data" name="data" value="${defaultIn}">
				
				    <button type="button" class="btn-solid theme-primary justify-content-start"
				            id="datepickerData" aria-labelledby="dataLabel dataValue"
				            data-bs-toggle="datepicker" data-bs-locale="it-IT"
				            data-bs-selected-dates='[<c:if test="${not empty defaultIn}">"${defaultIn}"</c:if>]'>
				        <i class="bi bi-calendar-week" aria-hidden="true"></i>
				        <span id="dataValue" data-bs-datepicker-display>Scegli una data…</span>
				    </button>
				
				    <button type="submit" class="btn-solid theme-primary">Filtra</button>
				</form>
				
			<!-- necessario per far funzionare il date :( -->
			<script>
			    document.getElementById('datepickerData')
			        .addEventListener('change.bs.datepicker', e => {
			            document.getElementById('data').value = e.dates[0] ?? '';
			        });
			</script>
			
    </section>
    
		<!-- risultati ricerca -->
	<section id="risultati" class="container py-4">
    <c:if test="${not empty listaPrenotazioni}">
        <div class="d-grid gap-3"> <!-- contenitore -->
            <!-- Stampa ogni edizione -->
            <c:forEach var="p" items="${listaPrenotazioni}"> <!-- inizio for each -->
                <article class="card shadow-sm position-relative"> <!-- Un <article> è definito come un frammento indipendente e autonomo di contenuto -->
                    <div class="card-body"> <!-- div con card per farlo esteticamente distinguibile -->
                        <!-- CodiceFiscale del lettore-->
                        <h3 class="h4 card-title mb-3">
                            <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${p.prenotante.codiceFiscale}"
                               class="stretched-link link-body-emphasis text-decoration-none">
                                <c:out value="${p.prenotante.codiceFiscale}"/>
                            </a>
                        </h3>

                        <!-- Copia -->
                        <p class="mb-0 text-body-secondary">
                            <span class="fw-semibold">Copia (ID: <c:out value="${p.copiaPrenotata.idCopia}"/>):</span>
                            <c:out value="${p.copiaPrenotata.edizione.titolo}"/>
                        </p>

                        <!-- DataInizio -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Data Inizio:</span>
                            <fmt:formatDate value="${p.dataInizio}" pattern="dd/MM/yyyy"/>
                        </p>

						<!-- DataFine -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Data Fine:</span>
                            <fmt:formatDate value="${p.dataFine}" pattern="dd/MM/yyyy"/>
                        </p>
                                                
                    </div>
                </article>
            </c:forEach> <!-- fine for each -->
        </div>
    </c:if>

    <!-- Nessun risultato -->
    <c:if test="${empty listaPrenotazioni}">
        <div class="alert alert-info text-center" role="status">
            <div class="alert alert-info text-center" role="status">
            <p class="mb-0">
            <b>Nessun risultato trovato.</b> 
                Non è stato trovato alcun risultato.
                Prova a modificare i filtri di ricerca.
            </p>
        </div>
        </div>

    </c:if>
	</section>	
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

	<section class= "contenitore" id="filtri">
		<h1 >Prestiti</h1> <!-- heading -->
    		<form id= "formFiltriAdmin"name= "formFiltriAdmin" action="${pageContext.request.contextPath}/admin/gestionePrestiti" method="POST">
    			<label for = "dataFrom">Prestito avvenuto il:</label>
    			<input type= "date" id= "data" name = "data" value="${defaultIn}">
    			
    			<button type="submit" class= "bottoneFiltro">Filtra</button>
    		</form>
    </section>
		<!-- risultati ricerca -->
	<section id="risultati" class="container py-4">
    <c:if test="${not empty listaPrestiti}">
        <div class="d-grid gap-3"> <!-- contenitore -->
            <!-- Stampa ogni edizione -->
            <c:forEach var="p" items="${listaPrestiti}"> <!-- inizio for each -->
                <article class="card shadow-sm position-relative"> <!-- Un <article> è definito come un frammento indipendente e autonomo di contenuto -->
                    <div class="card-body"> <!-- div con card per farlo esteticamente distinguibile -->
                        <!-- CodiceFiscale del lettore-->
                        <h3 class="h4 card-title mb-3">
                            <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${p.lettore.codiceFiscale}"
                               class="stretched-link link-body-emphasis text-decoration-none">
                                <c:out value="${p.lettore.codiceFiscale}"/>
                            </a>
                        </h3>
                        
                        <!-- Copia -->
                        <p class="mb-0 text-body-secondary">
                            <span class="fw-semibold">Copia:</span>
                            <c:out value="${p.copia.edizione.titolo}"/>
                        </p>

                        <!-- DataInizio -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Data Inizio:</span>
                            <c:out value="${p.dataInizio}"/>
                        </p>

						<!-- DataScadenza -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Data Scadenza:</span>
                            <c:out value="${p.dataScadenza}"/>
                        </p>

						<!-- Attivo -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Stato:</span>
                            <c:if test="${p.attiva}">
                            	<c:out value="ATTIVO"/>
                        	</c:if>
                        	<c:if test="${not p.attiva}">
                            	<c:out value="CHIUSO il: ${p.restituzione.dataRestituzione}"/><br>
                        	</c:if>
                        </p>
                    </div>
                </article>
            </c:forEach> <!-- fine for each -->
        </div>
    </c:if>

    <!-- Nessun risultato -->
    <c:if test="${empty listaPrestiti}">
        <div class="alert alert-info text-center" role="status">
            <h3 id="nessunRisultato" class="h5 alert-heading">
                Nessun risultato trovato
            </h3>
            <p class="mb-0">
                Non è stato trovato alcun risultato.
                Prova a modificare i filtri di ricerca.
            </p>
        </div>

    </c:if>
	</section>	
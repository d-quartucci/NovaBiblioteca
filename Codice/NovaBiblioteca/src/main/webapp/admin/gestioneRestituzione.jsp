<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

	<section class= "contenitore" id="filtri">
		<h1 >Restituzioni</h1> <!-- heading -->
    		<form id= "formFiltriAdmin"name= "formFiltriAdmin" action="${pageContext.request.contextPath}/admin/gestioneRestituzione" method="POST">
    			<label for = "dataFrom">Restituzione avvenuta il:</label>
    			<input type= "date" id= "data" name = "data" value="${defaultIn}">
    			
    			<button type="submit" class= "bottoneFiltro">Filtra</button>
    		</form>
    </section>
		<!-- risultati ricerca -->
	<section id="risultati" class="container py-4">
    <c:if test="${not empty listaRestituzioni}">
        <div class="d-grid gap-3"> <!-- contenitore -->
            <!-- Stampa ogni edizione -->
            <c:forEach var="r" items="${listaRestituzioni}"> <!-- inizio for each -->
                <article class="card shadow-sm position-relative"> <!-- Un <article> è definito come un frammento indipendente e autonomo di contenuto -->
                    <div class="card-body"> <!-- div con card per farlo esteticamente distinguibile -->
                        <!-- CodiceFiscale del lettore-->
                        <h3 class="h4 card-title mb-3">
                            <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${r.prestito.lettore.codiceFiscale}"
                               class="stretched-link link-body-emphasis text-decoration-none">
                                <c:out value="${r.prestito.lettore.codiceFiscale}"/>
                            </a>
                        </h3>
                        
                        <!-- Copia -->
                        <p class="mb-0 text-body-secondary">
                            <span class="fw-semibold">Copia:</span>
                            <c:out value="${r.prestito.copia.edizione.titolo}"/>
                        </p>

						<!-- DataRestituzione -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Data Restituzione:</span>
                            <c:out value="${r.dataRestituzione}"/>
                        </p>

						<!-- Ridardo -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Giorni Ritardo:</span>
                            	<c:out value="${r.giorniRitardoRestituzione}"/>
                        </p>
                    </div>
                </article>
            </c:forEach> <!-- fine for each -->
        </div>
    </c:if>

    <!-- Nessun risultato -->
    <c:if test="${empty listaRestituzioni}">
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

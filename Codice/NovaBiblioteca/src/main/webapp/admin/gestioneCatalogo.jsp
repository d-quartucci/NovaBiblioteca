<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!-- Titolo catalogo -->
	<div class="container pt-5 pb-3">
	    <h1 class="display-6 fw-bold text-center">
	        Gestione Catalogo
	    </h1>
	</div>
	
	<!-- Filtri catalogo -->
	<section id="sezioneFiltriCatalogo" class="container pb-5">
	
	    <div class="row justify-content-center">
	        <div class="col-12 md:col-10 lg:col-8">
	
	            <div class="card shadow-sm">
	
	                <div class="card-header py-3">
	                    <h2 class="h5 mb-0">
	                        Filtra la ricerca
	                    </h2>
	                </div>
	
	                <div class="card-body p-4">
	
	                    <form name="formFiltri"
	                          action="${pageContext.request.contextPath}/admin/GestioneCatalogo"
	                          method="GET"
	                          class="row g-3">
	
	                        <!-- ISBN -->
	                        <div class="col-12 md:col-6">
	                            <label for="barraISBN" class="form-label">
	                                ISBN
	                            </label>
	                            <input type="text"
	                                   class="form-control"
	                                   id="barraISBN"
	                                   name="barraISBN"
	                                   placeholder="Ricerca..."
	                                   value="${param.barraISBN}">
	                        </div>
	
	                        <!-- Titolo -->
	                        <div class="col-12 md:col-6">
	                            <label for="barraTitolo" class="form-label">
	                                Titolo
	                            </label>
	                            <input type="text"
	                                   class="form-control"
	                                   id="barraTitolo"
	                                   name="barraTitolo"
	                                   placeholder="Ricerca..."
	                                   value="${param.barraTitolo}">
	                        </div>
	
	                        <!-- Autore -->
	                        <div class="col-12 md:col-6">
	                            <label for="barraAutore" class="form-label">
	                                Autore
	                            </label>
	                            <input type="text"
	                                   class="form-control"
	                                   id="barraAutore"
	                                   name="barraAutore"
	                                   placeholder="Ricerca..."
	                                   value="${param.barraAutore}">
	                        </div>
	
	                        <!-- Editore -->
	                        <div class="col-12 md:col-6">
	                            <label for="barraEditore" class="form-label">
	                                Editore
	                            </label>
	                            <input type="text"
	                                   class="form-control"
	                                   id="barraEditore"
	                                   name="barraEditore"
	                                   placeholder="Ricerca..."
	                                   value="${param.barraEditore}">
	                        </div>
	
	                        <!-- Categoria -->
	                        <div class="col-12 md:col-6">
	                            <label for="categoria" class="form-label">
	                                Categoria
	                            </label>
	
	                            <select class="form-control"
	                                    id="categoria"
	                                    name="categoria">
	
	                                <option value="Tutte"
	                                    ${empty param.categoria || param.categoria == 'Tutte' ? 'selected' : ''}>
	                                    Tutte
	                                </option>
	
	                                <c:forEach var="c" items="${listaCategorie}">
	                                    <option value="${c.name()}"
	                                        ${param.categoria == c.name() ? 'selected' : ''}>
	                                        ${c.toString()}
	                                    </option>
	                                </c:forEach>
	
	                            </select>
	                        </div>
	
	                        <!-- Lingua -->
	                        <div class="col-12 md:col-6">
	                            <label for="lingua" class="form-label">
	                                Lingua
	                            </label>
	
	                            <select class="form-control"
	                                    id="lingua"
	                                    name="lingua">
	
	                                <option value="Tutte"
	                                    ${empty param.lingua || param.lingua == 'Tutte' ? 'selected' : ''}>
	                                    Tutte
	                                </option>
	
	                                <c:forEach var="l" items="${listaLingue}">
	                                    <option value="${l.name()}"
	                                        ${param.lingua == l.name() ? 'selected' : ''}>
	                                        ${l}
	                                    </option>
	                                </c:forEach>
	
	                            </select>
	                        </div>
	
	                        <!-- Solo disponibili -->
	                        <div class="col-12">
	                            <div class="form-field">
	                                <input type="checkbox"
	                                       class="check"
	                                       id="soloDisponibili"
	                                       name="soloDisponibili"
	                                       value="true"
	                                       ${not empty param.soloDisponibili ? 'checked' : ''}>
	
	                                <label for="soloDisponibili">
	                                    Solo disponibili
	                                </label>
	                            </div>
	                        </div>
	
	                        <!-- Pulsante -->
	                        <div class="col-12 d-flex justify-content-end mt-2">
	                            <button type="submit"
	                                    class="btn-solid theme-primary px-4">
	                                Filtra catalogo
	                            </button>
	                        </div>
	                    </form>
	                    
	                </div>
	            </div>
	        </div>
	    </div>
	</section>
	
	<!-- non ho proprio idea di come fare questa parte esteticamente -->
	<hr>
	<section id="aggiuntaEdizione" class="container">
	    <div class="row justify-content-center">
	        <div class="col-12 md:col-10 lg:col-8 d-flex justify-content-end">
	            <a class="btn-solid theme-success px-4"
	               href="${pageContext.request.contextPath}/admin/aggiungiEdizione">
	                Aggiungi edizione
					<i class="bi bi-plus-lg me-1"></i>
	            </a>
	        </div>
	    </div>
	</section>
	<hr>
	
	<!-- risultati ricerca -->
	<section id="risultati" class="container py-4">
    <c:if test="${not empty listaEdizioni}">
        <h2 class="h3 mb-4">Edizioni trovate:</h2> <!-- heading -->
        <div class="d-grid gap-3"> <!-- contenitore -->
            <!-- Stampa ogni edizione -->
            <c:forEach var="e" items="${listaEdizioni}"> <!-- inizio for each -->
                <article class="card shadow-sm"> <!-- Un <article> è definito come un frammento indipendente e autonomo di contenuto -->
                    <div class="card-body"> <!-- div con card per farlo esteticamente distinguibile -->
                        <!-- Titolo -->
                        <h3 class="h4 card-title mb-3">
                            <a href="${pageContext.request.contextPath}/edizione?isbn=${e.isbn}"
                               class="link-body-emphasis text-decoration-none">
                                <c:out value="${e.titolo}"/>
                            </a>
                        </h3>

                        <!-- Editore -->
                        <p class="mb-2 text-body-secondary">
                            <span class="fw-semibold">Editore:</span>
                            <c:out value="${e.editore}"/>
                        </p>

                        <!-- Autori -->
                        <p class="mb-0 text-body-secondary">
                            <span class="fw-semibold">Autori:</span>

                            <c:forEach var="a" items="${e.autore}" varStatus="stato">
                                <c:out value="${a}"/>${stato.last ? '' : ', '}
                            </c:forEach>
                        </p>
                        
                        <!-- Azioni sull'edizione -->
                        <div class="d-flex justify-content-end gap-2 mt-3">
                            <a class="btn-outline theme-primary"
                               href="${pageContext.request.contextPath}/admin/gestioneCopie?isbn=${e.isbn}">
                                Copie
                            </a>
                            <a class="btn-solid theme-primary"
                               href="${pageContext.request.contextPath}/admin/modificaEdizione?isbn=${e.isbn}">
                                Modifica
                            </a>
                        </div>
                        
                    </div>
                </article>
            </c:forEach> <!-- fine for each -->
        </div>
    </c:if>

    <!-- Nessun risultato -->
    <c:if test="${empty listaEdizioni}">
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

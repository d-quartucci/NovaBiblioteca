<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Catalogo bibliotecario</title>
	<jsp:include page="/fragments/head.jsp"/>
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>
	
	<!-- Titolo catalogo -->
	<div class="container pt-5 pb-3">
	    <h1 class="display-6 fw-bold text-center">
	        Cerca nel nostro catalogo l'edizione che ti interessa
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
	                          action="${pageContext.request.contextPath}/catalog"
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
	
	
	<section id="risultati">
		<c:if test="${not empty listaEdizioni}">
			<c:forEach var="e" items="${listaEdizioni}">
				<div class="informazioniProdotto contenitore">
					<h3><a href="${pageContext.request.contextPath}/edizione?isbn=${e.isbn}">${e.titolo} (${e.editore}) - <c:forEach var="a" items="${e.autore}" varStatus="stato"><c:out value="${a}"/>${stato.last ? '.' : ', '}</c:forEach></a></h3>
				</div>
			</c:forEach>
		</c:if>
		<c:if test="${empty listaEdizioni}">
			<h3 id="nessunRisultato"> Non è stato trovato alcun risultato! </h3>
		</c:if>
	</section>
	
	<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
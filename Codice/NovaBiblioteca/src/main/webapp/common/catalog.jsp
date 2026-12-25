<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Catalogo bibliotecario</title>
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>
	<h1>Cerca nel nostro catalogo l'edizione che ti interessa</h1>
		
	<section id="sezioneFiltriCatalogo" class="contenitore">
		<h2>Filtra tra i prodotti:</h2>
		<form name="formFiltri" action="${pageContext.request.contextPath}/catalog" method="GET">
			<label for="barraISBN">ISBN:</label>
			<input type="text" id="barraISBN" name="barraISBN" placeholder="Ricerca..." value="${param.barraISBN}"><br>
			
			<label for="barraTitolo">Titolo:</label>
			<input type="text" id="barraTitolo" name="barraTitolo" placeholder="Ricerca..." value="${param.barraTitolo}"><br>
			
			<label for="barraAutore">Autore:</label>
			<input type="text" id="barraAutore" name="barraAutore" placeholder="Ricerca..." value="${param.barraAutore}"><br>
			
			<label for="barraEditore">Editore:</label>
			<input type="text" id="barraEditore" name="barraEditore" placeholder="Ricerca..." value="${param.barraEditore}"><br>
			
			<label for="categoria">Categoria:</label>
				<select id="categoria" name="categoria">
    				<option value="Tutte" ${empty param.categoria || param.categoria == 'Tutte' ? 'selected' : ''}>Tutte</option>
    				<c:forEach var="c" items="${listaCategorie}">
        				<option value="${c.name()}" ${param.categoria == c.name() ? 'selected' : ''}>${c.toString()}</option>
   					</c:forEach>
				</select><br>

			<label for="lingua">Lingua:</label>
				<select id="lingua" name="lingua">
    				<option value="Tutte" ${empty param.lingua || param.lingua == 'Tutte' ? 'selected' : ''}>Tutte</option>
    			<c:forEach var="l" items="${listaLingue}">
        			<option value="${l.name()}" ${param.lingua == l.name() ? 'selected' : ''}>${l}</option>
    			</c:forEach>
				</select><br>
			
			<label for="soloDisponibili">Solo disponibili:</label>
				<input type="checkbox" id="soloDisponibili" name="soloDisponibili" value="true" ${not empty param.soloDisponibili ? 'checked' : ''}/>
				
			<button type="submit">Filtra</button>
		</form>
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
<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="it">

<head>
    <meta charset="UTF-8">
    <title><c:out value="${edizione.titolo}"/> – NovaBiblioteca</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <jsp:include page="/fragments/head.jsp"/>
</head>

<body>
<main class="container py-5">

    <div class="row justify-content-center">
        <div class="col-12 lg:col-10">

            <!-- CARD DELLA SCHEDA EDIZIONE -->
            <section id="presentazione" class="card shadow-sm mb-4">

                <div class="card-body p-4">

                    <!-- Titolo e autori -->
                    <header class="mb-4">

                        <p class="text-body-secondary small fw-semibold text-uppercase mb-2">
                            Dettaglio edizione
                        </p>

                        <h1 class="display-6 fw-bold mb-3">
                            <c:out value="${edizione.titolo}"/>
                        </h1>

                        <p class="lead text-body-secondary mb-0">

                            <c:forEach var="a" items="${edizione.autore}" varStatus="stato">
                                <c:out value="${a}"/>${stato.last ? '' : ', '}
                            </c:forEach>

                        </p>

                    </header>

                    <hr class="mb-4">

                    <!-- Informazioni bibliografiche -->
                    <h2 class="h5 mb-3">Informazioni sull'edizione</h2>

                    <div class="row g-3">

                        <!-- ISBN -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    ISBN
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:out value="${edizione.isbn}"/>
                                </p>
                            </div>
                        </div>

                        <!-- Editore -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    Editore
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:out value="${edizione.editore}"/>
                                </p>
                            </div>
                        </div>

                        <!-- Data pubblicazione -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    Data di pubblicazione
                                </p>
                                <p class="fw-semibold mb-0">
                                    <fmt:formatDate
                                        value="${edizione.dataPubblicazione}"
                                        pattern="dd/MM/yyyy"/>
                                </p>
                            </div>
                        </div>

                        <!-- Lingua -->
                        <div class="col-12 sm:col-6">
                            <div class="border rounded-3 p-3 h-100">
                                <p class="small text-body-secondary mb-1">
                                    Lingua
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:out value="${edizione.lingua}"/>
                                </p>
                            </div>
                        </div>

                        <!-- Categorie -->
                        <div class="col-12">
                            <div class="border rounded-3 p-3">
                                <p class="small text-body-secondary mb-1">
                                    Categorie
                                </p>
                                <p class="fw-semibold mb-0">
                                    <c:forEach var="c"
                                               items="${edizione.categoria}"
                                               varStatus="stato">
                                        <c:out value="${c}"/>${stato.last ? '' : ', '}
                                    </c:forEach>
                                </p>
                            </div>
                        </div>

                    </div>
                </div>

               <hr class="mb-4">
                
                 <div class="g-3 d-flex justify-content-center m-3">
                 	<form action="${pageContext.request.contextPath}/admin/gestioneCopie" method="POST">
					<input type="hidden" name="isbn" value="${edizione.isbn}">
					<input type="hidden" name="tipo" value="aggiungiCopia">
					<button type="submit" class="btn-solid theme-success">Aggiungi copia</button>	
				</form>
				<a class="btn-solid theme-primary"
                               href="${pageContext.request.contextPath}/admin/modificaEdizione?isbn=${edizione.isbn}">
                                Modifica
                            </a>
				<!-- NOTA: penso mettere anche qui il tasto di modifica sarebbe comodo ed esteticamente bello -->
                </div>
	                
            </section>


			
			<div id="listaCopie" class="m-6">
				<h2>Lista delle copie attive:</h2>
				<c:if test="${not empty listaCopie}">
					 <!-- Stampa ogni copia -->
					 <c:set var="temi" value="${{'DISPONIBILE':'success', 'RISERVATA':'accent', 'PRESTATA':'info', 'INATTIVA':'danger'}}"/>
					<c:forEach var="c" items="${listaCopie}">
					    <c:set var="statoCopia">${c.stato}</c:set>
					
					    <div class="card mb-6 mt-4 shadow-sm">
					        <h3 class="card-header d-flex flex-row justify-content-between align-items-center">
							    <span>Copia ID: <c:out value="${c.idCopia}"/> - <c:out value="${edizione.titolo}"/></span>
							    <span class="badge badge-outline rounded-pill theme-${temi[statoCopia]} ms-3">${statoCopia}</span>
							</h3>

					        <div class="card-body d-flex justify-content-center align-items-center py-4">
					            <form action="${pageContext.request.contextPath}/admin/gestioneCopie" method="POST">
					                <input type="hidden" name="idCopia" value="${c.idCopia}">
					                <input type="hidden" name="isbn" value="${edizione.isbn}">
					                <input type="hidden" name="tipo" value="eliminaCopia">
					                <button type="submit" class="btn-outline theme-danger">
							            <i class="bi bi-trash3 me-1"></i>
							            Elimina copia
							        </button>
					            </form>
					            <c:if test="${c.stato == 'DISPONIBILE'}">
					            	<form action="${pageContext.request.contextPath}/admin/registraPrestito" method="GET">
					            		<input type="hidden" name="tipo" value="disponibile"> <!-- Serve per rendere NON readonly il campo del CF nel form del prestito -->
						                <input type="hidden" name="idCopia" value="${c.idCopia}">
						                <button type="submit" class="btn-outline theme-accent">
								            Presta copia
								        </button>
					           		</form> 
							    </c:if>  
					        </div>
					    </div>
					</c:forEach>
				</c:if>
				<c:if test="${empty listaCopie}">
					<p> Non esistono copie attive per questa edizione</p>
				</c:if>
			</div>
			
	</div>
		<%-- MESSAGGI --%>
        <c:if test="${not empty log}">
            <div class="alert alert-info text-center mt-4 mb-0" role="alert">
                <c:out value="${log}"/>
            </div>
        </c:if>
    </div>
</main>
</body>
</html>

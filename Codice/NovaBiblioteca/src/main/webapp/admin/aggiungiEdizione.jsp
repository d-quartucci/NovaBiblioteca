<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section class="container py-5" id="sezioneAggiungiEdizione">
    <h1 class="display-6 fw-bold text-center mb-4">Aggiungi edizione</h1>

	<div class="card">
    <h3 class="card-header">Aggiungi edizione</h3>
    <div class="row justify-content-center p-10">
        <div class="col-12 md:col-10 lg:col-8">

            <c:if test="${not empty log}">
                <div id="log" class="alert alert-info text-center" role="alert">
                    <c:out value="${log}"/>
                </div>
            </c:if>

            <form id="edizioneForm" name="edizioneForm" method="POST"
                  action="${pageContext.request.contextPath}/admin/aggiungiEdizione">

                <!-- Informazioni -->
                <div class="card shadow-sm mb-4">
                    <div class="card-header py-3">
                        <h2 class="h5 mb-0">Informazioni</h2>
                    </div>
                    <div class="card-body p-4 row g-3">
                        <div class="col-12">
                            <label for="titolo" class="form-label">Titolo</label>
                            <input type="text" class="form-control" id="titolo" name="titolo"
                                   value="<c:out value='${param.titolo}'/>" required>
                        </div>
                        <div class="col-12 md:col-6">
                            <label for="isbn" class="form-label">ISBN</label>
                            <input type="text" class="form-control" id="isbn" name="isbn"
                                   value="<c:out value='${param.isbn}'/>"
                                   pattern="\d{13}|\d{9}X|\d{10}" required>
                        </div>
                        <div class="col-12 md:col-6">
                            <label for="editore" class="form-label">Editore</label>
                            <input type="text" class="form-control" id="editore" name="editore"
                                   value="<c:out value='${param.editore}'/>" required>
                        </div>
                        <div class="col-12 md:col-6">
                            <label for="lingua" class="form-label">Lingua</label>
                            <select class="form-control" id="lingua" name="lingua" required>
                                <option value="">Scegli...</option>
                                <c:forEach var="l" items="${listaLingue}">
                                    <option value="${l.name()}" ${param.lingua == l.name() ? 'selected' : ''}>${l}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-12 md:col-6">
                            <label for="dataPubblicazione" class="form-label">Data di pubblicazione</label>
                            <input type="date" class="form-control" id="dataPubblicazione" name="dataPubblicazione"
                                   value="<c:out value='${param.dataPubblicazione}'/>" required>
                        </div>
                    </div>
                </div>

                <!-- Autori -->
				<div class="card shadow-sm mb-4">
				    <div class="card-header py-3"><h2 class="h5 mb-0">Autori</h2></div>
				    <div class="card-body p-4">
				        <div id="autori" class="d-grid gap-2">
				            <c:forEach var="a" items="${autori}">
				                <div class="campo d-flex flex-row align-items-center gap-2">
				                    <input type="text" class="form-control flex-grow-1" name="autore" aria-label="Autore"
				                           value="<c:out value='${a}'/>" required>
				                    <button type="button" class="rimuovi btn-outline theme-danger" aria-label="Rimuovi autore">
				                        <i class="bi bi-x-lg"></i>
				                    </button>
				                </div>
				            </c:forEach>
				        </div>
				        <button type="button" class="btn-outline theme-success align-self-start mt-3"
				                onclick="aggiungiCampo('autori')">
				            <i class="bi bi-plus-lg me-1"></i>Aggiungi autore
				        </button>
				    </div>
				</div>
				
				<!-- Categorie -->
				<div class="card shadow-sm mb-4">
				    <div class="card-header py-3"><h2 class="h5 mb-0">Categorie</h2></div>
				    <div class="card-body p-4">
				        <div id="categorie" class="d-grid gap-2">
				            <c:forEach var="scelta" items="${categorie}">
				                <div class="campo d-flex flex-row align-items-center gap-2">
				                    <select class="form-control flex-grow-1" name="categoria" aria-label="Categoria" required>
				                        <option value="">Scegli...</option>
				                        <c:forEach var="c" items="${listaCategorie}">
				                            <option value="${c.name()}" ${scelta == c.name() ? 'selected' : ''}>${c.toString()}</option>
				                        </c:forEach>
				                    </select>
				                    <button type="button" class="rimuovi btn-outline theme-danger" aria-label="Rimuovi categoria">
				                        <i class="bi bi-x-lg"></i>
				                    </button>
				                </div>
				            </c:forEach>
				        </div>
				        <button type="button" class="btn-outline theme-success align-self-start mt-3"
				                onclick="aggiungiCampo('categorie')">
				            <i class="bi bi-plus-lg me-1"></i>Aggiungi categoria
				        </button>
				    </div>
				</div>

                <div class="d-flex justify-content-end gap-2">
                    <a class="btn-outline theme-danger px-4"
                       href="${pageContext.request.contextPath}/admin/gestioneCatalogo">Annulla</a>
                    <button type="submit" class="btn-solid theme-success px-4">Conferma</button>
                </div>
            </form>
        </div>
    </div>
    </div>
</section>


<script src="${pageContext.request.contextPath}/scripts/aggiungiEdizione.js"></script>
<script>
    // sostituisce la vecchia aggiungiCampo: copia la prima riga e la svuota
    function aggiungiCampo(id) {
        const box = document.getElementById(id);
        const riga = box.querySelector('.campo').cloneNode(true);
        riga.querySelector('input, select').value = '';
        box.appendChild(riga);
    }

    document.getElementById('edizioneForm').addEventListener('click', e => {
        const btn = e.target.closest('.rimuovi');
        if (!btn) return;
        const riga = btn.closest('.campo');
        if (riga.parentElement.children.length > 1) riga.remove(); // ne resta almeno uno
    });
</script>
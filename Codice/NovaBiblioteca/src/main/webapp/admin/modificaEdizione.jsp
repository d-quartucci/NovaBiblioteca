<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="card mx-auto my-4 shadow" style="max-width: 650px;">

    <div class="card-header text-center py-3">
        <h3 class="mb-0">
            Modifica edizione
        </h3>
    </div>

    <div class="card-body p-4">

        <%-- MODIFICA EDIZIONE --%>

            <p class="text-center text-body-secondary mb-4">
                Stai modificando l'edizione <strong><c:out value="${edizione.titolo}"/></strong>
            </p>

            <form id="modifyForm" name="modifyForm" method="POST"
                  action="${pageContext.request.contextPath}/admin/modificaEdizione">

                <%-- ISBN --%>
                <div class="mb-3">
                    <label for="isbn" class="form-label">ISBN</label>

                    <input type="text"
                           name="isbn"
                           id="isbn"
                           class="form-control"
                           value="${isbn}"
                           readonly>
                </div>

                <hr class="my-4">

                <%-- DATI PRINCIPALI --%>
                <h5 class="mb-3">Informazioni principali</h5>

                <div class="mb-3">
                    <label for="titolo" class="form-label">Titolo</label>

                    <input name="titolo"
                           id="titolo"
                           type="text"
                           class="form-control"
                           value="<c:out value='${edizione.titolo}'/>"
                           required>
                </div>

                <div class="mb-3">
                    <label for="editore" class="form-label">Editore</label>

                    <input name="editore"
                           id="editore"
                           type="text"
                           class="form-control"
                           value="<c:out value='${edizione.editore}'/>"
                           required>
                </div>

                <div class="mb-3">
                    <label for="lingua" class="form-label">Lingua</label>

                    <select name="lingua" id="lingua" class="form-control" required>
                        <option value="">Scegli...</option>
                        <c:forEach var="l" items="${listaLingue}">
                            <option value="${l.name()}" ${edizione.lingua == l.name() ? 'selected' : ''}>${l}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="mb-3">
                    <label for="dataPubblicazione" class="form-label">Data di pubblicazione</label>

                    <input name="dataPubblicazione"
                           id="dataPubblicazione"
                           type="date"
                           class="form-control"
                           value="<fmt:formatDate value='${edizione.dataPubblicazione}' pattern='yyyy-MM-dd'/>"
                           required>
                </div>

                <hr class="my-4">

                <%-- AUTORI --%>
                <h5 class="mb-3">Autori</h5>

                <div id="autori" class="d-grid gap-2">
                    <c:forEach var="aut" items="${autori}">
                        <div class="campo d-flex gap-2">
                            <input name="autore"
                                   type="text"
                                   class="form-control"
                                   aria-label="Autore"
                                   value="<c:out value='${aut}'/>"
                                   required>

                            <button type="button" class="rimuovi btn btn-solid theme-danger" aria-label="Rimuovi autore">
                                <i class="bi bi-x-lg"></i>
                            </button>
                        </div>
                    </c:forEach>
                </div>

                <button type="button" class="btn btn-solid theme-success mt-3"
                        onclick="aggiungiCampo('autori')">
                    <i class="bi bi-plus-lg"></i> Aggiungi autore
                </button>

                <hr class="my-4">

                <%-- CATEGORIE --%>
                <h5 class="mb-3">Categorie</h5>

                <div id="categorie" class="d-grid gap-2">
                    <c:forEach var="scelta" items="${categorie}">
                        <div class="campo d-flex gap-2">
                            <select name="categoria" class="form-control" aria-label="Categoria" required>
                                <option value="">Scegli...</option>
                                <c:forEach var="cat" items="${listaCategorie}">
                                    <option value="${cat.name()}" ${scelta == cat.name() ? 'selected' : ''}>${cat.toString()}</option>
                                </c:forEach>
                            </select>

                            <button type="button" class="rimuovi btn btn-solid theme-danger" aria-label="Rimuovi categoria">
                                <i class="bi bi-x-lg"></i>
                            </button>
                        </div>
                    </c:forEach>
                </div>

                <button type="button" class="btn btn-solid theme-success mt-3"
                        onclick="aggiungiCampo('categorie')">
                    <i class="bi bi-plus-lg"></i> Aggiungi categoria
                </button>

                <hr class="my-4">

                <%-- PULSANTI --%>
                <div class="d-flex justify-content-center gap-2 flex-wrap">

                    <button type="submit" id="submitModifica"
                            class="btn btn-solid theme-success">
                        <i class="bi bi-check-lg"></i> Salva modifiche
                    </button>

                    <a href="${pageContext.request.contextPath}/admin/gestioneCatalogo"
                       class="btn btn-solid theme-danger">
                        Annulla
                    </a>

                </div>

            </form>

            <hr class="my-4">


        <%-- MESSAGGI --%>
        <c:if test="${not empty log}">
            <div class="alert alert-info text-center mt-4 mb-0" role="alert">
                <c:out value="${log}"/>
            </div>
        </c:if>

    </div>
</div>
<%-- Script per modificare il numero di autori e categorie --%>
<script>
    function aggiungiCampo(id) {
        const box = document.getElementById(id);
        const riga = box.querySelector('.campo').cloneNode(true);
        riga.querySelector('input, select').value = '';
        box.appendChild(riga);
    }

    document.getElementById('modifyForm').addEventListener('click', e => {
        const btn = e.target.closest('.rimuovi');
        if (!btn) return;
        const riga = btn.closest('.campo');
        if (riga.parentElement.children.length > 1) riga.remove(); // ne resta almeno uno
    });
</script>

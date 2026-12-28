<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section class="contenitore" id="sezioneAggiungiEdizione">
    <form id="edizioneForm" name="edizioneForm" method="POST"
          action="${pageContext.request.contextPath}/admin/aggiungiEdizione">

        <fieldset>
            <legend>Informazioni</legend>
            <div class="riga">
                <label for="titolo">Titolo:</label>
                <input type="text" id="titolo" name="titolo" value="<c:out value='${param.titolo}'/>" required>
            </div>
            <div class="riga">
                <label for="isbn">ISBN:</label>
                <input type="text" id="isbn" name="isbn" value="<c:out value='${param.isbn}'/>" pattern="\d{13}|\d{9}X|\d{10}" required>
            </div>
            <div class="riga">
                <label for="editore">Editore:</label>
                <input type="text" id="editore" name="editore" value="<c:out value='${param.editore}'/>" required>
            </div>
            <div class="riga">
                <label for="lingua">Lingua:</label>
                <select id="lingua" name="lingua" required>
                    <option value="">Scegli...</option>
                    <c:forEach var="l" items="${listaLingue}">
                        <option value="${l.name()}" ${param.lingua == l.name() ? 'selected' : ''}>${l}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="riga">
                <label for="dataPubblicazione">Data di pubblicazione:</label>
                <input type="date" id="dataPubblicazione" name="dataPubblicazione" value="<c:out value='${param.dataPubblicazione}'/>" required>
            </div>
        </fieldset>

        <fieldset>
            <legend>Autori</legend>
            <div id="autori">
                <c:forEach var="a" items="${autori}">
                    <input type="text" name="autore" aria-label="Autore" value="<c:out value='${a}'/>" required>
                </c:forEach>
            </div>
            <button type="button" onclick="aggiungiCampo('autori')">+</button>
        </fieldset>

        <fieldset>
            <legend>Categorie</legend>
            <div id="categorie">
                <c:forEach var="scelta" items="${categorie}">
                    <select name="categoria" aria-label="Categoria" required>
                        <option value="">Scegli...</option>
                        <c:forEach var="c" items="${listaCategorie}">
                            <option value="${c.name()}" ${scelta == c.name() ? 'selected' : ''}>${c.toString()}</option>
                        </c:forEach>
                    </select>
                </c:forEach>
            </div>
            <button type="button" onclick="aggiungiCampo('categorie')">+</button>
        </fieldset>

        <div class="riga">
            <button type="submit">Conferma</button>
            <a href="${pageContext.request.contextPath}/admin/gestioneCatalogo">Annulla</a>
        </div>
    </form>

    <section id="log">
        <c:if test="${not empty log}">
            <p><c:out value="${log}"/></p>
        </c:if>
    </section>
</section>

<script src="${pageContext.request.contextPath}/scripts/aggiungiEdizione.js"></script>
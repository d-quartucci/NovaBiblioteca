<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Informazione Lettore</title>
	<link rel="stylesheet" href="${pageContext.request.contextPath}/styles/main.css" type="text/css">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
</head>
<body>
<jsp:include page="/fragments/header.jsp"/>

	<section class="datiLettore">
         <h1>${lettore.nome} ${lettore.cognome}</h1>
         <p>Codice fiscale: ${lettore.codiceFiscale}</p>
         <p>Stato: ${statoSospensione ? 'Sospeso' : 'Attivo'}</p>
	</section>
    <section class="azioniLettore">
            <!-- MODIFICA -->
            <form action="${pageContext.request.contextPath}/admin/ModificaLettoreServlet"  method="POST">
                <input type="hidden" name="codiceFiscale" value="${lettore.codiceFiscale}">
				<button type="submit" class="bottoneModifica">
                    Modifica
                </button>
            </form>

            <!-- SOSPENDI -->
            <c:if test="${not statoSospensione}">
                <form action="${pageContext.request.contextPath}/admin/SospendiLettoreServlet"  method="POST">
                    <input type="hidden"  name="codiceFiscale" value="${lettore.codiceFiscale}">
                    <button type="submit" class="bottoneSospendi">
                        Sospendi
                    </button>
                </form>
            </c:if>

            <!-- REVOCA -->
            <c:if test="${statoSospensione}">
                <form action="${pageContext.request.contextPath}/admin/RevocaSospensioneServlet"  method="POST">
                    <input type="hidden" name="codiceFiscale"  value="${lettore.codiceFiscale}">
                    <button type="submit" class="bottoneRevoca">
                        Revoca sospensione
                    </button>
                </form>
            </c:if>
    </section>	
	<main class= "contenitore">
	 								<!-- PRESTITI -->
		 <section class="Prestiti">
		 	<h2>Prestiti</h2>
            <c:if test="${empty prestiti}">
                <p>Nessun prestito presente</p>
            </c:if>
            <c:forEach var="p" items="${prestiti}">
                <div class="Info">
                	<p>Edizione: ${p.copia.edizione.titolo}</p><br>
                 	<p>Dal ${p.dataInizio} al ${p.dataScadenza}</p>
                 	<br>
                 	<br>
                </div>
            </c:forEach>
		 </section>
		 							<!--RESTITUZIONI -->
		 <section class="Restituzioni">
		 	<h2>Restituzioni</h2>
            <c:if test="${empty restituzioni}">
                <p>Nessuna restituzione presente</p>
            </c:if>
            <c:forEach var="r" items="${restituzioni}">
                <div class="Info">
                 <p>Restituito il ${r.dataRestituzione}</p><br>
                 <p>Ritardo di ${r.giorniRitardoRestituzione}</p><br>
                 <p>Edizione: ${r.prestito.copia.edizione.titolo}</p>
                 <br>
                 <br>
                </div>
            </c:forEach>
		 </section>
		 							<!--Prenotazioni -->
		 <section class="Prenotazioni">
		 	<h2>Prenotazioni</h2>
            <c:if test="${empty prenotazioni}">
                <p>Nessuna prenotazione presente</p>
            </c:if>
            <c:forEach var="pr" items="${prenotazioni}">
                <div class="Info">
                    <p>Edizione: ${pr.copia.edizione.titolo}</p><br>
                 	<p>Dal ${pr.dataInizio} al ${pr.dataFine}</p>
                 	<br>
                 	<br>
                </div>
            </c:forEach>
		 </section>
		 							<!--Sospensioni -->
		 <section class="Sospensioni">
		 	<h2>Sospensioni</h2>
            <c:if test="${empty sospensioni}">
                <p>Nessuna sospensione presente</p>
            </c:if>
            <c:forEach var="s" items="${sospensioni}">
                <div class="Info">
                 <p>Dal ${s.dataInizio} al ${s.dataFine}</p>
                 <p>Motivazione: ${s.motivazione}</p><br>
                </div>
            </c:forEach>
		 </section>
	</main>
<jsp:include page="/fragments/footer.jsp"/>
</body>
</html>
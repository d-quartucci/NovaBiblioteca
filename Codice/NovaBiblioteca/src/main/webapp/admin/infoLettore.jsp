<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
	
<div class="card mx-auto p-4 shadow">
<c:if test="${not empty errore}">
    	<p class="erroreRicerca">${errore}</p>
</c:if>
<c:if test="${empty errore}">
<div class="container my-4 text-center">
	<section class="datiLettore text-center mb-4">
		<c:if test = "${registrato}">
         	<h1>${lettore.nome} ${lettore.cognome}</h1>
        </c:if>
        <p>Codice fiscale: ${codiceFiscale}</p>
        <p>Stato: ${statoSospensione ? 'Sospeso' : 'Attivo'}</p>
	</section>

	<section class="azioniLettore d-flex flex-wrap justify-content-center gap-3 mb-4">
	
	
        <!-- pulsanti -->
   			<!-- REGISTRA -->
        <c:if test="${not registrato}">
		<div class="card p-3 text-center h-100">
            <form action="${pageContext.request.contextPath}/admin/registraLettore" method="GET">
                <input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
                <button type="submit" class="bottoneRegistra btn-solid theme-success">Registra</button>
            </form>
        </div>
        </c:if>
            <!-- MODIFICA -->
        <c:if test="${registrato}">
            <form action="${pageContext.request.contextPath}/admin/modificaLettore" method="POST">
                <input type="hidden" name="codiceFiscale" value="${lettore.codiceFiscale}">
				<button type="submit" class="bottoneModifica btn-solid theme-accent">Modifica</button>
            </form>
		</c:if>
        	<!-- SOSPENDI -->
        <c:if test="${not statoSospensione}">
            <form action="${pageContext.request.contextPath}/admin/SospendiLettoreServlet" method="POST">
                 <input type="hidden"  name="codiceFiscale" value="${lettore.codiceFiscale}">
                 <button type="submit" class="bottoneSospendi btn-solid theme-danger">Sospendi</button>
            </form>
        </c:if>       
        <!-- fine pulsanti -->
        

        <!-- REVOCA -->
        <c:if test="${statoSospensione}">
        <div class="card p-3 text-center h-100">
            <form action="${pageContext.request.contextPath}/admin/RevocaSospensioneServlet" method="POST">
              	  <input type="hidden" name="codiceFiscale"  value="${lettore.codiceFiscale}">
                  <button type="submit" class="bottoneRevoca">Revoca</button>
            </form>
            </div>
        </c:if>
    </section>	
	<main class="contenitore row g-4 justify-content-center">
		 				<!--PRENOTAZIONI -->
		<c:if test="${registrato}">		
		<div class="card p-3 text-center h-100">			
			 <section class="Prenotazioni">
			 	<h2>Prenotazioni</h2>
	            <c:if test="${empty prenotazioni}">
	                <p>Nessuna prenotazione presente</p>
	            </c:if>
					<c:forEach var="pr" items="${prenotazioni}">
					     <form action="${pageContext.request.contextPath}/admin/RegistraPrestitoServlet" method="POST">
					         <input type="hidden" name="idCopia" value="${pr.copiaPrenotata.idCopia}">
					         <input type="hidden" name="codifceFiscale" value="${lettore.codiceFiscale}"><!-- Passo CF per poter stampare di nuovo le informazioni in caso di annullamento -->
					         <button type="submit" class="prenotazione">
					             <div class="Info">
					                 <p>Edizione: ${pr.copiaPrenotata.edizione.titolo}</p><br>
					                 <p>Dal ${pr.dataInizio} Al ${pr.dataFine}</p>
					                 <br>
					                 <br>
					             </div>
					         </button>
					     </form>
					</c:forEach>
			 </section>		
			 </div>	
		</c:if>
			 	 		 <!-- PRESTITI -->
		<section class="Prestiti">
		<div class="card p-3 text-center h-100">
		 	<h2>Prestiti</h2>
            <c:if test="${empty prestiti}">
                <p>Nessun prestito presente</p>
            </c:if>
		        <c:forEach var="p" items="${prestiti}">
		        	<div class="card p-3 text-center h-100">
		        	 <c:set var="restituito" value="${false}"/>
		             <c:forEach var="r" items="${restituzioni}">
		            	 <c:if test="${r.prestito.idPrestito == p.idPrestito}">
               	 			<c:set var="restituito" value="${true}" />
            			</c:if>
		            </c:forEach>
		            <c:if test="${restituito}">
				        <div class="Info">
				            <p>Edizione: ${p.copia.edizione.titolo}</p><br>
				            <p>Dal ${p.dataInizio} Al ${p.dataScadenza}</p>
				            <br>
				        	<br>
				    	</div>
				    </c:if>
				    <c:if test="${!restituito}">
				       <form action="${pageContext.request.contextPath}/admin/RegistraRestituzioneServlet" method="POST">
				            <input type="hidden" name="idCopia" value="${p.copia.idCopia}">
				            <input type="hidden" name="codifceFiscale" value="${lettore.codiceFiscale}"> <!-- Passo CF per poter stampare di nuovo le informazioni in caso di annullamento -->
				           	<button type="submit" class="perestito">
						          <div class="Info">
						              <p>Edizione: ${p.copia.edizione.titolo}</p><br>
						              <p>Dal ${p.dataInizio} Al ${p.dataScadenza}</p>
						              <br>
						              <br>
						          </div>
					        </button>
					    </form>
				    </c:if>
				    </div>
		         </c:forEach>
		         </div>
		 </section>
		 					<!--RESTITUZIONI -->
		 <section class="Restituzioni">
		 <div class="card p-3 text-center h-100">
		 	<h2>Restituzioni</h2>
            <c:if test="${empty restituzioni}">
                <p>Nessuna restituzione presente</p>
            </c:if>
            <c:forEach var="r" items="${restituzioni}">
                <div class="card info mt-4">
                	<p>Edizione: ${r.prestito.copia.edizione.titolo}</p><br>
                	<p>Restituito il ${r.dataRestituzione}</p><br>
                	<p>Ritardo di ${r.giorniRitardoRestituzione}</p>
                </div>
            </c:forEach>
            </div>
		 </section>
						<!--SOSPENSIONI -->
		 <section class="Sospensioni">
		 <div class="card p-3 text-center h-100">
		 	<h2>Sospensioni</h2>
            <c:if test="${empty sospensioni}">
                <p>Nessuna sospensione presente</p>
            </c:if>
            <c:forEach var="s" items="${sospensioni}">
                <div class="info card mt-6">
                	<p>Dal ${s.dataInizio} Al ${s.dataFine}</p>
                	<p>Motivazione: ${s.motivazione}</p><br>
                </div>
            </c:forEach>
            </div>
		 </section>
	</main>
	</div>
</c:if>
</div>
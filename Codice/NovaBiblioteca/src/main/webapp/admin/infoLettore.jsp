<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
	
<c:if test="${not empty errore}">
    	<p class="erroreRicerca">${errore}</p>
</c:if>
<c:if test="${empty errore}">
	<section class="datiLettore">
		<c:if test = "${registrato}">
         	<h1>${lettore.nome} ${lettore.cognome}</h1>
        </c:if>
        <p>Codice fiscale: ${codiceFiscale}</p>
        <p>Stato: ${statoSospensione ? 'Sospeso' : 'Attivo'}</p>
	</section>
    <section class="azioniLettore">
    
    		<!-- REGISTRA -->
        <c:if test="${not registrato}">
            <form action="${pageContext.request.contextPath}/admin/RegisterServlet" method="POST">
                <input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
                <button type="submit" class="bottoneRegistra">Registra</button>
            </form>
        </c:if>
        
            <!-- MODIFICA -->
        <c:if test="${registrato}">
            <form action="${pageContext.request.contextPath}/admin/ModificaLettoreServlet" method="POST">
                <input type="hidden" name="codiceFiscale" value="${lettore.codiceFiscale}">
				<button type="submit" class="bottoneModifica">Modifica</button>
            </form>
		</c:if>
		
        <!-- SOSPENDI -->
        <c:if test="${not statoSospensione}">
            <form action="${pageContext.request.contextPath}/admin/SospendiLettoreServlet" method="POST">
                 <input type="hidden"  name="codiceFiscale" value="${lettore.codiceFiscale}">
                 <button type="submit" class="bottoneSospendi">Sospendi</button>
            </form>
        </c:if>

        <!-- REVOCA -->
        <c:if test="${statoSospensione}">
            <form action="${pageContext.request.contextPath}/admin/RevocaSospensioneServlet" method="POST">
              	  <input type="hidden" name="codiceFiscale"  value="${lettore.codiceFiscale}">
                  <button type="submit" class="bottoneRevoca">Revoca</button>
            </form>
        </c:if>
    </section>	
	<main class= "contenitore">
		 				<!--PRENOTAZIONI -->
		<c:if test="${registrato}">							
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
		</c:if>
			 	 		 <!-- PRESTITI -->
		<section class="Prestiti">
		 	<h2>Prestiti</h2>
            <c:if test="${empty prestiti}">
                <p>Nessun prestito presente</p>
            </c:if>
		        <c:forEach var="p" items="${prestiti}">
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
                	<p>Edizione: ${r.prestito.copia.edizione.titolo}</p><br>
                	<p>Restituito il ${r.dataRestituzione}</p><br>
                	<p>Ritardo di ${r.giorniRitardoRestituzione}</p>
                	<br>
                	<br>
                </div>
            </c:forEach>
		 </section>
						<!--SOSPENSIONI -->
		 <section class="Sospensioni">
		 	<h2>Sospensioni</h2>
            <c:if test="${empty sospensioni}">
                <p>Nessuna sospensione presente</p>
            </c:if>
            <c:forEach var="s" items="${sospensioni}">
                <div class="Info">
                	<p>Dal ${s.dataInizio} Al ${s.dataFine}</p>
                	<p>Motivazione: ${s.motivazione}</p><br>
                </div>
            </c:forEach>
		 </section>
	</main>
</c:if>
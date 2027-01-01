<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<div class="card mx-auto p-4 shadow">
<c:if test="${not empty errore}">
	<p class="erroreRicerca">${errore}</p>
</c:if>
<c:if test="${empty errore}">
<div class="container my-4 text-center">
	<section class="datiLettore text-center mb-4">
		<c:if test="${registrato}">
			<h1>${lettore.nome} ${lettore.cognome}</h1>
		</c:if>
		<p>Codice fiscale: ${codiceFiscale}</p>
		<p>Stato: ${statoSospensione ? 'Sospeso' : 'Attivo'}</p>
	</section>

	<section class="azioniLettore d-flex flex-wrap justify-content-center gap-3 mb-6">
		<!-- REGISTRA -->
		<c:if test="${not registrato}">
			<form action="${pageContext.request.contextPath}/admin/registraLettore" method="GET">
				<input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
				<button type="submit" class="bottoneRegistra btn-solid theme-success">Registra</button>
			</form>
		</c:if>
		<!-- MODIFICA -->
		<c:if test="${registrato}">
			<form action="${pageContext.request.contextPath}/admin/modificaLettore" method="GET">
				<input type="hidden" name="codiceFiscale" value="${lettore.codiceFiscale}">
				<button type="submit" class="bottoneModifica btn-solid theme-accent">Modifica</button>
			</form>
		</c:if>
		<!-- SOSPENDI (arancione e non rosso cosi' non si confonde con annulla) -->
		<c:if test="${not statoSospensione}">
			<form action="${pageContext.request.contextPath}/admin/registraSospensione" method="GET">
				<input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
				<button type="submit" class="bottoneSospendi btn-solid theme-warning">Sospendi</button>
			</form>
		</c:if>
		<!-- REVOCA -->
		<c:if test="${statoSospensione}">
			<form action="${pageContext.request.contextPath}/admin/revocaSospensione" method="POST">
				<input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
				<button type="submit" class="bottoneRevoca btn-solid theme-inverse">Revoca sospensione</button>
			</form>
		</c:if>
	</section>

	<main class="contenitore">

		<div class="row g-3 mb-3">

			<!-- PRENOTAZIONI -->
			<c:if test="${registrato}">
			<div class="col-12 lg:col">
				<section class="Prenotazioni card theme-accent h-100">
					<div class="card-header">Prenotazioni</div>
					<div class="card-body d-flex flex-column gap-3">
						<c:if test="${empty prenotazioni}">
							<p class="fg-3 mb-0">Nessuna prenotazione presente</p>
						</c:if>
						<c:forEach var="pr" items="${prenotazioni}">
							<div class="card">
								<div class="card-header bg-secondary py-2">
									<i class="bi bi-bookmark-check me-2"></i>${pr.copiaPrenotata.edizione.titolo}
								</div>
								<div class="card-body py-2">
									<p class="mb-2">
										<i class="bi bi-calendar-range me-2 fg-info"></i>
										Dal <fmt:formatDate value="${pr.dataInizio}" pattern="dd/MM/yyyy"/>
										al <fmt:formatDate value="${pr.dataFine}" pattern="dd/MM/yyyy"/>
									</p>
									<form action="${pageContext.request.contextPath}/admin/registraPrestito" method="GET">
										<input type="hidden" name="idCopia" value="${pr.copiaPrenotata.idCopia}">
										<input type="hidden" name="tipo" value="riservata">
										<input type="hidden" name="codiceFiscale" value="${lettore.codiceFiscale}">
										<button type="submit" class="btn-solid btn-sm theme-info">
											<i class="bi bi-plus-circle me-1"></i>Registra prestito
										</button>
									</form>
								</div>
							</div>
						</c:forEach>
					</div>
				</section>
			</div>
			</c:if>

			<!-- PRESTITI -->
			<div class="col-12 lg:col">
				<section class="Prestiti card theme-accent h-100">
					<div class="card-header">Prestiti</div>
					<div class="card-body d-flex flex-column gap-3">
						<c:if test="${empty prestiti}">
							<p class="fg-3 mb-0">Nessun prestito presente</p>
						</c:if>
						<c:forEach var="p" items="${prestiti}">
							<c:set var="restituito" value="${false}"/>
							<c:forEach var="r" items="${restituzioni}">
								<c:if test="${r.prestito.idPrestito == p.idPrestito}">
									<c:set var="restituito" value="${true}"/>
								</c:if>
							</c:forEach>

							<div class="card">
								<div class="card-header bg-secondary py-2">
									<i class="bi bi-book-half me-2"></i>${p.copia.edizione.titolo}
								</div>
								<div class="card-body py-2">
									<p class="mb-2">
										<i class="bi bi-calendar-range me-2 fg-info"></i>
										Dal <fmt:formatDate value="${p.dataInizio}" pattern="dd/MM/yyyy"/>
										al <fmt:formatDate value="${p.dataScadenza}" pattern="dd/MM/yyyy"/>
									</p>
									<c:choose>
										<c:when test="${restituito}">
											<span class="badge theme-success align-self-center">
												<i class="bi bi-check-circle me-1"></i>Restituito
											</span>
										</c:when>
										<c:otherwise>
											<form action="${pageContext.request.contextPath}/admin/registraRestituzione" method="GET">
												<input type="hidden" name="idCopia" value="${p.copia.idCopia}">
												<input type="hidden" name="codiceFiscale" value="${lettore.codiceFiscale}">
												<input type="hidden" name="idPrestito" value="${p.idPrestito}">
												<button type="submit" class="btn-solid btn-sm  theme-info">
													<i class="bi bi-arrow-return-left me-1"></i>Registra restituzione
												</button>
											</form>
										</c:otherwise>
									</c:choose>
								</div>
							</div>
						</c:forEach>
					</div>
				</section>
			</div>

			<!-- RESTITUZIONI -->
			<div class="col-12 lg:col">
				<section class="Restituzioni card theme-accent h-100">
					<div class="card-header">Restituzioni</div>
					<div class="card-body d-flex flex-column gap-3">
						<c:if test="${empty restituzioni}">
							<p class="fg-3 mb-0">Nessuna restituzione presente</p>
						</c:if>
						<c:forEach var="r" items="${restituzioni}">
							<div class="card">
								<div class="card-header bg-secondary py-2">
									<i class="bi bi-journal-check me-2"></i>${r.prestito.copia.edizione.titolo}
								</div>
								<div class="card-body py-2">
									<p class="mb-1">
										<i class="bi bi-calendar-check me-2 fg-info"></i>
										Restituito il <fmt:formatDate value="${r.dataRestituzione}" pattern="dd/MM/yyyy"/>
									</p>
									<p class="mb-0 ${r.giorniRitardoRestituzione > 0 ? 'fg-warning' : 'fg-success'}">
										<i class="bi bi-clock-history me-2"></i>
										Ritardo di ${r.giorniRitardoRestituzione} giorni
									</p>
								</div>
							</div>
						</c:forEach>
					</div>
				</section>
			</div>
		</div>

		<!-- SOSPENSIONI -->
		<section class="Sospensioni card theme-info mt-8">
			<div class="card-header">Sospensioni</div>
			<div class="card-body">
				<c:if test="${empty sospensioni}">
					<p class="fg-3 mb-0">Nessuna sospensione presente</p>
				</c:if>
				<div class="row row-cols-1 md:row-cols-2 lg:row-cols-3 g-3 justify-content-center">
					<c:forEach var="s" items="${sospensioni}">
						<div class="col">
							<div class="card h-100">
								<div class="card-header bg-secondary py-2">
									<i class="bi bi-slash-circle me-2"></i>
									Dal <fmt:formatDate value="${s.dataInizio}" pattern="dd/MM/yyyy"/>
									al <fmt:formatDate value="${s.dataFine}" pattern="dd/MM/yyyy"/>
								</div>
								<div class="card-body py-2">
									<p class="mb-2"><c:out value="${s.motivazione}"/></p>
									<c:choose>
									    <c:when test="${s.statoSospensione == 'ATTIVA'}">
									        <c:set var="tema" value="theme-warning"/>
									    </c:when>
									    <c:when test="${s.statoSospensione == 'REVOCATA'}">
									        <c:set var="tema" value="theme-inverse"/>
									    </c:when>
									    <c:otherwise>
									        <c:set var="tema" value="theme-success"/>
									    </c:otherwise>
									</c:choose>
									<span class="badge badge-outline rounded-pill ${tema} align-self-center">${s.statoSospensione}</span>
								</div>
							</div>
						</div>
					</c:forEach>
				</div>
			</div>
		</section>
	</main>
</div>
</c:if>
</div>

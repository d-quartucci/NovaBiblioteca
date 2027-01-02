<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<section id="log">
	<c:if test="${not empty log}">
		<div class="alert theme-danger mb-6" role="alert">
			<p class="mb-0">${log}</p>
			<button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
		</div>
	</c:if>
</section>

<div class="card theme-primary mx-auto shadow" style="max-width: 650px;">

	<div class="card-header text-center py-3">
		<h3 class="mb-0">Registrazione restituzione per il prestito con ID <c:out value="${prestito.idPrestito}"/></h3>
	</div>

	<div class="card-body p-4">

		<section id="informazioniPrestito">
			<c:if test="${giorniRitardo <= 0}">
				<div class="alert theme-success justify-content-center mb-3" role="status">
					<i class="bi bi-check-circle"></i>
					Restituzione avvenuta nei tempi stabiliti
				</div>
			</c:if>
			<c:if test="${giorniRitardo > 0}">
				<div class="alert theme-warning justify-content-center mb-3" role="status">
					<i class="bi bi-exclamation-triangle"></i>
					Restituzione avvenuta con un ritardo di ${giorniRitardo} giorni
				</div>
			</c:if>

			<div class="card text-center">
				<div class="card-header bg-secondary py-2">
					<span><i class="bi bi-book-half me-2"></i>${prestito.copia.edizione.titolo}</span>
				</div>
				<div class="card-body">
					<div class="row g-3">
						<div class="col-12 md:col-6">
							<div class="small fg-3"><i class="bi bi-person me-2"></i>Preso in prestito da</div>
							${prestito.lettore.codiceFiscale}
						</div>
						<div class="col-12 md:col-6">
							<div class="small fg-3"><i class="bi bi-upc-scan me-2"></i>ID copia</div>
							${prestito.copia.idCopia}
						</div>
						<div class="col-12 md:col-6">
							<div class="small fg-3"><i class="bi bi-calendar-plus me-2"></i>Effettuato in data</div>
							<fmt:formatDate value="${prestito.dataInizio}" pattern="dd/MM/yyyy"/>
						</div>
						<div class="col-12 md:col-6">
							<div class="small fg-3"><i class="bi bi-calendar-x me-2"></i>Scade in data</div>
							<fmt:formatDate value="${prestito.dataScadenza}" pattern="dd/MM/yyyy"/>
						</div>
					</div>
				</div>
			</div>
		</section>

		<section id="sezioneRegister" class="d-flex justify-content-center gap-3 mt-4">
			<form action="${pageContext.request.contextPath}/admin/registraRestituzione" method="POST">
				<fieldset>
					<input type="hidden" name="idPrestito" value="${prestito.idPrestito}">
					<button type="submit" class="conferma btn btn-solid theme-success">
						<i class="bi bi-check-lg"></i>
						Conferma
					</button>
				</fieldset>
			</form>
			<div class="Annulla">
				<a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}"
				   class="btn btn-solid theme-danger">
					<i class="bi bi-x-lg"></i>
					Annulla
				</a>
			</div>
		</section>

	</div>
</div>

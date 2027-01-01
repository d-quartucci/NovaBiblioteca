<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<div class="card mx-auto p-4 shadow w-50">
<section class="datiLettore">	
	    <h4>Sospensione ${codiceFiscale}</h4>
</section>
<section class = "RegistrazioneSospensione">
	<c:if test="${not empty log}">
		<div id="log" class="alert alert-info text-center" role="alert">
			<c:out value="${log}"/>
		</div>
    </c:if>
	<form action="${pageContext.request.contextPath}/admin/registraSospensione" method="POST">
		<input type="hidden" name="codiceFiscale" value="${codiceFiscale}">
		<section class="motivazione">
			<label for="messaggio">Motivazione:</label>
			<textarea class="form-control" id="messaggio" name="messaggio" rows="10" cols="50" required><c:out value="${messaggio}"/></textarea>
		</section>
		
		<section class="dataFine">
			<div class="form-field mb-4">
			  <label for="datepickerInput" class="form-label">Fino a: </label>
			  <div class="form-control form-adorn">
			    <input type="text" name="dataFine" class="form-ghost" id="dataFine" value="<c:out value='${dataFine}'/>" data-bs-locale="it-IT"	
			   		data-bs-toggle="datepicker" data-bs-toggle-element="#datepickerButton" data-bs-show-on-focus="false" autocomplete="off" placeholder="DD/MM/YYYY" required>
			    <button type="button" class="btn-icon" id="datepickerButton" aria-label="Choose departure date">
			      <i class="bi bi-calendar-week" aria-hidden="true"></i>
			    </button>
			  </div>
			</div>
		</section>
		
		<div class="azioni"> 
			<button type="submit" id="conferma" class="conferma btn-solid theme-success">Conferma</button>
		</div>

	</form>
	<div class= "AnnullaSospensione">
       <a href="${pageContext.request.contextPath}/admin/cercaLettori?codiceFiscale=${codiceFiscale}"
          class="btn btn-solid theme-danger">Annulla</a>
	</div>  
</section>
</div>
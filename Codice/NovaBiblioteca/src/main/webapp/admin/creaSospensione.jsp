<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<section class="datiLettore">	
    <p>Sospensione: ${lettore.codiceFiscale}</p>
</section>
<section class = "RegistrazioneSospensione">
	<form action="${pageContext.request.contextPath}/admin/CreaSospensioneServlet" method="POST">
		<section class="motivazione">
			<label for="messaggio">Motivazione:</label>
			<textarea id="messaggio" name="messaggio" rows="10" cols="50" required></textarea>
		</section>
		
		<section class="dataFine">
			<label for="dataFine">Fino a:</label>
			<input type="date" id="dataFine" name="dataFine" required>
		</section>
		<div class="azioni"> 
			<button type="submit" id="conferma" class="conferma">Conferma</button>
		</div>

	</form>
	<div class= "AnnullaSospensione">
		<form action="${pageContext.request.contextPath}/admin/AnnullaSospensioneLettoreServlet" method="POST">
		      <button type="submit" class="annulla">Annulla</button>
		</form>
	</div>  
</section>
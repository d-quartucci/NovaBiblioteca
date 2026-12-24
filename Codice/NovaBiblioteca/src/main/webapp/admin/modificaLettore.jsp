<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
	
	<section class="datiLettore">
         <p>Codice fiscale: ${lettore.codiceFiscale}</p>
	</section>
	<section class="resetPassword">
		<div class="azioni"> 
			 <form action="${pageContext.request.contextPath}/admin/ResetPasswordServlet" method="POST">
	          <button type="submit" class="resetPassword" >
					Reset password
	            </button>
	        </form>
	    </div> 
		<c:if test="${not empty passwordProvvisoria}">
            <div class="passwordGenerata">
                <h3>Password provvisoria generata</h3>
                <p>
                    Comunica questa password al lettore attraverso
                    un canale sicuro. Al prossimo accesso dovrà
                    modificarla.
                </p>
                <input type="text" value="${passwordProvvisoria}" readonly>
            </div>
        </c:if>
    </section>
	<section class="datiLettore">
		<div class= "modificaDati">
		  <form action="${pageContext.request.contextPath}/admin/ModificaLettoreServlet" method="POST">
	         <label for="nome">Nome: </label>
	         <input type="text" name="nome" value="${lettore.nome}" maxlength="30" required><br>
	         <label for="cognome">Cognome: </label>
			 <input type="text" name="cognome" value="${lettore.cognome}"maxlength="30" required><br>
			 <label for="email">Email: </label>
			 <input type="text" name="email" value="${lettore.email}" maxlength="30" required><br>
			 <div class="azioni"> 
	      		<button type="submit" id="conferma" class="conferma">Conferma</button>
			 </div>
	      </form>
	      <div class= "AnnullaModifica">
	         <form action="${pageContext.request.contextPath}/admin/AnnullaModificaLettoreServlet" method="POST">
           		<button type="submit" class="annulla">Annulla</button>
            </form>
          </div>
    	</div>
	</section>
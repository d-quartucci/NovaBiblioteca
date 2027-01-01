<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>Cambia password</title>
	<jsp:include page="/fragments/head.jsp"/>
</head>
<body>
<h1 class="text-center">Inserisci la nuova password</h1>


<div class="alert alert-info d-flex flex-column mx-auto w-75 align-items-center" 
     style="max-width: 700px;" 
     role="note">

<div class="alert theme-info" role="alert">
  <p>In seguito alla registrazione o ad una richiesta di cambio password, bisogna <strong>inserire una nuova password permanente</strong> per il tuo account!</p>
  <button type="button" class="btn-close ms-auto" data-bs-dismiss="alert" aria-label="Close"></button>
</div>

	<h2 class="h4 alert-heading">
        La password deve rispettare i seguenti requisiti:
    </h2>
	<ul class="mb-0">
        <li>Deve contenere almeno 8 caratteri.</li>
        <li>Deve contenere almeno un numero.</li>
    </ul>
	<c:if test="${not empty errorPassword}">
    <div class="alert theme-danger" role="alert">
        <p><c:out value="${errorPassword}"/></p>
    </div>
    <c:remove var="errorPassword" scope="session"/>
</c:if>
	<form 
		id="changePasswordForm" 
		name="changePasswordForm" 
		method="POST" 
		action="${pageContext.request.contextPath}/user/doChangePassword"
	>	
	
		<div class="mb-4">
			<label for="password" class="form-label fw-semibold">
                        Nuova password
                    </label>

                    <input
                        name="password"
                        id="password"
                        type="password"
                        class="form-control"
                        placeholder="Inserisci la nuova password"
                        autocomplete="new-password"
                        aria-describedby="passwordHelp"
                        title="La password deve avere almeno 8 caratteri e contenere almeno un numero."
                        required
                    >
                    <div class="strength" data-bs-strength="">
					    <div class="strength-segment"></div>
					    <div class="strength-segment"></div>
					    <div class="strength-segment"></div>
					    <div class="strength-segment"></div>
					  </div>
		</div>	
		
		<div>
			<button type="submit"
                    id="submit"
                    class="btn-solid theme-primary w-100">
                Conferma nuova password
            </button>
		
		</div>
	</form>
</div>
</body>
</html>
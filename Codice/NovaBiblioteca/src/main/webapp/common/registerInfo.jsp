<%@ page contentType="text/html; charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>NovaBiblioteca – Ora anche online!</title>
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <jsp:include page="/fragments/head.jsp"/>
</head>

<body>
<jsp:include page="/fragments/header.jsp"/>


<section id="informazioniRegistrazione" class="container my-5">

    <h1 class="text-center">Registrati al nostro sistema!</h1>
    <h3 class="text-center mb-5">
        La registrazione ti permetterà di accedere al nostro sistema
        di prenotazione copie online!
    </h3>

    <div class="row g-4 align-items-center">

        <!-- Informazioni registrazione -->
        <div class="lg:col-5">
            <div class="card h-100">
                <div class="card-body">
                    <p class="card-text">
                        Per effettuare la registrazione bisogna semplicemente
                        recarsi in biblioteca e richiedere ad uno dei nostri
                        operatori la registrazione.
                        <br><br>
                        Verranno chieste informazioni quali: codice fiscale,
                        e-mail, nome e cognome.
                        <br><br>
                        Nota: In seguito alla registrazione, ti sarà assegnata
                        una password temporanea che dovrai reimpostare
                        durante il primo accesso.
                    </p>
                </div>
            </div>
        </div>

        <!-- Stepper -->
        <div class="lg:col-7">
            <ol class="stepper" aria-label="Passaggi per completare la registrazione">
                <li class="stepper-item">
                    Recarsi in biblioteca portando con sé
                    codice fiscale ed e-mail.
                </li>
                <li class="stepper-item">
                    Richiedere ad uno degli operatori
                    di effettuare la registrazione.
                </li>
                <li class="stepper-item">
                    Seguire le istruzioni dell'operatore.
                </li>
                <li class="stepper-item">
                    Effettuare il login con la password temporanea
                    e reimpostarla.
                </li>
            </ol>
        </div>

    </div>

    <h3 class="text-center mt-5">
        Sei già registrato? Fai
        <a href="${pageContext.request.contextPath}/login">qui</a>
        il login!
    </h3>
    
</section>


<jsp:include page="/fragments/footer.jsp"/>
</body>
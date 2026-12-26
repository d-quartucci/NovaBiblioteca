<%@ page contentType="text/html; charset=UTF-8" %>

<footer class="mt-auto border-top py-4">
    <div class="container">
        <div class="row gy-3">

            <div class="col-md-8">
                <p class="mb-1">
                    <strong>NovaBiblioteca</strong>:
                    i tuoi servizi di biblioteca online.
                </p>
            </div>

            <div class="col-md-4">
                <h2 class="h6">Link utili</h2>

                <ul class="list-unstyled mb-0">
                    <li>
                        <a href="${pageContext.request.contextPath}/home">
                            Home
                        </a>
                    </li>

                    <li>
                        <a href="${pageContext.request.contextPath}/catalog">
                            Catalogo
                        </a>
                    </li>
                </ul>
            </div>

        </div>

        <div class="border-top mt-3 pt-3">
            <p class="small text-body-secondary mb-0">
                © 2026 NovaBiblioteca – Progetto universitario
            </p>
        </div>
    </div>
</footer>

<jsp:include page="/fragments/scripts.jsp" /> <!-- serve a caricare js prima che il browser termini di leggere il body -->
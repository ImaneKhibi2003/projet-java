<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Mon impact"/>
    <jsp:param name="pageClasse" value="moyen"/>
</jsp:include>

<c:choose>
    <%-- Aucun retrait : invitation à réserver --%>
    <c:when test="${impact.repasSauves == 0}">
        <section class="impact-hero">
            <p class="etiquette-hero">Mon impact</p>
            <div class="grand">0<small>repas sauvé</small></div>
            <p>Votre impact commence ici : chaque panier retiré évite qu'un invendu soit jeté.</p>
            <p><a class="btn btn-orange" href="${pageContext.request.contextPath}/paniers">Voir les paniers disponibles</a></p>
        </section>
    </c:when>

    <c:otherwise>
        <%-- Prochain objectif : 5, 10, 25, 50 puis 100 repas (affichage seulement) --%>
        <c:set var="n" value="${impact.repasSauves}"/>
        <c:choose>
            <c:when test="${n < 5}"><c:set var="objectif" value="5"/></c:when>
            <c:when test="${n < 10}"><c:set var="objectif" value="10"/></c:when>
            <c:when test="${n < 25}"><c:set var="objectif" value="25"/></c:when>
            <c:when test="${n < 50}"><c:set var="objectif" value="50"/></c:when>
            <c:otherwise><c:set var="objectif" value="100"/></c:otherwise>
        </c:choose>
        <c:set var="ratio" value="${n >= objectif ? 100 : n * 100 / objectif}"/>
        <fmt:formatNumber var="pct" value="${ratio}" pattern="0"/>

        <section class="impact-hero">
            <p class="etiquette-hero">Mon impact</p>
            <div class="grand"><c:out value="${n}"/><small>repas sauvé<c:if test="${n > 1}">s</c:if> du gaspillage</small></div>
            <p>Merci ! Chaque panier retiré est un repas qui n'a pas fini à la poubelle.</p>
            <div class="objectif">
                <div class="texte">
                    <span>Objectif : <c:out value="${objectif}"/> repas</span>
                    <span><c:choose>
                        <c:when test="${n >= objectif}">Objectif atteint, bravo !</c:when>
                        <c:otherwise>Plus que <c:out value="${objectif - n}"/> repas</c:otherwise>
                    </c:choose></span>
                </div>
                <div class="barre" role="progressbar" aria-valuemin="0" aria-valuemax="100" aria-valuenow="${pct}"><span style="width:${pct}%"></span></div>
            </div>
        </section>

        <div class="impact-grille">
            <div class="carte impact-carte">
                <div class="icone"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M6 8h12l1 12H5L6 8z"/><path d="M9 8a3 3 0 0 1 6 0"/></svg></div>
                <div><div class="nombre"><fmt:formatNumber value="${impact.kgSauves}" maxFractionDigits="1"/> kg</div><div class="nom">de nourriture sauvée*</div></div>
            </div>
            <div class="carte impact-carte bleu">
                <div class="icone"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M7 18a4 4 0 0 1-.5-7.97A5.5 5.5 0 0 1 17 8.5a4.5 4.5 0 0 1 .5 9.5H7z"/></svg></div>
                <div><div class="nombre"><fmt:formatNumber value="${impact.co2EviteKg}" maxFractionDigits="1"/> kg</div><div class="nom">de CO₂ évité*</div></div>
            </div>
            <div class="carte impact-carte orange">
                <div class="icone"><svg viewBox="0 0 24 24" aria-hidden="true"><circle cx="12" cy="12" r="9"/><path d="M12 7v10M9.5 9.5c0-1 1.2-1.5 2.5-1.5s2.5.6 2.5 1.6-1.2 1.4-2.5 1.8-2.5.8-2.5 1.8 1.2 1.6 2.5 1.6 2.5-.6 2.5-1.6"/></svg></div>
                <div><div class="nombre"><fmt:formatNumber value="${impact.economies}" minFractionDigits="2" maxFractionDigits="2"/> DH</div><div class="nom">d'économies réalisées</div></div>
            </div>
        </div>
    </c:otherwise>
</c:choose>

<p class="hypotheses" style="margin-top:18px;">* Estimations fondées sur des hypothèses, pas sur des mesures :
    <c:out value="${hypotheseKg}"/> kg de nourriture par panier et <c:out value="${hypotheseCo2}"/> kg de CO₂ par kg de nourriture.</p>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

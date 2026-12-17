<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Mes avis"/>
    <jsp:param name="pageClasse" value="moyen"/>
</jsp:include>

<c:if test="${not empty commerce}">
    <h1>Avis &middot; <c:out value="${commerce.nom}"/></h1>

    <div class="carte resume-note">
        <c:choose>
            <c:when test="${noteCommerce.moyenne == null}">
                <p style="margin:0;">Pas encore d'avis. Vos clients peuvent noter votre commerce après le retrait d'un panier.</p>
            </c:when>
            <c:otherwise>
                <div class="grande-note"><fmt:formatNumber value="${noteCommerce.moyenne}" minFractionDigits="1" maxFractionDigits="1"/><small> / 5</small></div>
                <div>
                    <jsp:include page="/WEB-INF/views/layout/_etoiles.jsp">
                        <jsp:param name="pleines" value="${noteCommerce.etoilesPleines}"/>
                    </jsp:include>
                    <div class="doux"><c:out value="${noteCommerce.nombreAvis}"/> avis</div>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <c:forEach items="${avis}" var="a">
        <article class="carte avis">
            <div class="avis-entete">
                <jsp:include page="/WEB-INF/views/layout/_etoiles.jsp">
                    <jsp:param name="pleines" value="${a.note}"/>
                </jsp:include>
                <span class="doux petit">
                    <c:out value="${a.reservation.utilisateur.prenom}"/> &middot;
                    <c:out value="${fn:substring(fn:replace(a.dateEvaluation, 'T', ' '), 0, 10)}"/>
                </span>
            </div>
            <p class="avis-panier doux petit">Panier : <c:out value="${a.reservation.panier.titre}"/></p>
            <c:if test="${not empty a.commentaire}">
                <p class="avis-texte"><c:out value="${a.commentaire}"/></p>
            </c:if>
        </article>
    </c:forEach>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

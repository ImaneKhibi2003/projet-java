<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Mes réservations"/>
    <jsp:param name="pageClasse" value="large"/>
</jsp:include>

<h1>Mes réservations</h1>

<c:if test="${empty reservations}">
    <div class="carte">
        <p style="margin:0;">Vous n'avez aucune réservation.
            <a href="${pageContext.request.contextPath}/paniers">Voir les paniers</a></p>
    </div>
</c:if>

<c:if test="${not empty reservations}">
<div class="tableau-conteneur">
<table>
    <thead>
    <tr>
        <th>Panier</th><th>Commerce</th><th>Qté</th><th>Total</th>
        <th>Retrait jusqu'au</th><th>Statut</th><th>Code de retrait</th><th></th>
    </tr>
    </thead>
    <tbody>
    <c:forEach items="${reservations}" var="r">
        <tr>
            <td>
                <a href="${pageContext.request.contextPath}/panier?id=${r.panier.id}"><c:out value="${r.panier.titre}"/></a><br>
                <small class="doux">réservé le <c:out value="${fn:substring(fn:replace(r.dateReservation, 'T', ' '), 0, 16)}"/></small>
            </td>
            <td>
                <c:out value="${r.panier.commerce.nom}"/><br>
                <small class="doux"><c:out value="${r.panier.commerce.adresse}"/>, <c:out value="${r.panier.commerce.ville}"/></small>
            </td>
            <td><c:out value="${r.quantite}"/></td>
            <td class="nowrap"><fmt:formatNumber value="${r.panier.prixReduit * r.quantite}" minFractionDigits="2" maxFractionDigits="2"/> DH</td>
            <td class="nowrap"><c:out value="${fn:substring(fn:replace(r.panier.dateFinRetrait, 'T', ' '), 0, 16)}"/></td>
            <td>
                <c:choose>
                    <c:when test="${r.statut == 'RESERVEE'}"><span class="badge badge-reservee">Réservée</span></c:when>
                    <c:when test="${r.statut == 'RETIREE'}"><span class="badge badge-retiree">Retirée</span></c:when>
                    <c:when test="${r.statut == 'ANNULEE'}"><span class="badge badge-annulee">Annulée</span></c:when>
                    <c:otherwise><span class="badge badge-expiree">Expirée</span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:choose>
                    <c:when test="${r.statut == 'RESERVEE'}"><span class="code-retrait"><c:out value="${r.codeRetrait}"/></span></c:when>
                    <c:otherwise><span class="code-inactif"><c:out value="${r.codeRetrait}"/></span></c:otherwise>
                </c:choose>
            </td>
            <td>
                <c:if test="${r.statut == 'RESERVEE'}">
                    <form method="post" action="${pageContext.request.contextPath}/client/annuler" class="en-ligne"
                          onsubmit="return confirm('Annuler cette réservation ?');">
                        <input type="hidden" name="reservationId" value="${r.id}">
                        <button type="submit" class="btn btn-danger btn-petit">Annuler</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</div>
<p class="doux">Présentez le code de retrait au commerçant pour récupérer votre panier.</p>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

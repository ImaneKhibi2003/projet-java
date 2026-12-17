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
            <td class="nowrap">
                <c:if test="${r.statut == 'RESERVEE' or r.statut == 'RETIREE'}">
                    <a class="btn btn-secondaire btn-petit" href="${pageContext.request.contextPath}/client/recu?reservationId=${r.id}">Reçu (PDF)</a>
                </c:if>
                <c:if test="${r.statut == 'RESERVEE'}">
                    <form method="post" action="${pageContext.request.contextPath}/client/annuler" class="en-ligne"
                          onsubmit="return confirm('Annuler cette réservation ?');">
                        <input type="hidden" name="reservationId" value="${r.id}">
                        <button type="submit" class="btn btn-danger btn-petit">Annuler</button>
                    </form>
                </c:if>
            </td>
        </tr>
        <c:if test="${r.statut == 'RETIREE'}">
            <c:set var="avis" value="${evaluations[r.id]}"/>
            <tr class="ligne-avis">
                <td colspan="8">
                    <c:choose>
                        <c:when test="${not empty avis}">
                            <span class="doux">Votre avis sur <c:out value="${r.panier.commerce.nom}"/> :</span>
                            <jsp:include page="/WEB-INF/views/layout/_etoiles.jsp">
                                <jsp:param name="pleines" value="${avis.note}"/>
                            </jsp:include>
                            <c:if test="${not empty avis.commentaire}"> <em>&laquo; <c:out value="${avis.commentaire}"/> &raquo;</em></c:if>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/client/evaluer" class="form-avis">
                                <input type="hidden" name="reservationId" value="${r.id}">
                                <label for="note-${r.id}">Notez <c:out value="${r.panier.commerce.nom}"/></label>
                                <select id="note-${r.id}" name="note" style="width:auto;" required>
                                    <option value="5">5 &#9733;&#9733;&#9733;&#9733;&#9733;</option>
                                    <option value="4">4 &#9733;&#9733;&#9733;&#9733;</option>
                                    <option value="3">3 &#9733;&#9733;&#9733;</option>
                                    <option value="2">2 &#9733;&#9733;</option>
                                    <option value="1">1 &#9733;</option>
                                </select>
                                <label for="com-${r.id}" class="visuel-cache">Commentaire</label>
                                <input type="text" id="com-${r.id}" name="commentaire" maxlength="500" placeholder="Commentaire (facultatif)">
                                <button type="submit" class="btn btn-petit">Noter</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:if>
    </c:forEach>
    </tbody>
</table>
</div>
<p class="doux">Présentez le code de retrait au commerçant pour récupérer votre panier.</p>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

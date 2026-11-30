<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Tableau de bord"/>
    <jsp:param name="pageClasse" value="large"/>
</jsp:include>

<c:if test="${not empty commerce}">
    <h1>Tableau de bord &middot; <c:out value="${commerce.nom}"/></h1>

    <div class="stats">
        <div class="carte stat"><div class="valeur"><c:out value="${stats.nbPaniers}"/></div><div class="libelle">Paniers publiés</div></div>
        <div class="carte stat"><div class="valeur"><c:out value="${stats.nbReservations}"/></div><div class="libelle">Réservations reçues</div></div>
        <div class="carte stat accent"><div class="valeur"><fmt:formatNumber value="${stats.chiffreAffaires}" minFractionDigits="2" maxFractionDigits="2"/> DH</div><div class="libelle">Chiffre d'affaires</div></div>
        <div class="carte stat"><div class="valeur"><c:out value="${stats.invendusSauves}"/></div><div class="libelle">Invendus sauvés</div></div>
    </div>

    <div class="actions">
        <a class="btn" href="${pageContext.request.contextPath}/commercant/paniers?action=nouveau">+ Publier un panier</a>
        <a class="btn btn-secondaire" href="${pageContext.request.contextPath}/commercant/retrait">Valider un retrait</a>
    </div>

    <h2>Mes paniers</h2>
    <c:if test="${empty paniers}"><p class="doux">Vous n'avez publié aucun panier.</p></c:if>
    <c:if test="${not empty paniers}">
    <div class="tableau-conteneur">
    <table>
        <thead><tr><th>Titre</th><th>Prix</th><th>Stock</th><th>Retrait jusqu'au</th><th>Statut</th><th></th></tr></thead>
        <tbody>
        <c:forEach items="${paniers}" var="p">
            <tr>
                <td><c:out value="${p.titre}"/></td>
                <td class="nowrap"><span class="prix-barre"><fmt:formatNumber value="${p.prixInitial}" minFractionDigits="2" maxFractionDigits="2"/></span>
                    <fmt:formatNumber value="${p.prixReduit}" minFractionDigits="2" maxFractionDigits="2"/> DH</td>
                <td><c:out value="${p.quantiteRestante}"/> / <c:out value="${p.quantiteTotale}"/></td>
                <td class="nowrap"><c:out value="${fn:substring(fn:replace(p.dateFinRetrait, 'T', ' '), 0, 16)}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${p.statut == 'DISPONIBLE'}"><span class="badge badge-disponible">Disponible</span></c:when>
                        <c:when test="${p.statut == 'EPUISE'}"><span class="badge badge-epuise">Épuisé</span></c:when>
                        <c:otherwise><span class="badge badge-expire">Expiré</span></c:otherwise>
                    </c:choose>
                </td>
                <td class="nowrap">
                    <a class="btn btn-secondaire btn-petit" href="${pageContext.request.contextPath}/commercant/paniers?action=modifier&amp;id=${p.id}">Modifier</a>
                    <form method="post" action="${pageContext.request.contextPath}/commercant/paniers" class="en-ligne"
                          onsubmit="return confirm('Supprimer ce panier ?');">
                        <input type="hidden" name="action" value="supprimer">
                        <input type="hidden" name="id" value="${p.id}">
                        <button type="submit" class="btn btn-danger btn-petit">Supprimer</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>
    </c:if>


    <h2>Réservations reçues</h2>
    <jsp:include page="/WEB-INF/views/commercant/_filtre-reservations.jsp"/>
    <c:if test="${empty reservations}"><p class="doux">Aucune réservation pour le moment.</p></c:if>
    <c:if test="${not empty reservations}">
    <div class="tableau-conteneur">
    <table>
        <thead><tr><th>Date</th><th>Panier</th><th>Client</th><th>Qté</th><th>Code</th><th>Statut</th></tr></thead>
        <tbody>
        <c:forEach items="${reservations}" var="r">
            <tr>
                <td class="nowrap"><c:out value="${fn:substring(fn:replace(r.dateReservation, 'T', ' '), 0, 16)}"/></td>
                <td><c:out value="${r.panier.titre}"/></td>
                <td><c:out value="${r.utilisateur.prenom}"/> <c:out value="${r.utilisateur.nom}"/></td>
                <td><c:out value="${r.quantite}"/></td>
                <td class="mono"><c:out value="${r.codeRetrait}"/></td>
                <td>
                    <c:choose>
                        <c:when test="${r.statut == 'RESERVEE'}"><span class="badge badge-reservee">Réservée</span></c:when>
                        <c:when test="${r.statut == 'RETIREE'}"><span class="badge badge-retiree">Retirée</span></c:when>
                        <c:when test="${r.statut == 'ANNULEE'}"><span class="badge badge-annulee">Annulée</span></c:when>
                        <c:otherwise><span class="badge badge-expiree">Expirée</span></c:otherwise>
                    </c:choose>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>
    </c:if>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

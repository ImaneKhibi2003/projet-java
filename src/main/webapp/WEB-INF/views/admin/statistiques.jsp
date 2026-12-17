<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Statistiques"/>
    <jsp:param name="pageClasse" value="large"/>
</jsp:include>

<h1>Statistiques de la plateforme</h1>

    <div class="stats">
        <div class="carte stat"><div class="valeur"><c:out value="${stats.nbUtilisateurs}"/></div><div class="libelle">Utilisateurs</div></div>
        <div class="carte stat"><div class="valeur"><c:out value="${stats.nbCommerces}"/></div><div class="libelle">Commerces</div></div>
        <div class="carte stat"><div class="valeur"><c:out value="${stats.nbPaniers}"/></div><div class="libelle">Paniers</div></div>
        <div class="carte stat"><div class="valeur"><c:out value="${stats.nbReservations}"/></div><div class="libelle">Réservations</div></div>
        <div class="carte stat"><div class="valeur"><c:out value="${stats.nbRetraits}"/></div><div class="libelle">Retraits</div></div>
        <div class="carte stat accent"><div class="valeur"><fmt:formatNumber value="${stats.chiffreAffairesTotal}" minFractionDigits="2" maxFractionDigits="2"/> DH</div><div class="libelle">Chiffre d'affaires total</div></div>
    </div>

    <c:set var="impactAffiche" value="${statsDetail.impact}" scope="request"/>
    <jsp:include page="/WEB-INF/views/layout/_impact-cartes.jsp"/>

    <jsp:include page="/WEB-INF/views/layout/_graphiques.jsp"/>

    <h2>Réservations des 14 derniers jours</h2>
    <div class="tableau-conteneur"><table>
        <thead><tr><th>Jour</th><th>Réservations</th></tr></thead>
        <tbody>
        <c:forEach items="${statsDetail.jours}" var="jour" varStatus="s">
            <tr><td><c:out value="${jour}"/></td><td><c:out value="${statsDetail.reservationsParJour[s.index]}"/></td></tr>
        </c:forEach>
        </tbody>
    </table></div>

    <h2>Répartition par statut</h2>
    <div class="tableau-conteneur"><table>
        <thead><tr><th>Statut</th><th>Réservations</th></tr></thead>
        <tbody>
        <c:forEach items="${statsDetail.repartitionStatuts}" var="entree">
            <tr><td><c:out value="${entree.key}"/></td><td><c:out value="${entree.value}"/></td></tr>
        </c:forEach>
        </tbody>
    </table></div>

    <h2>Paniers les plus retirés</h2>
    <c:if test="${empty statsDetail.topPaniers}"><p class="doux">Aucun retrait pour le moment.</p></c:if>
    <c:if test="${not empty statsDetail.topPaniers}">
        <div class="tableau-conteneur"><table>
            <thead><tr><th>Panier</th><th>Quantité retirée</th><th>Chiffre d'affaires</th></tr></thead>
            <tbody>
            <c:forEach items="${statsDetail.topPaniers}" var="ligne">
                <tr><td><c:out value="${ligne.titre}"/></td>
                    <td><c:out value="${ligne.quantiteRetiree}"/></td>
                    <td><fmt:formatNumber value="${ligne.chiffreAffaires}" minFractionDigits="2" maxFractionDigits="2"/> DH</td></tr>
            </c:forEach>
            </tbody>
        </table></div>
    </c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

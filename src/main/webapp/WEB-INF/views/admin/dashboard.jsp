<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Administration"/>
    <jsp:param name="pageClasse" value="large"/>
</jsp:include>

<h1>Administration</h1>

<div class="stats">
    <div class="carte stat"><div class="valeur"><c:out value="${stats.nbUtilisateurs}"/></div><div class="libelle">Utilisateurs</div></div>
    <div class="carte stat"><div class="valeur"><c:out value="${stats.nbCommerces}"/></div><div class="libelle">Commerces</div></div>
    <div class="carte stat"><div class="valeur"><c:out value="${stats.nbPaniers}"/></div><div class="libelle">Paniers</div></div>
    <div class="carte stat"><div class="valeur"><c:out value="${stats.nbReservations}"/></div><div class="libelle">Réservations</div></div>
    <div class="carte stat"><div class="valeur"><c:out value="${stats.nbRetraits}"/></div><div class="libelle">Retraits</div></div>
    <div class="carte stat"><div class="valeur"><c:out value="${stats.invendusSauves}"/></div><div class="libelle">Invendus sauvés</div></div>
    <div class="carte stat accent"><div class="valeur"><fmt:formatNumber value="${stats.chiffreAffairesTotal}" minFractionDigits="2" maxFractionDigits="2"/> DH</div><div class="libelle">Chiffre d'affaires</div></div>
</div>

<h2>Utilisateurs</h2>
<div class="actions">
    <a class="btn" href="${pageContext.request.contextPath}/admin/utilisateurs?action=nouveau">+ Nouvel utilisateur</a>
</div>
<jsp:include page="/WEB-INF/views/admin/_filtre-utilisateurs.jsp"/>
<div class="tableau-conteneur">
<table>
    <thead><tr><th>Nom</th><th>Email</th><th>Rôle</th><th>Inscrit le</th><th>Actions</th></tr></thead>
    <tbody>
    <c:forEach items="${utilisateurs}" var="u">
        <c:set var="moi" value="${u.id == sessionScope.utilisateur.id}"/>
        <tr>
            <td><c:out value="${u.prenom}"/> <c:out value="${u.nom}"/>
                <c:if test="${moi}"><small class="doux">(vous)</small></c:if></td>
            <td><c:out value="${u.email}"/></td>
            <td>
                <c:choose>
                    <c:when test="${u.role == 'ADMIN'}"><span class="badge badge-admin">Admin</span></c:when>
                    <c:when test="${u.role == 'COMMERCANT'}"><span class="badge badge-commercant">Commerçant</span></c:when>
                    <c:otherwise><span class="badge badge-client">Client</span></c:otherwise>
                </c:choose>
            </td>
            <td class="nowrap"><c:out value="${fn:substring(fn:replace(u.dateInscription, 'T', ' '), 0, 10)}"/></td>
            <td class="nowrap">
                <a class="btn btn-secondaire btn-petit" href="${pageContext.request.contextPath}/admin/utilisateurs?action=modifier&amp;id=${u.id}">Modifier</a>

                <%-- Un administrateur ne peut ni changer son propre rôle ni se supprimer : contrôles masqués pour lui-même --%>
                <c:if test="${not moi}">
                    <form method="post" action="${pageContext.request.contextPath}/admin/utilisateurs" class="en-ligne">
                        <input type="hidden" name="action" value="role">
                        <input type="hidden" name="id" value="${u.id}">
                        <select name="role" style="width:auto;" aria-label="Nouveau rôle">
                            <option value="CLIENT" <c:if test="${u.role == 'CLIENT'}">selected</c:if>>Client</option>
                            <option value="COMMERCANT" <c:if test="${u.role == 'COMMERCANT'}">selected</c:if>>Commerçant</option>
                            <option value="ADMIN" <c:if test="${u.role == 'ADMIN'}">selected</c:if>>Admin</option>
                        </select>
                        <button type="submit" class="btn btn-secondaire btn-petit">Changer</button>
                    </form>
                    <form method="post" action="${pageContext.request.contextPath}/admin/utilisateurs" class="en-ligne"
                          onsubmit="return confirm('Supprimer cet utilisateur ?');">
                        <input type="hidden" name="action" value="supprimer">
                        <input type="hidden" name="id" value="${u.id}">
                        <button type="submit" class="btn btn-danger btn-petit">Supprimer</button>
                    </form>
                </c:if>
            </td>
        </tr>
    </c:forEach>
    </tbody>
</table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

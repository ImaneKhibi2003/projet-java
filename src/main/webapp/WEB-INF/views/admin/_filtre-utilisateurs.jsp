<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Fragment : recherche des utilisateurs et export CSV (A5.1, A5.2).
     À inclure dans admin/dashboard.jsp, juste au-dessus du tableau des utilisateurs :
     <jsp:include page="/WEB-INF/views/admin/_filtre-utilisateurs.jsp"/>
     Attributs : filtre (valeurs saisies), nbUtilisateursTotal, utilisateurs (liste déjà filtrée).
     Mise en forme : personne B (B5.3). Ne pas changer les noms des champs (q, role). --%>
<form method="get" action="${pageContext.request.contextPath}/admin/dashboard" class="filtres" id="filtres-utilisateurs">
    <div>
        <label for="filtre-q">Recherche</label>
        <input type="search" id="filtre-q" name="q" value="<c:out value='${filtre.q}'/>"
               placeholder="Nom, prénom ou email">
    </div>
    <div>
        <label for="filtre-role">Rôle</label>
        <select id="filtre-role" name="role">
            <option value="">Tous</option>
            <option value="CLIENT" <c:if test="${filtre.role == 'CLIENT'}">selected</c:if>>Client</option>
            <option value="COMMERCANT" <c:if test="${filtre.role == 'COMMERCANT'}">selected</c:if>>Commerçant</option>
            <option value="ADMIN" <c:if test="${filtre.role == 'ADMIN'}">selected</c:if>>Admin</option>
        </select>
    </div>
    <div>
        <button type="submit">Rechercher</button>
        <a href="${pageContext.request.contextPath}/admin/dashboard">Réinitialiser</a>
    </div>
</form>

<%-- Export CSV : mêmes critères que ceux affichés à l'écran --%>
<c:url var="urlExportUtilisateurs" value="/admin/export/utilisateurs">
    <c:param name="q" value="${filtre.q}"/>
    <c:param name="role" value="${filtre.role}"/>
</c:url>
<p><a href="${urlExportUtilisateurs}" class="bouton-export" download>Exporter en CSV</a></p>

<c:if test="${filtre.actif}">
    <p class="resultat-filtre"><c:out value="${utilisateurs.size()}"/> utilisateur(s) sur
        <c:out value="${nbUtilisateursTotal}"/></p>
</c:if>

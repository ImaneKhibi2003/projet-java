<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Fragment : filtre des réservations du commerçant et export CSV (A5.1, A5.2).
     À inclure dans dashboard.jsp, juste au-dessus du tableau des réservations :
     <jsp:include page="/WEB-INF/views/commercant/_filtre-reservations.jsp"/>
     Attributs : filtre (valeurs saisies), nbReservationsTotal, reservations (liste déjà filtrée).
     Mise en forme : personne B (B5.3). Ne pas changer les noms des champs (q, statut, du, au). --%>
<form method="get" action="${pageContext.request.contextPath}/commercant/dashboard" class="carte filtres" id="filtres-reservations">
    <div class="champ">
        <label for="filtre-q">Recherche</label>
        <input type="search" id="filtre-q" name="q" value="<c:out value='${filtre.q}'/>"
               placeholder="Code, client ou panier">
    </div>
    <div class="champ">
        <label for="filtre-statut">Statut</label>
        <select id="filtre-statut" name="statut">
            <option value="">Tous</option>
            <option value="RESERVEE" <c:if test="${filtre.statut == 'RESERVEE'}">selected</c:if>>Réservée</option>
            <option value="RETIREE" <c:if test="${filtre.statut == 'RETIREE'}">selected</c:if>>Retirée</option>
            <option value="ANNULEE" <c:if test="${filtre.statut == 'ANNULEE'}">selected</c:if>>Annulée</option>
            <option value="EXPIREE" <c:if test="${filtre.statut == 'EXPIREE'}">selected</c:if>>Expirée</option>
        </select>
    </div>
    <div class="champ">
        <label for="filtre-du">Du</label>
        <input type="date" id="filtre-du" name="du" value="<c:out value='${filtre.du}'/>">
    </div>
    <div class="champ">
        <label for="filtre-au">Au</label>
        <input type="date" id="filtre-au" name="au" value="<c:out value='${filtre.au}'/>">
    </div>
    <div class="actions" style="margin:0;">
        <button type="submit" class="btn">Filtrer</button>
        <a class="btn btn-lien" href="${pageContext.request.contextPath}/commercant/dashboard">Réinitialiser</a>
    </div>
</form>

<%-- Export CSV : mêmes critères que ceux affichés à l'écran --%>
<c:url var="urlExportReservations" value="/commercant/export/reservations">
    <c:param name="q" value="${filtre.q}"/>
    <c:param name="statut" value="${filtre.statut}"/>
    <c:param name="du" value="${filtre.du}"/>
    <c:param name="au" value="${filtre.au}"/>
</c:url>
<p class="actions"><a href="${urlExportReservations}" class="btn btn-secondaire btn-petit bouton-export" download>&#11015; Exporter en CSV</a></p>

<c:if test="${filtre.actif}">
    <p class="resultat-filtre doux"><c:out value="${reservations.size()}"/> réservation(s) sur
        <c:out value="${nbReservationsTotal}"/></p>
</c:if>

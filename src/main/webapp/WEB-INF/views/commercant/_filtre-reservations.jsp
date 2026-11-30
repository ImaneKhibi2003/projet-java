<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Fragment : formulaire de filtre des réservations du commerçant (A5.1).
     À inclure dans dashboard.jsp, juste au-dessus du tableau des réservations :
     <jsp:include page="/WEB-INF/views/commercant/_filtre-reservations.jsp"/>
     Attributs : filtre (valeurs saisies), nbReservationsTotal, reservations (liste déjà filtrée).
     Mise en forme : personne B (B5.3). Ne pas changer les noms des champs (q, statut, du, au). --%>
<form method="get" action="${pageContext.request.contextPath}/commercant/dashboard" class="filtres" id="filtres-reservations">
    <div>
        <label for="filtre-q">Recherche</label>
        <input type="search" id="filtre-q" name="q" value="<c:out value='${filtre.q}'/>"
               placeholder="Code, client ou panier">
    </div>
    <div>
        <label for="filtre-statut">Statut</label>
        <select id="filtre-statut" name="statut">
            <option value="">Tous</option>
            <option value="RESERVEE" <c:if test="${filtre.statut == 'RESERVEE'}">selected</c:if>>Réservée</option>
            <option value="RETIREE" <c:if test="${filtre.statut == 'RETIREE'}">selected</c:if>>Retirée</option>
            <option value="ANNULEE" <c:if test="${filtre.statut == 'ANNULEE'}">selected</c:if>>Annulée</option>
            <option value="EXPIREE" <c:if test="${filtre.statut == 'EXPIREE'}">selected</c:if>>Expirée</option>
        </select>
    </div>
    <div>
        <label for="filtre-du">Du</label>
        <input type="date" id="filtre-du" name="du" value="<c:out value='${filtre.du}'/>">
    </div>
    <div>
        <label for="filtre-au">Au</label>
        <input type="date" id="filtre-au" name="au" value="<c:out value='${filtre.au}'/>">
    </div>
    <div>
        <button type="submit">Filtrer</button>
        <a href="${pageContext.request.contextPath}/commercant/dashboard">Réinitialiser</a>
    </div>
</form>
<c:if test="${filtre.actif}">
    <p class="resultat-filtre"><c:out value="${reservations.size()}"/> réservation(s) sur
        <c:out value="${nbReservationsTotal}"/></p>
</c:if>

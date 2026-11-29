<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Valider un retrait"/>
    <jsp:param name="pageClasse" value="large"/>
</jsp:include>

<h1>Valider un retrait</h1>

<form method="post" action="${pageContext.request.contextPath}/commercant/retrait" class="carte" style="text-align:center;">
    <label for="codeRetrait" class="etiquette">Code de retrait présenté par le client</label>
    <input type="text" id="codeRetrait" name="codeRetrait" class="code-saisie" maxlength="6" required autofocus
           autocomplete="off" pattern="[A-Za-z0-9]{6}" title="6 caractères (lettres et chiffres)">
    <div class="actions" style="justify-content:center;">
        <button type="submit" class="btn">Valider le retrait</button>
    </div>
</form>

<h2>Retraits d'aujourd'hui</h2>
<c:if test="${empty retraitsDuJour}">
    <p class="doux">Aucun retrait validé aujourd'hui.</p>
</c:if>
<c:if test="${not empty retraitsDuJour}">
    <div class="tableau-conteneur">
    <table>
        <thead><tr><th>Heure</th><th>Code</th><th>Panier</th><th>Qté</th><th>Client</th></tr></thead>
        <tbody>
        <c:forEach items="${retraitsDuJour}" var="t">
            <tr>
                <td><c:out value="${fn:substring(fn:replace(t.dateRetrait, 'T', ' '), 11, 16)}"/></td>
                <td class="mono"><c:out value="${t.reservation.codeRetrait}"/></td>
                <td><c:out value="${t.reservation.panier.titre}"/></td>
                <td><c:out value="${t.reservation.quantite}"/></td>
                <td><c:out value="${t.reservation.utilisateur.prenom}"/> <c:out value="${t.reservation.utilisateur.nom}"/></td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
    </div>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

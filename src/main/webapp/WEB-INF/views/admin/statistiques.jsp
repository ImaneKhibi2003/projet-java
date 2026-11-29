<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Page provisoire (A5.4) : données en tableaux. La personne B ajoute les graphiques et la mise en forme (B5.2, B5.3) --%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Statistiques de la plateforme - Anti-gaspillage</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/layout/nav.jsp"/>
<main>
<h1>Statistiques de la plateforme</h1>
<jsp:include page="/WEB-INF/views/layout/messages.jsp"/>

<h2>Chiffres clés</h2>
<ul>
    <li>Utilisateurs : <strong><c:out value="${stats.nbUtilisateurs}"/></strong></li>
    <li>Commerces : <strong><c:out value="${stats.nbCommerces}"/></strong></li>
    <li>Paniers : <strong><c:out value="${stats.nbPaniers}"/></strong></li>
    <li>Réservations : <strong><c:out value="${stats.nbReservations}"/></strong></li>
    <li>Retraits : <strong><c:out value="${stats.nbRetraits}"/></strong></li>
    <li>Chiffre d'affaires total : <strong><fmt:formatNumber value="${stats.chiffreAffairesTotal}" minFractionDigits="2" maxFractionDigits="2"/> DH</strong></li>
</ul>

<h2>Impact</h2>
<ul>
    <li>Repas sauvés : <strong><c:out value="${statsDetail.impact.repasSauves}"/></strong></li>
    <li>Nourriture sauvée (estimation) : <strong><fmt:formatNumber value="${statsDetail.impact.kgSauves}" maxFractionDigits="1"/> kg</strong></li>
    <li>CO2 évité (estimation) : <strong><fmt:formatNumber value="${statsDetail.impact.co2EviteKg}" maxFractionDigits="1"/> kg</strong></li>
    <li>Économies réalisées par les clients : <strong><fmt:formatNumber value="${statsDetail.impact.economies}" minFractionDigits="2" maxFractionDigits="2"/> DH</strong></li>
</ul>
<p><small>Estimations basées sur des hypothèses : <c:out value="${hypotheseKg}"/> kg de nourriture par panier et
    <c:out value="${hypotheseCo2}"/> kg de CO2 par kg de nourriture.</small></p>

<h2>Réservations des 14 derniers jours</h2>
<table>
    <thead><tr><th>Jour</th><th>Réservations</th></tr></thead>
    <tbody>
    <c:forEach items="${statsDetail.jours}" var="jour" varStatus="s">
        <tr><td><c:out value="${jour}"/></td><td><c:out value="${statsDetail.reservationsParJour[s.index]}"/></td></tr>
    </c:forEach>
    </tbody>
</table>

<h2>Répartition par statut</h2>
<table>
    <thead><tr><th>Statut</th><th>Réservations</th></tr></thead>
    <tbody>
    <c:forEach items="${statsDetail.repartitionStatuts}" var="entree">
        <tr><td><c:out value="${entree.key}"/></td><td><c:out value="${entree.value}"/></td></tr>
    </c:forEach>
    </tbody>
</table>

<h2>Paniers les plus retirés</h2>
<c:if test="${empty statsDetail.topPaniers}"><p>Aucun retrait pour le moment.</p></c:if>
<c:if test="${not empty statsDetail.topPaniers}">
    <table>
        <thead><tr><th>Panier</th><th>Commerce</th><th>Quantité retirée</th><th>Chiffre d'affaires</th></tr></thead>
        <tbody>
        <c:forEach items="${statsDetail.topPaniers}" var="ligne">
            <tr><td><c:out value="${ligne.titre}"/></td>
                <td><c:out value="${ligne.commerce}"/></td>
                <td><c:out value="${ligne.quantiteRetiree}"/></td>
                <td><fmt:formatNumber value="${ligne.chiffreAffaires}" minFractionDigits="2" maxFractionDigits="2"/> DH</td></tr>
        </c:forEach>
        </tbody>
    </table>
</c:if>
</main>
</body>
</html>

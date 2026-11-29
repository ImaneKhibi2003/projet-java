<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Page provisoire (A5.4). La personne B la met en forme (B5.3) --%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mon impact - Anti-gaspillage</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/layout/nav.jsp"/>
<main>
<h1>Mon impact</h1>
<jsp:include page="/WEB-INF/views/layout/messages.jsp"/>

<c:choose>
    <c:when test="${impact.repasSauves == 0}">
        <p>Vous n'avez pas encore retiré de panier. Réservez-en un pour commencer à agir !
            <a href="${pageContext.request.contextPath}/paniers">Voir les paniers</a></p>
    </c:when>
    <c:otherwise>
        <ul>
            <li>Paniers sauvés : <strong><c:out value="${impact.repasSauves}"/></strong></li>
            <li>Nourriture sauvée (estimation) : <strong><fmt:formatNumber value="${impact.kgSauves}" maxFractionDigits="1"/> kg</strong></li>
            <li>CO2 évité (estimation) : <strong><fmt:formatNumber value="${impact.co2EviteKg}" maxFractionDigits="1"/> kg</strong></li>
            <li>Vous avez économisé : <strong><fmt:formatNumber value="${impact.economies}" minFractionDigits="2" maxFractionDigits="2"/> DH</strong></li>
        </ul>
    </c:otherwise>
</c:choose>
<p><small>Estimations basées sur des hypothèses : <c:out value="${hypotheseKg}"/> kg de nourriture par panier et
    <c:out value="${hypotheseCo2}"/> kg de CO2 par kg de nourriture.</small></p>
</main>
</body>
</html>

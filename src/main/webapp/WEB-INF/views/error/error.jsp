<%@ page contentType="text/html;charset=UTF-8" language="java" isELIgnored="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Page d'erreur générique (B4.10). Volontairement sans menu : elle doit s'afficher même si la session pose problème.
     Attributs fournis par ErrorServlet : codeErreur, titreErreur, messageErreur, referenceErreur, lienRetour, libelleRetour --%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${codeErreur}"/> - <c:out value="${titreErreur}"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="page-erreur">
    <div class="code"><c:out value="${codeErreur}"/></div>
    <h1><c:out value="${titreErreur}"/></h1>
    <p class="message"><c:out value="${messageErreur}"/></p>
    <c:if test="${not empty referenceErreur}">
        <p class="doux">Référence de l'incident : <strong class="mono"><c:out value="${referenceErreur}"/></strong></p>
    </c:if>
    <p style="margin-top:30px;">
        <a class="btn" href="<c:out value='${lienRetour}'/>"><c:out value="${libelleRetour}"/></a>
    </p>
</div>
</body>
</html>

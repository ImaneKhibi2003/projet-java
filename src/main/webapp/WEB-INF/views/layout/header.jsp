<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  En-tête commun (B4.1). Usage dans une page :
    <jsp:include page="/WEB-INF/views/layout/header.jsp">
        <jsp:param name="pageTitre" value="Paniers disponibles"/>
        <jsp:param name="pageClasse" value="large"/>     (facultatif : etroit | moyen | large)
    </jsp:include>
    ... contenu ...
    <jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
  Il ouvre <html>, <head>, <body>, le menu, les messages flash et <main>.
--%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${param.pageTitre}"/> - Anti-gaspillage</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<jsp:include page="/WEB-INF/views/layout/nav.jsp"/>
<main class="conteneur <c:out value='${param.pageClasse}'/>">
<jsp:include page="/WEB-INF/views/layout/messages.jsp"/>

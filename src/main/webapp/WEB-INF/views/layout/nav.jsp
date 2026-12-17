<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  Menu principal (B4.1 et B4.12 : contrôle d'accès dans l'interface).
  Chaque lien n'est affiché que pour le rôle qui y a accès ; la vraie protection
  reste celle d'AuthFilter côté serveur.
--%>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="role" value="${sessionScope.utilisateur.role}"/>
<%-- URL réellement demandée (après un forward vers la JSP, requestURI donnerait le chemin de la JSP) --%>
<c:set var="uri" value="${empty requestScope['jakarta.servlet.forward.request_uri'] ? pageContext.request.requestURI : requestScope['jakarta.servlet.forward.request_uri']}"/>
<header class="menu">
    <nav class="menu-interieur" aria-label="Navigation principale">
        <a class="marque" href="${ctx}/">Anti-gaspillage</a>
        <a href="${ctx}/paniers" class="${uri.endsWith('/paniers') ? 'actif' : ''}">Paniers</a>

        <c:if test="${role == 'CLIENT'}">
            <a href="${ctx}/client/reservations" class="${uri.contains('/client/reservations') ? 'actif' : ''}">Mes réservations</a>
            <a href="${ctx}/client/impact" class="${uri.contains('/client/impact') ? 'actif' : ''}">Mon impact</a>
        </c:if>
        <c:if test="${role == 'COMMERCANT'}">
            <a href="${ctx}/commercant/dashboard" class="${uri.contains('/commercant/dashboard') ? 'actif' : ''}">Tableau de bord</a>
            <a href="${ctx}/commercant/statistiques" class="${uri.contains('/commercant/statistiques') ? 'actif' : ''}">Statistiques</a>
            <a href="${ctx}/commercant/avis" class="${uri.contains('/commercant/avis') ? 'actif' : ''}">Mes avis</a>
            <a href="${ctx}/commercant/paniers?action=nouveau">Publier</a>
            <a href="${ctx}/commercant/retrait" class="${uri.contains('/commercant/retrait') ? 'actif' : ''}">Retraits</a>
        </c:if>
        <c:if test="${role == 'ADMIN'}">
            <a href="${ctx}/admin/dashboard" class="${uri.contains('/admin/dashboard') ? 'actif' : ''}">Administration</a>
            <a href="${ctx}/admin/statistiques" class="${uri.contains('/admin/statistiques') ? 'actif' : ''}">Statistiques</a>
            <a href="${ctx}/admin/utilisateurs?action=nouveau">Nouvel utilisateur</a>
        </c:if>

        <span class="droite">
            <c:choose>
                <c:when test="${not empty sessionScope.utilisateur}">
                    <span class="utilisateur">
                        <c:out value="${sessionScope.utilisateur.prenom}"/>
                        <span class="role"><c:out value="${role}"/></span>
                    </span>
                    <a href="${ctx}/logout">Déconnexion</a>
                </c:when>
                <c:otherwise>
                    <a href="${ctx}/login">Connexion</a>
                    <a href="${ctx}/register">Inscription</a>
                </c:otherwise>
            </c:choose>
        </span>
    </nav>
</header>

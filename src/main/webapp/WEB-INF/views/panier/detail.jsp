<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="${panier.titre}"/>
    <jsp:param name="pageClasse" value="moyen"/>
</jsp:include>

<p><a href="${pageContext.request.contextPath}/paniers">&laquo; Retour à la liste</a></p>

<div class="carte">
    <h1 style="margin-top:0;"><c:out value="${panier.titre}"/></h1>

    <p>
        <span class="prix-barre"><fmt:formatNumber value="${panier.prixInitial}" minFractionDigits="2" maxFractionDigits="2"/> DH</span>
        <span class="prix" style="font-size:1.6rem;"><fmt:formatNumber value="${panier.prixReduit}" minFractionDigits="2" maxFractionDigits="2"/> DH</span>
        <span class="remise">-<fmt:formatNumber value="${(1 - panier.prixReduit / panier.prixInitial) * 100}" maxFractionDigits="0"/>%</span>
    </p>

    <c:if test="${not empty panier.description}">
        <p><c:out value="${panier.description}"/></p>
    </c:if>

    <table class="fiche">
        <tr><td>Commerce</td><td><strong><c:out value="${panier.commerce.nom}"/></strong>
            <c:choose>
                <c:when test="${noteCommerce.moyenne == null}"><span class="doux petit">&middot; Pas encore d'avis</span></c:when>
                <c:otherwise>
                    <jsp:include page="/WEB-INF/views/layout/_etoiles.jsp">
                        <jsp:param name="pleines" value="${noteCommerce.etoilesPleines}"/>
                    </jsp:include>
                    <span class="petit"><fmt:formatNumber value="${noteCommerce.moyenne}" minFractionDigits="1" maxFractionDigits="1"/> / 5
                        <span class="doux">(<c:out value="${noteCommerce.nombreAvis}"/> avis)</span></span>
                </c:otherwise>
            </c:choose>
        </td></tr>
        <tr><td>Adresse</td><td><c:out value="${panier.commerce.adresse}"/>, <c:out value="${panier.commerce.ville}"/></td></tr>
        <c:if test="${not empty panier.commerce.telephone}">
            <tr><td>Téléphone</td><td><c:out value="${panier.commerce.telephone}"/></td></tr>
        </c:if>
        <tr><td>Catégorie</td><td><c:out value="${panier.categorie}"/></td></tr>
        <tr><td>Retrait</td>
            <td>du <c:out value="${fn:substring(fn:replace(panier.dateDebutRetrait, 'T', ' '), 0, 16)}"/>
                au <c:out value="${fn:substring(fn:replace(panier.dateFinRetrait, 'T', ' '), 0, 16)}"/></td></tr>
        <tr><td>Disponibilité</td>
            <td><strong><c:out value="${panier.quantiteRestante}"/></strong> sur
                <c:out value="${panier.quantiteTotale}"/> restant(s)</td></tr>
    </table>

    <div class="bloc-reservation">
        <c:choose>
            <c:when test="${reservable}">
                <form method="post" action="${pageContext.request.contextPath}/client/reserver" class="en-ligne">
                    <input type="hidden" name="panierId" value="${panier.id}">
                    <label for="quantite" class="etiquette" style="margin:0;">Quantité</label>
                    <select id="quantite" name="quantite" style="width:auto;">
                        <c:forEach begin="1" end="${maxQuantite}" var="q">
                            <option value="${q}">${q}</option>
                        </c:forEach>
                    </select>
                    <button type="submit" class="btn">Réserver</button>
                </form>
            </c:when>
            <c:otherwise>
                <button type="button" class="btn" disabled>Réserver</button>
                <span class="motif"><c:out value="${messageReservation}"/></span>
                <%-- Un visiteur non connecté peut se connecter ; un commerçant ou un admin ne voit pas de bouton --%>
                <c:if test="${empty sessionScope.utilisateur}">
                    <a class="btn btn-secondaire btn-petit" href="${pageContext.request.contextPath}/login">Se connecter</a>
                </c:if>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

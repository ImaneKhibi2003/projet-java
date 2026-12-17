<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Paniers disponibles"/>
    <jsp:param name="pageClasse" value="large"/>
</jsp:include>

<h1>Paniers disponibles</h1>

<form method="get" action="${pageContext.request.contextPath}/paniers" class="carte filtres">
    <div class="champ">
        <label for="categorie">Catégorie</label>
        <select id="categorie" name="categorie">
            <option value="">Toutes</option>
            <c:forEach items="${categories}" var="cat">
                <option value="<c:out value='${cat}'/>" <c:if test="${cat == categorie}">selected</c:if>>
                    <c:out value="${cat}"/></option>
            </c:forEach>
        </select>
    </div>
    <div class="champ">
        <label for="prixMax">Prix maximum (DH)</label>
        <input type="number" id="prixMax" name="prixMax" min="0" step="0.01" value="<c:out value='${prixMaxSaisi}'/>">
    </div>
    <div class="champ">
        <label for="tri">Trier par</label>
        <select id="tri" name="tri">
            <option value="date" <c:if test="${tri == 'date'}">selected</c:if>>Fin de retrait la plus proche</option>
            <option value="prix" <c:if test="${tri == 'prix'}">selected</c:if>>Prix croissant</option>
        </select>
    </div>
    <div class="champ">
        <label for="q">Recherche</label>
        <input type="search" id="q" name="q" value="<c:out value='${q}'/>" placeholder="Croissants, boulangerie…">
    </div>
    <div class="champ">
        <label for="ville">Ville</label>
        <select id="ville" name="ville">
            <option value="">Toutes</option>
            <c:forEach items="${villes}" var="v">
                <option value="<c:out value='${v}'/>" <c:if test="${v == ville}">selected</c:if>><c:out value="${v}"/></option>
            </c:forEach>
        </select>
    </div>
    <button type="submit" class="btn">Filtrer</button>
    <a class="btn btn-lien" href="${pageContext.request.contextPath}/paniers">Réinitialiser</a>
</form>

<p class="doux"><c:out value="${total}"/> panier(s) trouvé(s)</p>

<c:if test="${empty paniers}">
    <div class="carte"><p style="margin:0;">Aucun panier ne correspond à votre recherche.</p></div>
</c:if>

<div class="grille-paniers">
    <c:forEach items="${paniers}" var="p">
        <article class="carte panier-carte">
            <h3><c:out value="${p.titre}"/></h3>
            <p class="commerce"><c:out value="${p.commerce.nom}"/> &middot; <c:out value="${p.commerce.ville}"/></p>
            <p style="margin:10px 0;">
                <span class="prix-barre"><fmt:formatNumber value="${p.prixInitial}" minFractionDigits="2" maxFractionDigits="2"/> DH</span>
                <span class="prix"><fmt:formatNumber value="${p.prixReduit}" minFractionDigits="2" maxFractionDigits="2"/> DH</span>
                <span class="remise">-<fmt:formatNumber value="${(1 - p.prixReduit / p.prixInitial) * 100}" maxFractionDigits="0"/>%</span>
            </p>
            <p class="doux" style="margin:2px 0;">Reste : <strong><c:out value="${p.quantiteRestante}"/></strong>
                sur <c:out value="${p.quantiteTotale}"/></p>
            <p class="doux petit" style="margin:2px 0;">Retrait jusqu'au
                <c:out value="${fn:substring(fn:replace(p.dateFinRetrait, 'T', ' '), 0, 16)}"/></p>
            <div class="pied-carte">
                <a class="btn btn-petit" href="${pageContext.request.contextPath}/panier?id=${p.id}">Voir le détail</a>
            </div>
        </article>
    </c:forEach>
</div>

<c:if test="${nbPages > 1}">
    <nav class="pagination" aria-label="Pagination">
        <c:if test="${page > 1}">
            <a href="${pageContext.request.contextPath}/paniers?<c:out value='${filtres}'/>&amp;page=${page - 1}">&laquo; Précédent</a>
        </c:if>
        <c:forEach begin="1" end="${nbPages}" var="i">
            <c:choose>
                <c:when test="${i == page}"><strong>${i}</strong></c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/paniers?<c:out value='${filtres}'/>&amp;page=${i}">${i}</a>
                </c:otherwise>
            </c:choose>
        </c:forEach>
        <c:if test="${page < nbPages}">
            <a href="${pageContext.request.contextPath}/paniers?<c:out value='${filtres}'/>&amp;page=${page + 1}">Suivant &raquo;</a>
        </c:if>
    </nav>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

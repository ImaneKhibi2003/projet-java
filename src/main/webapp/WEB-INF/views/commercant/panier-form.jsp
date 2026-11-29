<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titrePage" value="${modeEdition ? 'Modifier le panier' : 'Publier un panier'}"/>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="${titrePage}"/>
    <jsp:param name="pageClasse" value="moyen"/>
</jsp:include>

<h1><c:out value="${titrePage}"/></h1>

<form method="post" action="${pageContext.request.contextPath}/commercant/paniers" novalidate class="carte">
    <input type="hidden" name="action" value="enregistrer">
    <c:if test="${modeEdition}">
        <input type="hidden" name="id" value="<c:out value='${panier.id}'/>">
    </c:if>

    <div class="champ">
        <label for="titre">Titre</label>
        <input type="text" id="titre" name="titre" maxlength="150" value="<c:out value='${panier.titre}'/>">
        <c:if test="${not empty erreurs.titre}"><span class="erreur"><c:out value="${erreurs.titre}"/></span></c:if>
    </div>

    <div class="champ">
        <label for="description">Description (facultative)</label>
        <textarea id="description" name="description" rows="3" maxlength="500"><c:out value="${panier.description}"/></textarea>
        <c:if test="${not empty erreurs.description}"><span class="erreur"><c:out value="${erreurs.description}"/></span></c:if>
    </div>

    <div class="champ">
        <label for="categorie">Catégorie</label>
        <input type="text" id="categorie" name="categorie" maxlength="50" value="<c:out value='${panier.categorie}'/>">
        <c:if test="${not empty erreurs.categorie}"><span class="erreur"><c:out value="${erreurs.categorie}"/></span></c:if>
    </div>

    <div class="ligne-champs">
        <div class="champ">
            <label for="prixInitial">Prix initial (DH)</label>
            <input type="number" id="prixInitial" name="prixInitial" min="0" step="0.01" value="<c:out value='${panier.prixInitial}'/>">
            <c:if test="${not empty erreurs.prixInitial}"><span class="erreur"><c:out value="${erreurs.prixInitial}"/></span></c:if>
        </div>
        <div class="champ">
            <label for="prixReduit">Prix réduit (DH)</label>
            <input type="number" id="prixReduit" name="prixReduit" min="0" step="0.01" value="<c:out value='${panier.prixReduit}'/>">
            <c:if test="${not empty erreurs.prixReduit}"><span class="erreur"><c:out value="${erreurs.prixReduit}"/></span></c:if>
        </div>
        <div class="champ">
            <label for="quantiteTotale">Quantité</label>
            <input type="number" id="quantiteTotale" name="quantiteTotale" min="1" step="1" value="<c:out value='${panier.quantiteTotale}'/>">
            <c:if test="${not empty erreurs.quantiteTotale}"><span class="erreur"><c:out value="${erreurs.quantiteTotale}"/></span></c:if>
        </div>
    </div>

    <div class="ligne-champs">
        <div class="champ">
            <label for="dateDebutRetrait">Retrait à partir du</label>
            <input type="datetime-local" id="dateDebutRetrait" name="dateDebutRetrait" value="<c:out value='${panier.dateDebutRetrait}'/>">
            <c:if test="${not empty erreurs.dateDebutRetrait}"><span class="erreur"><c:out value="${erreurs.dateDebutRetrait}"/></span></c:if>
        </div>
        <div class="champ">
            <label for="dateFinRetrait">Retrait jusqu'au</label>
            <input type="datetime-local" id="dateFinRetrait" name="dateFinRetrait" value="<c:out value='${panier.dateFinRetrait}'/>">
            <c:if test="${not empty erreurs.dateFinRetrait}"><span class="erreur"><c:out value="${erreurs.dateFinRetrait}"/></span></c:if>
        </div>
    </div>

    <div class="actions">
        <button type="submit" class="btn">
            <c:choose><c:when test="${modeEdition}">Enregistrer les modifications</c:when><c:otherwise>Publier le panier</c:otherwise></c:choose>
        </button>
        <a class="btn btn-lien" href="${pageContext.request.contextPath}/commercant/dashboard">Annuler</a>
    </div>
</form>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

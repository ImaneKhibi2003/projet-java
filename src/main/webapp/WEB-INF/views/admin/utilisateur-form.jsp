<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:choose>
    <c:when test="${modeEdition}"><c:set var="titrePage" value="Modifier l'utilisateur"/></c:when>
    <c:otherwise><c:set var="titrePage" value="Nouvel utilisateur"/></c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="${titrePage}"/>
    <jsp:param name="pageClasse" value="moyen"/>
</jsp:include>

<h1><c:out value="${titrePage}"/></h1>

<form method="post" action="${pageContext.request.contextPath}/admin/utilisateurs" class="carte">
    <c:choose>
        <c:when test="${modeEdition}">
            <input type="hidden" name="action" value="modifier">
            <input type="hidden" name="id" value="<c:out value='${idEdition}'/>">
        </c:when>
        <c:otherwise>
            <input type="hidden" name="action" value="creer">
        </c:otherwise>
    </c:choose>

    <div class="ligne-champs">
        <div class="champ"><label for="nom">Nom</label>
            <input type="text" id="nom" name="nom" required maxlength="100" value="<c:out value='${valeurs.nom}'/>"></div>
        <div class="champ"><label for="prenom">Prénom</label>
            <input type="text" id="prenom" name="prenom" required maxlength="100" value="<c:out value='${valeurs.prenom}'/>"></div>
    </div>
    <div class="champ"><label for="email">Email</label>
        <input type="email" id="email" name="email" required value="<c:out value='${valeurs.email}'/>"></div>

    <c:if test="${not modeEdition}">
        <div class="champ"><label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required minlength="8">
            <span class="aide">8 caractères minimum.</span></div>

        <div class="champ"><label for="role">Rôle</label>
            <select id="role" name="role" onchange="basculerCommerce()">
                <option value="CLIENT" <c:if test="${valeurs.role == 'CLIENT'}">selected</c:if>>Client</option>
                <option value="COMMERCANT" <c:if test="${valeurs.role == 'COMMERCANT'}">selected</c:if>>Commerçant</option>
                <option value="ADMIN" <c:if test="${valeurs.role == 'ADMIN'}">selected</c:if>>Admin</option>
            </select></div>

        <fieldset id="commerce" style="display:none;">
            <legend>Commerce du commerçant</legend>
            <div class="champ"><label for="commerceNom">Nom du commerce</label>
                <input type="text" id="commerceNom" name="commerceNom" maxlength="150" value="<c:out value='${valeurs.commerceNom}'/>"></div>
            <div class="champ"><label for="commerceAdresse">Adresse</label>
                <input type="text" id="commerceAdresse" name="commerceAdresse" maxlength="255" value="<c:out value='${valeurs.commerceAdresse}'/>"></div>
            <div class="ligne-champs">
                <div class="champ"><label for="commerceVille">Ville</label>
                    <input type="text" id="commerceVille" name="commerceVille" maxlength="100" value="<c:out value='${valeurs.commerceVille}'/>"></div>
                <div class="champ"><label for="commerceCategorie">Catégorie</label>
                    <input type="text" id="commerceCategorie" name="commerceCategorie" maxlength="50" value="<c:out value='${valeurs.commerceCategorie}'/>"></div>
            </div>
            <div class="champ"><label for="commerceTelephone">Téléphone (facultatif)</label>
                <input type="text" id="commerceTelephone" name="commerceTelephone" maxlength="20" value="<c:out value='${valeurs.commerceTelephone}'/>"></div>
        </fieldset>
        <script>
            function basculerCommerce() {
                var role = document.getElementById('role').value;
                document.getElementById('commerce').style.display = (role === 'COMMERCANT') ? 'block' : 'none';
            }
            basculerCommerce();
        </script>
    </c:if>

    <div class="actions">
        <button type="submit" class="btn">
            <c:choose><c:when test="${modeEdition}">Enregistrer</c:when><c:otherwise>Créer l'utilisateur</c:otherwise></c:choose>
        </button>
        <a class="btn btn-lien" href="${pageContext.request.contextPath}/admin/dashboard">Annuler</a>
    </div>
</form>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

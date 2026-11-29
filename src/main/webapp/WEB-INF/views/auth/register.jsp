<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Inscription"/>
    <jsp:param name="pageClasse" value="etroit"/>
</jsp:include>

<div class="carte carte-auth">
    <h1>Créer un compte</h1>
    <form method="post" action="${pageContext.request.contextPath}/register">
        <div class="ligne-champs">
            <div class="champ">
                <label for="nom">Nom</label>
                <input type="text" id="nom" name="nom" value="<c:out value='${nom}'/>" required maxlength="100">
            </div>
            <div class="champ">
                <label for="prenom">Prénom</label>
                <input type="text" id="prenom" name="prenom" value="<c:out value='${prenom}'/>" required maxlength="100">
            </div>
        </div>
        <div class="champ">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" value="<c:out value='${email}'/>" required>
        </div>
        <div class="champ">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required minlength="8">
            <span class="aide">8 caractères minimum.</span>
        </div>
        <div class="champ">
            <label for="confirmation">Confirmer le mot de passe</label>
            <input type="password" id="confirmation" name="confirmation" required minlength="8">
        </div>
        <button type="submit" class="btn" style="width:100%;">S'inscrire</button>
    </form>
    <p style="text-align:center;">Déjà inscrit ?
        <a href="${pageContext.request.contextPath}/login">Se connecter</a></p>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

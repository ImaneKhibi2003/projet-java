<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Connexion"/>
    <jsp:param name="pageClasse" value="etroit"/>
</jsp:include>

<div class="carte carte-auth">
    <h1>Connexion</h1>
    <form method="post" action="${pageContext.request.contextPath}/login">
        <div class="champ">
            <label for="email">Email</label>
            <input type="email" id="email" name="email" value="<c:out value='${email}'/>" required autofocus>
        </div>
        <div class="champ">
            <label for="motDePasse">Mot de passe</label>
            <input type="password" id="motDePasse" name="motDePasse" required>
        </div>
        <button type="submit" class="btn" style="width:100%;">Se connecter</button>
    </form>
    <p style="text-align:center;">Pas encore de compte ?
        <a href="${pageContext.request.contextPath}/register">S'inscrire</a></p>
    <div class="comptes-test">
        <strong>Comptes de test</strong> (mot de passe : password123)<br>
        admin@antigaspi.ma &middot; boulangerie@antigaspi.ma &middot; sara@antigaspi.ma
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="pageTitre" value="Accueil"/>
</jsp:include>

<section class="heros">
    <h1>Ne jetons plus, partageons !</h1>
    <p>Des commerces de votre ville vendent leurs invendus à prix réduit.
       Réservez un panier surprise et récupérez-le avant la fermeture.</p>
    <a class="btn btn-orange" href="${pageContext.request.contextPath}/paniers">Voir les paniers disponibles</a>
</section>

<h2>Comment ça marche ?</h2>
<div class="etapes">
    <div class="carte etape"><div class="numero">1</div><h3>Choisissez</h3>
        <p class="doux">Parcourez les paniers publiés par les commerces près de chez vous.</p></div>
    <div class="carte etape"><div class="numero">2</div><h3>Réservez</h3>
        <p class="doux">Connectez-vous et réservez. Vous recevez un code de retrait.</p></div>
    <div class="carte etape"><div class="numero">3</div><h3>Récupérez</h3>
        <p class="doux">Présentez votre code au commerçant pendant la fenêtre de retrait.</p></div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Fragment : cartes d'impact. Attribut requis : "impactAffiche" (ImpactStats) ; hypotheseKg et hypotheseCo2 --%>
<div class="stats">
    <div class="carte stat"><div class="valeur"><c:out value="${impactAffiche.repasSauves}"/></div><div class="libelle">Repas sauvés</div></div>
    <div class="carte stat"><div class="valeur"><fmt:formatNumber value="${impactAffiche.kgSauves}" maxFractionDigits="1"/> kg</div><div class="libelle">Nourriture sauvée*</div></div>
    <div class="carte stat"><div class="valeur"><fmt:formatNumber value="${impactAffiche.co2EviteKg}" maxFractionDigits="1"/> kg</div><div class="libelle">CO₂ évité*</div></div>
    <div class="carte stat accent"><div class="valeur"><fmt:formatNumber value="${impactAffiche.economies}" minFractionDigits="2" maxFractionDigits="2"/> DH</div><div class="libelle">Économies réalisées</div></div>
</div>
<p class="hypotheses">* Estimations fondées sur des hypothèses, pas sur des mesures :
    <c:out value="${hypotheseKg}"/> kg de nourriture par panier et <c:out value="${hypotheseCo2}"/> kg de CO₂ par kg de nourriture.</p>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Fragment : les 3 graphiques Chart.js des statistiques (B5.2). Attribut utilisé : statsDetail.
     Les données sont placées dans des listes cachées (attributs data-*) puis lues par le script :
     ainsi les titres de paniers sont échappés par <c:out> (pas d'injection de script)
     et n'ont jamais d'apostrophes mal codées dans le JavaScript.
     Chart.js est servi en local : /js/chart.umd.min.js (la démo marche sans internet). --%>
<section class="graphiques">
    <div class="carte">
        <h3>Réservations des 14 derniers jours</h3>
        <div class="zone-graphique"><canvas id="graphJours" aria-label="Courbe des réservations par jour"></canvas></div>
    </div>
    <div class="carte">
        <h3>Répartition par statut</h3>
        <div class="zone-graphique"><canvas id="graphStatuts" aria-label="Répartition des réservations par statut"></canvas></div>
    </div>
    <div class="carte graphique-large">
        <h3>Paniers les plus retirés</h3>
        <div class="zone-graphique"><canvas id="graphTop" aria-label="Paniers les plus retirés"></canvas></div>
    </div>
</section>

<ul id="donnees-jours" hidden>
    <c:forEach items="${statsDetail.jours}" var="jour" varStatus="s">
        <li data-label="<c:out value='${jour}'/>" data-valeur="<c:out value='${statsDetail.reservationsParJour[s.index]}'/>"></li>
    </c:forEach>
</ul>
<ul id="donnees-statuts" hidden>
    <c:forEach items="${statsDetail.repartitionStatuts}" var="e">
        <li data-label="<c:out value='${e.key}'/>" data-valeur="<c:out value='${e.value}'/>"></li>
    </c:forEach>
</ul>
<ul id="donnees-top" hidden>
    <c:forEach items="${statsDetail.topPaniers}" var="p">
        <li data-label="<c:out value='${p.titre}'/>" data-valeur="<c:out value='${p.quantiteRetiree}'/>"></li>
    </c:forEach>
</ul>

<script src="${pageContext.request.contextPath}/js/chart.umd.min.js"></script>
<script>
(function () {
    function lire(id) {
        return Array.prototype.map.call(document.querySelectorAll('#' + id + ' li'), function (li) {
            return { label: li.getAttribute('data-label'), valeur: Number(li.getAttribute('data-valeur')) };
        });
    }
    function message(canvasId, texte) {
        var zone = document.getElementById(canvasId).parentNode;
        zone.innerHTML = '<p class="doux">' + texte + '</p>';
    }

    if (typeof Chart === 'undefined') {
        ['graphJours', 'graphStatuts', 'graphTop'].forEach(function (id) {
            message(id, 'Graphique indisponible (Chart.js non chargé). Les tableaux ci-dessous contiennent les mêmes chiffres.');
        });
        return;
    }

    var NOMS_STATUTS = { RESERVEE: 'Réservée', RETIREE: 'Retirée', ANNULEE: 'Annulée', EXPIREE: 'Expirée' };
    // mêmes couleurs que les badges de statut de app.css
    var COULEURS = { RESERVEE: '#1976d2', RETIREE: '#2e7d32', ANNULEE: '#757575', EXPIREE: '#e65100' };

    // 1. Courbe des 14 derniers jours
    var jours = lire('donnees-jours');
    new Chart(document.getElementById('graphJours'), {
        type: 'line',
        data: {
            labels: jours.map(function (j) { return j.label; }),
            datasets: [{ label: 'Réservations', data: jours.map(function (j) { return j.valeur; }),
                         borderColor: '#2e7d32', backgroundColor: 'rgba(46,125,50,.15)', fill: true, tension: 0.3 }]
        },
        options: { maintainAspectRatio: false, plugins: { legend: { display: false } },
                   scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }
    });

    // 2. Anneau des statuts (message si aucune réservation)
    var statuts = lire('donnees-statuts');
    var total = statuts.reduce(function (somme, s) { return somme + s.valeur; }, 0);
    if (total === 0) {
        message('graphStatuts', 'Aucune réservation pour le moment.');
    } else {
        new Chart(document.getElementById('graphStatuts'), {
            type: 'doughnut',
            data: {
                labels: statuts.map(function (s) { return NOMS_STATUTS[s.label] || s.label; }),
                datasets: [{ data: statuts.map(function (s) { return s.valeur; }),
                             backgroundColor: statuts.map(function (s) { return COULEURS[s.label] || '#999'; }) }]
            },
            options: { maintainAspectRatio: false, plugins: { legend: { position: 'bottom' } } }
        });
    }

    // 3. Barres horizontales des paniers les plus retirés (message s'il n'y en a pas)
    var top = lire('donnees-top');
    if (top.length === 0) {
        message('graphTop', 'Aucun retrait pour le moment.');
    } else {
        new Chart(document.getElementById('graphTop'), {
            type: 'bar',
            data: {
                labels: top.map(function (p) { return p.label; }),
                datasets: [{ label: 'Quantité retirée', data: top.map(function (p) { return p.valeur; }),
                             backgroundColor: '#ff9800' }]
            },
            options: { indexAxis: 'y', maintainAspectRatio: false, plugins: { legend: { display: false } },
                       scales: { x: { beginAtZero: true, ticks: { precision: 0 } } } }
        });
    }
})();
</script>

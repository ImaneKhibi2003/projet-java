# Étape 5 : tes tâches (Houda, personne B)

**Période : du 30 novembre au 6 décembre.** Point de contrôle : **démonstration intermédiaire de la version 2 le 6 décembre**.

L'étape 5 ajoute à l'application : des **statistiques avec graphiques**, la **recherche et les filtres**, des **exports CSV et PDF**, et une **fonctionnalité propre au sujet** (les avis sur les commerces et l'impact écologique).

> Avant de commencer, mets ta branche à jour :
> ```
> git checkout main
> git pull origin main
> git checkout feature/houda
> git merge main
> ./mvnw clean test
> ```
> Tous les tests doivent être verts avant que tu écrives la moindre ligne.

---

## 1. Répartition de l'étape 5

Chacune de nous prend des fonctionnalités **complètes** (données, logique, pages), pour que chacune puisse les expliquer en entier à la soutenance.

| | Imane (A) | Houda (B) |
|---|---|---|
| **Statistiques** | Calcul des données (14 derniers jours, statuts, top paniers, impact), pages `/commercant/statistiques`, `/admin/statistiques`, `/client/impact` en tableaux | **Graphiques** (Chart.js) dans ces trois pages |
| **Recherche et filtres** | Mot-clé et ville dans le catalogue, filtres du tableau de bord commerçant, recherche des utilisateurs côté admin | Mise en forme des formulaires de filtre |
| **Exports** | CSV des réservations (commerçant) et des utilisateurs (admin), reçu PDF d'une réservation (client) | Mise en forme des boutons et liens d'export |
| **Fonctionnalité du sujet** | Impact écologique (calcul) | **Avis et notes sur les commerces** : de bout en bout |
| **Qualité et soutenance** | Tests et contrat d'interface | Tests de tes fonctionnalités, documents de conception, **présentation de la soutenance** |

**Ce qui est déjà fait côté Imane** (à récupérer dans `main` avant de travailler sur les graphiques) : les statistiques (données et pages provisoires en tableaux). Elle te prévient quand c'est fusionné.

---

## 2. Qui modifie quel fichier (pour éviter les conflits Git)

Quand vous modifiez toutes les deux le même fichier, Git peut signaler un conflit. Voici qui est propriétaire de quoi pendant l'étape 5. **Ne modifie pas les fichiers d'Imane** : demande-lui plutôt.

| Fichiers de **Houda** | Fichiers d'**Imane** |
|---|---|
| `layout/nav.jsp` (**tous** les nouveaux liens du menu) | `PanierListServlet`, `panier/list.jsp` (filtres du catalogue) |
| `reservation/mes.jsp`, `MesReservationsServlet` (avis) | `CommercantDashboardServlet`, `commercant/dashboard.jsp` (filtres, export) |
| `panier/detail.jsp`, `PanierDetailServlet` (note du commerce) | `AdminDashboardServlet`, `admin/dashboard.jsp` (recherche, export) |
| `css/app.css` | Nouveaux servlets d'export CSV et PDF |
| Tout ce qui concerne les **avis** (nouveaux fichiers) | `StatsService` et les classes de `service.dto` (statistiques) |
| Les graphiques dans les pages de statistiques (**après** la fusion d'Imane) | |

Les trois pages de statistiques sont créées par Imane (en tableaux). **Tu les modifies après sa fusion dans `main`**, jamais avant.

**Nouveaux liens à ajouter dans `nav.jsp`** (c'est toi qui le fais, pour que le menu reste cohérent) :

| Rôle | Libellé | URL |
|---|---|---|
| Commerçant | Statistiques | `/commercant/statistiques` |
| Commerçant | Mes avis | `/commercant/avis` |
| Admin | Statistiques | `/admin/statistiques` |
| Client | Mon impact | `/client/impact` |

---

## 3. Calendrier conseillé

| Jour | Imane | Houda |
|---|---|---|
| **Lun 30 nov** | Statistiques fusionnées dans `main` | Mise à jour de la branche, **B5.1** : DAO et service des avis, avec tests |
| **Mar 1 déc** | Recherche et filtres | **B5.1** : servlet et pages des avis |
| **Mer 2 déc** | Export CSV | **B5.1** : note affichée sur le détail d'un panier, page « Mes avis » du commerçant |
| **Jeu 3 déc** | Reçu PDF | **B5.2** : graphiques |
| **Ven 4 déc** | Tests et contrat | **B5.3** : mise en forme des nouvelles pages |
| **Sam 5 déc** | Intégration complète, correction des bugs | **B5.4** : documents de conception et présentation |
| **Dim 6 déc** | **Démonstration de la version 2** | |

**1 commit minimum par jour.** Plusieurs petits commits valent mieux qu'un gros. Format : `[E5] description courte`.

---

## 4. B5.1 : Avis et notes sur les commerces (de bout en bout)

**Principe :** après avoir retiré son panier, un client note le commerce de 1 à 5 et peut laisser un commentaire. La note moyenne s'affiche sur la page du panier, et le commerçant voit la liste de ses avis.

L'entité `Evaluation` et la table `evaluation` **existent déjà** (voir `Evaluation.java` et `schema.sql`) : une évaluation est liée à une réservation (une seule par réservation), avec `note` (1 à 5), `commentaire` (500 caractères maximum) et `dateEvaluation` (automatique). `data.sql` contient déjà un avis : celui de Sara sur la réservation 2.

### 4.1 `EvaluationDao` (packages `dao` et `dao.impl`)

Interface (même style que `ReservationDao`) :

```java
public interface EvaluationDao extends CrudDao<Evaluation, Long> {
    Optional<Evaluation> findByReservation(Long reservationId);
    List<Evaluation> findByCommerce(Long commerceId);        // plus récentes d'abord
    List<Evaluation> findByUtilisateur(Long utilisateurId);  // avis déjà donnés par un client
    Double averageNoteByCommerce(Long commerceId);           // null s'il n'y a aucun avis
    long countByCommerce(Long commerceId);
}
```

Implémentation `EvaluationDaoImpl extends AbstractJpaDao<Evaluation>` : inspire-toi de `ReservationDaoImpl`. Pour que les pages puissent afficher la réservation, le panier, le commerce et le client sans erreur de chargement tardif (`LazyInitializationException`), utilise les jointures :

```java
private static final String FETCH =
    "join fetch e.reservation r join fetch r.panier p join fetch p.commerce join fetch r.utilisateur";
```

Requêtes utiles (JPQL) : `where p.commerce.id = :id order by e.dateEvaluation desc` pour les avis d'un commerce ; `select avg(e.note) from Evaluation e where e.reservation.panier.commerce.id = :id` pour la moyenne.

**Tests** (`EvaluationDaoTest extends AbstractDaoTest`, package `com.antigaspi.dao`, comme les autres tests de DAO) :
- `findByReservation(2)` trouve l'avis de Sara (note 5) ; `findByReservation(3)` est vide ;
- `findByCommerce(1)` retourne 1 avis, `findByCommerce(2)` aucun ;
- `averageNoteByCommerce(1)` vaut 5.0, `averageNoteByCommerce(2)` est `null` ;
- `countByCommerce(1)` vaut 1 ;
- `save` crée un avis avec une date automatique ;
- une deuxième évaluation sur la même réservation est refusée par la base (`PersistenceException`).

### 4.2 `EvaluationService` et `NoteCommerce` (packages `service`, `service.impl`, `service.dto`)

```java
public interface EvaluationService {
    Evaluation evaluer(Long clientId, Long reservationId, int note, String commentaire);
    List<Evaluation> listerParCommerce(Long commerceId);
    List<Evaluation> listerParClient(Long clientId);
    NoteCommerce noteCommerce(Long commerceId);
}
```

`NoteCommerce` est une **classe avec getters** (pas un `record` : les JSP de Tomcat 10.1 ne savent pas lire les records) : `getMoyenne()` (`Double`, `null` s'il n'y a aucun avis) et `getNombreAvis()` (`int`).

**Règles de `evaluer`** (dans **une transaction**, `JpaUtil.inTransaction`) et **messages exacts** :

| Condition | Message |
|---|---|
| Réservation inconnue | `Réservation introuvable` |
| La réservation est celle d'un autre client | `Cette réservation ne vous appartient pas` |
| Statut différent de `RETIREE` | `Seule une réservation retirée peut être évaluée` |
| La réservation a déjà un avis | `Vous avez déjà évalué cette réservation` |
| Note hors de 1 à 5 | `La note doit être comprise entre 1 et 5` |
| Commentaire de plus de 500 caractères | `Le commentaire ne peut pas dépasser 500 caractères` |

Le commentaire est nettoyé (`trim`) ; un commentaire vide est enregistré comme `null`. Deux clics rapides sur « Envoyer » ne doivent créer qu'un seul avis : comme dans `RetraitServiceImpl`, rattrape la `PersistenceException` due à la contrainte `UNIQUE`, puis renvoie le message « Vous avez déjà évalué… » si l'avis existe maintenant.

**Tests** (`EvaluationServiceTest`) avec les données de démonstration :
- Karim (id 6) évalue la réservation 3 (retirée) avec 4 : succès ; la moyenne du commerce 2 passe à 4.0 ;
- Sara (id 5) évalue la réservation 2 : « Vous avez déjà évalué… » ;
- Karim évalue la réservation 2 (celle de Sara) : « Cette réservation ne vous appartient pas » ;
- Sara évalue la réservation 1 (en cours) : « Seule une réservation retirée peut être évaluée » ; idem pour la réservation 4 (annulée) ;
- notes 0 et 6 refusées ; commentaire trop long refusé ; commentaire vide → `null` ;
- `noteCommerce(1)` : moyenne 5.0 et 1 avis ; `noteCommerce(2)` avant avis : moyenne `null` et 0 avis ;
- réservation inconnue.

### 4.3 Pages et servlets

| URL | Méthode | Servlet (nouveau) | Page | Paramètres | Attributs fournis |
|---|---|---|---|---|---|
| `/client/evaluer` | POST | `EvaluationServlet` (`web.reservation`) | — (redirige vers `/client/reservations`) | `reservationId`, `note`, `commentaire` | — |
| `/commercant/avis` | GET | `AvisCommercantServlet` (`web.commercant`) | `commercant/avis.jsp` | — | `commerce`, `noteCommerce`, `avis` |

- **`EvaluationServlet`** : copie la structure de `ReservationServlet` (le client est **toujours** celui de la session, jamais un identifiant du formulaire). Succès : message `Merci pour votre avis !`. Erreur métier : `FlashUtil.erreur(...)`. Dans les deux cas, redirection vers `/client/reservations`.
- **`reservation/mes.jsp` et `MesReservationsServlet`** : le servlet ajoute l'attribut `evaluations` (une `Map<Long, Evaluation>` : numéro de réservation → avis déjà donné, construite avec `listerParClient`). Dans la page, pour chaque réservation `RETIREE` :
  - sans avis : un petit formulaire (liste de 1 à 5 + commentaire facultatif + bouton « Noter ») qui envoie en POST vers `/client/evaluer` ;
  - avec avis : affiche la note en étoiles (par exemple ★★★★☆) et le commentaire.
- **`panier/detail.jsp` et `PanierDetailServlet`** : ajoute l'attribut `noteCommerce` ; affiche par exemple « ★ 4,5 / 5 (12 avis) » ou « Pas encore d'avis » si `getMoyenne()` est `null`.
- **`commercant/avis.jsp`** : la note moyenne, puis la liste des avis (note, commentaire, prénom du client, date).
- Ajoute les liens dans `nav.jsp` (voir §2).

**Rappels :** les formulaires qui modifient des données sont en **POST**. Garde `<c:out>` autour de tout texte saisi par un utilisateur (le commentaire en particulier). Les étoiles peuvent se faire avec une boucle `<c:forEach begin="1" end="5">` ou avec les caractères ★ et ☆.

---

## 5. B5.2 : Graphiques (à faire après la fusion des statistiques d'Imane)

Imane crée trois pages : `/commercant/statistiques`, `/admin/statistiques` et `/client/impact` (voir §7 pour les attributs). Elles affichent les données en **tableaux**. Tu y ajoutes des **graphiques** avec **Chart.js**.

**Installer Chart.js en local** (pour que la démo marche sans internet) : télécharge le fichier et mets-le dans `src/main/webapp/js/` :

```
mkdir -p src/main/webapp/js
curl -L -o src/main/webapp/js/chart.umd.min.js https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.js
```

(Sous Windows, ouvre l'adresse dans le navigateur et enregistre le fichier sous ce nom.)

**Graphiques à faire** (commerçant et admin) :

| Graphique | Type | Données |
|---|---|---|
| Réservations des 14 derniers jours | Courbe (`line`) | `statsDetail.jours` et `statsDetail.reservationsParJour` |
| Répartition par statut | Anneau (`doughnut`) | `statsDetail.repartitionStatuts` |
| Paniers les plus retirés | Barres horizontales (`bar`, `indexAxis: 'y'`) | `statsDetail.topPaniers` (titre et `quantiteRetiree`) |

Plus des **cartes de chiffres clés** (nombre de paniers, réservations, chiffre d'affaires, repas sauvés, CO₂ évité, économies). Pour la page « Mon impact » du client : des grandes cartes avec les quatre chiffres de `impact`. Reprends les couleurs des badges de statut de `app.css` pour que le graphique soit cohérent avec le reste.

**Passer les données de la JSP à JavaScript** :

```jsp
<canvas id="graphJours" height="120"></canvas>
<script src="${pageContext.request.contextPath}/js/chart.umd.min.js"></script>
<script>
  const jours = [<c:forEach items="${statsDetail.jours}" var="j" varStatus="s">"<c:out value='${j}'/>"<c:if test="${not s.last}">,</c:if></c:forEach>];
  const parJour = [<c:forEach items="${statsDetail.reservationsParJour}" var="n" varStatus="s">${n}<c:if test="${not s.last}">,</c:if></c:forEach>];

  new Chart(document.getElementById('graphJours'), {
    type: 'line',
    data: { labels: jours, datasets: [{ label: 'Réservations', data: parJour, borderColor: '#2e7d32', tension: 0.3 }] },
    options: { scales: { y: { beginAtZero: true, ticks: { precision: 0 } } } }
  });
</script>
```

Le graphique des statuts se construit de la même façon avec une boucle sur `statsDetail.repartitionStatuts` (`${e.key}` et `${e.value}`). Garde les tableaux d'Imane **sous les graphiques** (utile pour l'accessibilité et pour vérifier les chiffres).

**Pense au cas vide** : un commerce sans réservation ne doit pas faire planter la page (les listes contiennent alors des zéros, jamais `null`). Teste avec `primeur@antigaspi.ma`.

---

## 6. B5.3 : Mise en forme des nouvelles pages

Une fois les fonctionnalités d'Imane fusionnées dans `main`, mets en forme avec `app.css`. Elle ajoute ces éléments avec un style minimal :

| Page | Élément ajouté par Imane |
|---|---|
| `/paniers` | Champ de recherche par mot-clé et par ville |
| `/commercant/dashboard` | Formulaire de filtre des réservations (statut, période, recherche) et bouton « Exporter en CSV » |
| `/admin/dashboard` | Formulaire de recherche des utilisateurs (nom, email, rôle) et bouton « Exporter en CSV » |
| `/client/reservations` | Bouton « Télécharger le reçu (PDF) » sur chaque réservation (Imane ajoute le lien, tu le mets en forme) |

**Règles :** ne change pas les noms des champs de formulaire (`name="..."`) ni les URL ; l'ergonomie doit rester correcte sur mobile (responsive) ; chaque champ a son `<label>` ; contrastes lisibles. Après chaque modification, teste le formulaire pour vérifier qu'il fonctionne toujours.

---

## 7. Ce qu'Imane te fournit (interface entre nos deux parties)

### 7.1 Statistiques (déjà écrites)

| URL | Rôle | Attributs de la page |
|---|---|---|
| `/commercant/statistiques` | Commerçant | `commerce`, `stats`, `statsDetail`, `hypotheseKg`, `hypotheseCo2` |
| `/admin/statistiques` | Admin | `stats`, `statsDetail`, `hypotheseKg`, `hypotheseCo2` |
| `/client/impact` | Client | `impact`, `hypotheseKg`, `hypotheseCo2` |

**Classes (toutes avec getters)** :

| Classe | Getters |
|---|---|
| `StatsDetail` | `getJours()` (14 libellés « jj/mm », du plus ancien au plus récent), `getReservationsParJour()` (14 nombres, même ordre), `getRepartitionStatuts()` (clés `RESERVEE`, `RETIREE`, `ANNULEE`, `EXPIREE`), `getTopPaniers()` (5 lignes au maximum), `getImpact()` |
| `ImpactStats` | `getRepasSauves()`, `getKgSauves()`, `getCo2EviteKg()`, `getEconomies()` (`BigDecimal`) |
| `LigneTopPanier` | `getTitre()`, `getCommerce()`, `getQuantiteRetiree()`, `getChiffreAffaires()` (`BigDecimal`) |
| `StatsCommercant` | `getNbPaniers()`, `getNbReservations()`, `getChiffreAffaires()`, `getInvendusSauves()` |
| `StatsAdmin` | `getNbUtilisateurs()`, `getNbCommerces()`, `getNbPaniers()`, `getNbReservations()`, `getNbRetraits()`, `getChiffreAffairesTotal()`, `getInvendusSauves()` |

**Important :** les chiffres d'impact (kilos et CO₂) sont des **estimations fondées sur des hypothèses** (2 kg de nourriture par panier, 2,5 kg de CO₂ par kg). Chaque page doit l'indiquer en petit sous les chiffres (`hypotheseKg` et `hypotheseCo2` sont fournis). À la soutenance, présente ces valeurs comme des hypothèses, pas comme des mesures.

### 7.2 Recherche, filtres et exports (prévus par Imane, noms fixés dès maintenant)

| Fonction | URL | Paramètres |
|---|---|---|
| Catalogue | `/paniers` | `q` (mot-clé dans le titre, la description ou le nom du commerce), `ville`, en plus de `categorie`, `prixMax`, `tri`, `page` |
| Réservations du commerçant | `/commercant/dashboard` | `statut`, `du`, `au` (dates `aaaa-mm-jj`), `q` (code, client ou panier) |
| Utilisateurs (admin) | `/admin/dashboard` | `q` (nom ou email), `role` |
| Export CSV commerçant | `/commercant/export/reservations` | mêmes paramètres que le tableau de bord |
| Export CSV admin | `/admin/export/utilisateurs` | mêmes paramètres que le tableau de bord admin |
| Reçu PDF | `/client/recu?reservationId=ID` | `reservationId` |

Imane t'indique par message quand chacune est fusionnée dans `main`.

---

## 8. B5.4 : Conception et soutenance

### 8.1 Mise à jour des documents de conception (dans `docs/`)

- **Cas d'utilisation** : ajoute les cas **noter un commerce**, **consulter les statistiques**, **consulter son impact**, **rechercher et filtrer**, **exporter des données** (CSV, PDF) ; mets à jour `cas-utilisation.puml`, le `.png` et `cas-utilisation-descriptions.md` (préconditions, scénario nominal, scénarios alternatifs, postconditions).
- **Diagramme de classes** (`diagramme-classes.drawio`) : vérifie qu'il correspond au code final et ajoute `Evaluation` avec ses attributs si besoin. Exporte `diagramme-classes.png`.
- **Parcours utilisateur** : ajoute le passage « le client note le commerce après le retrait ».
- **README** : ajoute dans « Fonctionnalités » les avis, les statistiques avec graphiques, les filtres et les exports.

### 8.2 Présentation de la soutenance (10 diapositives au maximum)

Plan conseillé :

1. Titre, équipe, sujet
2. Le problème et l'objectif du projet
3. Les acteurs et les cas d'utilisation
4. L'architecture (couches : JSP → servlets → services → DAO → base)
5. Le modèle de données (diagramme de classes)
6. Le parcours complet en démonstration (client, commerçant, admin)
7. Les règles métier non triviales : verrou sur le stock, anti-doublon, expiration, double validation de retrait
8. La sécurité : BCrypt, contrôle d'accès par rôle, protection des pages
9. Les fonctionnalités de la version 2 : statistiques et graphiques, filtres, exports, avis
10. Les tests (nombre, couverture) et les perspectives

Prépare aussi **les réponses aux questions individuelles** : chacune doit pouvoir expliquer le code de ses parties sans notes (par exemple pour toi : pourquoi un verrou sur le panier ? comment les avis sont-ils protégés des doublons ? comment passe-t-on les données à Chart.js ?).

---

## 9. Avant de dire « c'est terminé »

- [ ] `./mvnw clean test` : `BUILD SUCCESS`
- [ ] Tu as lancé l'application et essayé chacune de tes fonctionnalités avec les trois rôles
- [ ] Aucune page ne plante avec un commerce ou un client **sans données** (teste avec `primeur@antigaspi.ma`)
- [ ] Pas de `target/` ni de `.idea/` dans tes commits
- [ ] Au moins un commit par jour, dans l'ordre de ton calendrier
- [ ] Ta Pull Request vers `main` est créée, avec une description des fonctionnalités ajoutées
- [ ] Tu as prévenu Imane pour qu'elle relise et fusionne

**En cas de blocage** : écris à Imane avec ce que tu as fait, ce que tu attendais, ce que tu obtiens et le message d'erreur complet (les lignes `Caused by:` en particulier).

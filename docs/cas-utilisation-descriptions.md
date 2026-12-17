# Descriptions des cas d'utilisation — Anti-gaspillage alimentaire

Diagramme associé : [`cas-utilisation.png`](cas-utilisation.png) (source PlantUML : [`cas-utilisation.puml`](cas-utilisation.puml)).
Les messages d'erreur cités sont ceux du [contrat d'interface](contrat-interface.md) §6.

## Acteurs

| Acteur | Rôle |
|---|---|
| **Visiteur** | Personne non connectée : consulte les paniers, peut s'inscrire ou se connecter |
| **Client** (`CLIENT`) | Réserve des paniers, les annule, suit ses réservations |
| **Commerçant** (`COMMERCANT`) | Possède un commerce, publie ses paniers, valide les retraits, suit ses statistiques |
| **Administrateur** (`ADMIN`) | Gère les comptes, suit les statistiques globales |
| **Utilisateur connecté** | Acteur générique dont héritent Client, Commerçant et Administrateur : il s'authentifie (UC2) |
| **Planificateur** | Acteur système (`ExpirationJob`) : fait expirer réservations et paniers périmés toutes les 15 minutes |

---

## UC1 — S'inscrire
**Acteur :** Visiteur · **URL :** `/register`
- **Préconditions :** aucune (page publique).
- **Scénario nominal :**
  1. Le visiteur renseigne nom, prénom, email, mot de passe et confirmation.
  2. Le système vérifie les champs, l'unicité de l'email et la longueur du mot de passe (8 caractères minimum).
  3. Le système crée un compte au rôle **CLIENT**, mot de passe haché (BCrypt).
  4. Le visiteur est redirigé vers `/login` avec le message « Compte créé avec succès : vous pouvez vous connecter ».
- **Scénarios alternatifs :**
  - Email déjà utilisé → « Cet email est déjà utilisé » ; le formulaire est réaffiché avec les valeurs saisies.
  - Mot de passe trop court → « Le mot de passe doit contenir au moins 8 caractères ».
  - Confirmation différente → « Les deux mots de passe ne sont pas identiques ».
  - Champ invalide (ex. email mal formé) → message de validation de l'entité.
- **Postcondition :** un nouvel utilisateur CLIENT existe en base ; il doit ensuite se connecter (UC2).

## UC2 — S'authentifier (et se déconnecter)
**Acteurs :** Client, Commerçant, Administrateur (via « Utilisateur connecté») · **URL :** `/login`, `/logout`
- **Préconditions :** le compte existe.
- **Scénario nominal :**
  1. L'utilisateur saisit email et mot de passe.
  2. Le système compare le mot de passe au hash BCrypt.
  3. Une nouvelle session est ouverte (anti-fixation) ; l'utilisateur arrive sur sa page d'accueil : CLIENT → `/paniers`, COMMERCANT → `/commercant/dashboard`, ADMIN → `/admin/dashboard`.
  4. À la déconnexion, la session est détruite.
- **Scénarios alternatifs :**
  - Email inconnu ou mot de passe faux → même message, « Email ou mot de passe incorrect ».
  - Accès à une zone protégée sans être connecté → redirection vers `/login`, puis retour à l'URL demandée après connexion.
  - Accès à une zone d'un autre rôle → erreur 403.
  - Session inactive 30 minutes → reconnexion demandée.
- **Postcondition :** `sessionScope.utilisateur` contient l'utilisateur connecté (ou la session est vide après déconnexion).

## UC3 — Consulter et filtrer les paniers
**Acteurs :** Visiteur, Client · **URL :** `/paniers`
- **Préconditions :** aucune (page publique).
- **Scénario nominal :**
  1. Le système affiche les paniers `DISPONIBLE`, avec stock restant et fin de retrait future, par pages de 6.
  2. L'utilisateur filtre par catégorie, par prix maximum, et choisit le tri (fin de retrait la plus proche, ou prix croissant).
  3. La liste se met à jour ; les filtres sont conservés dans la pagination.
- **Scénarios alternatifs :**
  - Prix maximum invalide → « Le prix maximum doit être un nombre positif ».
  - Aucun résultat → message « Aucun panier ne correspond à votre recherche ».
- **Postcondition :** aucune donnée modifiée.

## UC4 — Voir le détail d'un panier
**Acteurs :** Visiteur, Client · **URL :** `/panier?id=…`
- **Préconditions :** le panier existe.
- **Scénario nominal :** le système affiche titre, prix barré et prix réduit, pourcentage de remise, commerce, adresse, téléphone, fenêtre de retrait et stock. Un **client** voit le formulaire de réservation (quantité de 1 au stock restant).
- **Scénarios alternatifs :**
  - Panier inconnu → « Panier introuvable » et retour à la liste.
  - Bouton « Réserver » désactivé avec la raison : « Ce panier n'est plus disponible », « Il ne reste plus de panier », « La période de retrait est terminée », « Connectez-vous pour réserver » (visiteur, avec lien de connexion), « Seuls les clients peuvent réserver » (commerçant ou admin).
- **Postcondition :** aucune donnée modifiée.

## UC5 — Réserver un panier
**Acteur :** Client · **URL :** `POST /client/reserver` · **Inclut :** UC2
- **Préconditions :** client connecté ; panier `DISPONIBLE`, non expiré, avec du stock.
- **Scénario nominal :**
  1. Le client choisit une quantité et clique « Réserver ».
  2. Le système **verrouille** le panier, puis vérifie le rôle, la quantité, le statut, la date, le stock et l'absence de réservation active du même client sur ce panier.
  3. Il décrémente le stock (le panier passe à `EPUISE` si le stock atteint 0), génère un **code de retrait** unique de 6 caractères et enregistre la réservation `RESERVEE`.
  4. Le client est redirigé vers `/client/reservations` où le code est affiché.
- **Scénarios alternatifs (aucune modification en base) :**
  - « Seuls les clients peuvent réserver » · « La quantité doit être au moins 1 » · « Panier introuvable ».
  - « Ce panier n'est plus disponible » · « Ce panier est expiré ».
  - « Quantité insuffisante : il reste X panier(s) ».
  - « Vous avez déjà une réservation en cours pour ce panier ».
  - Deux clients visent le dernier panier en même temps : le verrou n'en laisse passer qu'un seul ; l'autre reçoit « Ce panier n'est plus disponible ».
- **Postconditions :** réservation `RESERVEE` créée avec son code ; `quantiteRestante` diminuée.

## UC6 — Annuler une réservation
**Acteur :** Client · **URL :** `POST /client/annuler`
- **Préconditions :** la réservation appartient au client et est `RESERVEE`.
- **Scénario nominal :** le client clique « Annuler » et confirme ; le système verrouille le panier, lui **rend le stock** (un panier `EPUISE` redevient `DISPONIBLE`) et passe la réservation à `ANNULEE`.
- **Scénarios alternatifs :**
  - « Réservation introuvable ».
  - « Cette réservation ne vous appartient pas ».
  - « Seule une réservation en cours peut être annulée » (déjà retirée, annulée ou expirée).
- **Postconditions :** réservation `ANNULEE` ; stock restitué.

## UC7 — Consulter mes réservations
**Acteur :** Client · **URL :** `/client/reservations`
- **Préconditions :** client connecté.
- **Scénario nominal :** le système liste les réservations du client, les plus récentes d'abord : panier, commerce et adresse, quantité, total, fin de retrait, **statut** (Réservée, Retirée, Annulée, Expirée) et code de retrait (mis en évidence tant qu'il est valable). Le bouton « Annuler » n'apparaît que pour les réservations `RESERVEE`.
- **Alternatif :** aucune réservation → message avec lien vers les paniers.
- **Postcondition :** aucune donnée modifiée.

## UC8 — Publier, modifier ou supprimer un panier
**Acteur :** Commerçant · **URL :** `/commercant/paniers` · **Inclut :** UC2
- **Préconditions :** commerçant connecté, propriétaire d'un commerce.
- **Scénario nominal :**
  1. *Publier* : le commerçant remplit titre, description, catégorie, prix initial et réduit, quantité, début et fin de retrait. Le système crée le panier `DISPONIBLE` avec `quantiteRestante` = quantité.
  2. *Modifier* : le formulaire est prérempli ; le stock restant est recalculé (nouveau total − paniers déjà pris) et le statut remis à jour (un panier expiré dont la fin est repoussée redevient `DISPONIBLE`).
  3. *Supprimer* : après confirmation, le panier est supprimé.
  4. Retour au tableau de bord avec un message de succès.
- **Scénarios alternatifs (erreurs affichées sous les champs) :** « Le titre est obligatoire » · « La catégorie est obligatoire » · « La quantité doit être au moins 1 » · « Les prix doivent être positifs » · « Le prix réduit doit être inférieur ou égal au prix initial » · « Les dates de retrait sont obligatoires » · « La date de fin doit être après la date de début » · « La date de fin doit être dans le futur ».
  - « Vous n'êtes pas propriétaire de ce panier » (modifier ou supprimer le panier d'un autre).
  - « La quantité totale ne peut pas être inférieure aux paniers déjà réservés (N) ».
  - « Ce panier a déjà des réservations : il ne peut plus être supprimé ».
- **Postcondition :** le panier est créé, modifié ou supprimé ; les valeurs invalides ne sont jamais enregistrées.

## UC9 — Valider un retrait
**Acteur :** Commerçant · **URL :** `/commercant/retrait`
- **Préconditions :** commerçant connecté ; le client présente son code.
- **Scénario nominal :**
  1. Le commerçant saisit le code (majuscules ou minuscules, espaces ignorés).
  2. Le système retrouve la réservation, vérifie qu'elle porte sur un panier **de son commerce** et qu'elle est `RESERVEE`.
  3. La réservation passe à `RETIREE` et un retrait horodaté est créé.
  4. Message « Retrait validé » ; la liste des retraits du jour est mise à jour.
- **Scénarios alternatifs :**
  - « Code de retrait invalide » (inconnu ou vide).
  - « Aucun commerce n'est associé à votre compte ».
  - « Ce code ne correspond à aucun panier de votre commerce » (contrôlé avant le statut).
  - « Cette réservation n'est plus valide (statut : X) » (déjà retirée, annulée ou expirée).
- **Postconditions :** réservation `RETIREE` ; ligne `retrait` créée ; statistiques mises à jour.

## UC10 — Consulter le tableau de bord commerçant
**Acteur :** Commerçant · **URL :** `/commercant/dashboard`
- **Préconditions :** commerçant connecté avec un commerce.
- **Scénario nominal :** le système affiche les indicateurs (paniers publiés, réservations reçues, chiffre d'affaires, invendus sauvés), la liste des paniers (prix, stock, fin de retrait, statut, actions) et les réservations reçues.
- **Définitions :** invendus sauvés = somme des quantités des réservations `RETIREE` ; chiffre d'affaires = somme de prix réduit × quantité des réservations `RETIREE`.
- **Alternatif :** « Aucun commerce n'est associé à votre compte » si le compte n'a pas de commerce.
- **Postcondition :** aucune donnée modifiée.

## UC11 — Gérer les utilisateurs
**Acteur :** Administrateur · **URL :** `/admin/utilisateurs` · **Inclut :** UC2
- **Préconditions :** administrateur connecté.
- **Scénario nominal :**
  1. *Créer* : nom, prénom, email, mot de passe, rôle. Pour un commerçant, le formulaire demande aussi son **commerce** (nom, adresse, ville, catégorie, téléphone facultatif) ; compte et commerce sont créés ensemble.
  2. *Modifier* : nom, prénom, email.
  3. *Supprimer* depuis la liste (le rôle est choisi à la création).
- **Scénarios alternatifs :**
  - « Cet email est déjà utilisé » · « Le mot de passe doit contenir au moins 8 caractères » · « Un compte commerçant doit être créé avec son commerce ».
  - « Impossible de retirer le rôle du dernier administrateur » · « Impossible de supprimer le dernier administrateur ».
  - « Cet utilisateur possède un commerce : son rôle ne peut pas être modifié » / « … il ne peut pas être supprimé ».
  - « Cet utilisateur a des réservations : il ne peut pas être supprimé ».
  - « Vous ne pouvez pas supprimer votre propre compte » / « Vous ne pouvez pas modifier votre propre rôle » (les commandes sont d'ailleurs masquées sur sa propre ligne).
- **Postcondition :** la liste des utilisateurs est à jour.

## UC12 — Consulter le tableau de bord administrateur
**Acteur :** Administrateur · **URL :** `/admin/dashboard`
- **Scénario nominal :** le système affiche utilisateurs, commerces, paniers, réservations, retraits, invendus sauvés, chiffre d'affaires total, et la liste des utilisateurs avec leurs actions.
- **Postcondition :** aucune donnée modifiée.

## UC13 — Expirer réservations et paniers périmés
**Acteur :** Planificateur (`ExpirationJob`) · **Déclencheur :** toutes les 15 minutes (premier passage 1 minute après le démarrage)
- **Préconditions :** l'application est démarrée.
- **Scénario nominal :** dans **une seule transaction**,
  1. chaque réservation `RESERVEE` dont la fenêtre de retrait est dépassée passe à `EXPIREE` et **rend son stock** au panier (panier verrouillé, comme pour l'annulation) ;
  2. chaque panier `DISPONIBLE` ou `EPUISE` dont la date de fin est dépassée passe à `EXPIRE`.
- **Scénarios alternatifs :**
  - Rien à traiter → aucun changement, aucun journal.
  - Erreur technique → elle est journalisée (niveau SEVERE) et **le planificateur continue** au passage suivant.
  - Une réservation déjà traitée n'est plus `RESERVEE` : elle n'est jamais retraitée (pas de double restitution de stock).
- **Postconditions :** réservations hors délai `EXPIREE`, stock restitué, paniers périmés `EXPIRE`.

---

## UC14 — Noter un commerce
**Acteur :** Client · **URL :** `POST /client/evaluer` · **Étend :** UC7
- **Préconditions :** client connecté ; la réservation lui appartient, est `RETIREE` et n'a pas encore d'avis.
- **Scénario nominal :**
  1. Dans « Mes réservations », sous une réservation retirée, le client choisit une note de 1 à 5 et saisit éventuellement un commentaire (500 caractères au plus).
  2. Le système vérifie la réservation, le propriétaire, le statut et l'absence d'avis, puis enregistre l'évaluation (date automatique).
  3. Retour sur « Mes réservations » avec « Merci pour votre avis ! » ; les étoiles remplacent le formulaire.
- **Scénarios alternatifs :** « Réservation introuvable » · « Cette réservation ne vous appartient pas » · « Seule une réservation retirée peut être évaluée » · « Vous avez déjà évalué cette réservation » (aussi en cas de double clic : la base n'accepte qu'un seul avis par réservation) · « La note doit être comprise entre 1 et 5 » · « Le commentaire ne peut pas dépasser 500 caractères ».
- **Postcondition :** une évaluation liée à la réservation ; la note moyenne du commerce est recalculée à la lecture.

## UC15 — Consulter les avis reçus
**Acteur :** Commerçant · **URL :** `/commercant/avis`
- **Préconditions :** commerçant connecté, propriétaire d'un commerce.
- **Scénario nominal :** le système affiche la note moyenne (étoiles et nombre d'avis) puis chaque avis : note, prénom du client, date, panier concerné et commentaire. La note moyenne apparaît aussi sur la page de détail de chaque panier (UC4).
- **Alternatifs :** aucun avis → « Pas encore d'avis » ; compte sans commerce → « Aucun commerce n'est associé à votre compte ».
- **Postcondition :** aucune donnée modifiée.

## UC16 — Consulter les statistiques
**Acteurs :** Commerçant (`/commercant/statistiques`), Administrateur (`/admin/statistiques`)
- **Préconditions :** utilisateur connecté avec le bon rôle (le commerçant doit avoir un commerce).
- **Scénario nominal :** le système affiche les chiffres clés, l'impact estimé (repas, kg, CO₂, économies), puis trois graphiques Chart.js : réservations des 14 derniers jours, répartition par statut, paniers les plus retirés. Les mêmes chiffres figurent dans des tableaux sous les graphiques.
- **Alternatifs :** aucune donnée → messages « Aucune réservation pour le moment » et « Aucun retrait pour le moment » à la place des graphiques ; Chart.js indisponible → message et tableaux seuls.
- **Postcondition :** aucune donnée modifiée. Le commerçant ne voit que **son** commerce.

## UC17 — Consulter mon impact
**Acteur :** Client · **URL :** `/client/impact`
- **Préconditions :** client connecté.
- **Scénario nominal :** le système affiche les repas sauvés, la nourriture sauvée (kg), le CO₂ évité (kg) et les économies réalisées, calculés à partir des réservations `RETIREE`.
- **Alternatif :** aucun retrait → message invitant à réserver un panier.
- **Remarque :** kg et CO₂ sont des **estimations** (2 kg de nourriture par panier, 2,5 kg de CO₂ par kg), affichées sous les chiffres, jamais présentées comme des mesures.
- **Postcondition :** aucune donnée modifiée.

## UC18 — Rechercher et filtrer
**Acteurs :** Visiteur et Client (catalogue), Commerçant (réservations), Administrateur (utilisateurs) · **Étend :** UC3, UC10, UC12
- **Scénario nominal :**
  1. Catalogue (`/paniers`) : mots-clés (titre, description, commerce), ville, catégorie, prix maximum, tri.
  2. Tableau de bord commerçant : statut, période (du, au) et recherche libre (code, client, panier).
  3. Tableau de bord admin : recherche (nom, prénom, email) et rôle.
  4. La recherche ignore la casse et les accents ; plusieurs mots doivent tous apparaître.
- **Alternatifs :** paramètre invalide ignoré avec un message (« Statut invalide », « Date invalide (format aaaa-mm-jj) », « La date de début doit être avant la date de fin », « Rôle invalide », « Le prix maximum doit être un nombre positif »).
- **Postcondition :** aucune donnée modifiée.

## UC19 — Exporter des données (CSV, PDF)
**Acteurs :** Commerçant (CSV des réservations), Administrateur (CSV des utilisateurs), Client (reçu PDF)
- **Préconditions :** rôle correspondant ; pour le reçu, la réservation appartient au client et est `RESERVEE` ou `RETIREE`.
- **Scénario nominal :** l'utilisateur clique sur le bouton d'export ; le fichier correspond aux filtres actifs du tableau de bord. Les CSV s'ouvrent correctement dans Excel (UTF-8 avec BOM, séparateur `;`) et ne contiennent jamais de mot de passe.
- **Alternatifs :** filtre invalide → pas de fichier, retour au tableau de bord avec le message ; reçu d'une réservation annulée ou expirée → « Aucun reçu n'est disponible pour une réservation annulée ou expirée » ; réservation d'un autre client → 404.
- **Postcondition :** aucune donnée modifiée.

# Anti-gaspillage alimentaire

Application web de lutte contre le gaspillage alimentaire : des **commerces publient leurs invendus** sous forme de paniers à prix réduit, les **clients les réservent** puis les **retirent en magasin** grâce à un code, et le commerçant **valide le retrait**.

Mini-projet Java avancé (sujet N°3) — Jakarta EE : Servlets, JSP, JPA/Hibernate, Bean Validation.

**Équipe :** Imane Khibi (personne A : données, DAO, servlets) et Houda (personne B : services, interface, conception).

---

## Fonctionnalités

### Visiteur
- Consulter les paniers disponibles : **recherche par mots-clés** (sans casse ni accents), filtres (ville, catégorie, prix maximum), tri (prix, fin de retrait) et pagination
- Voir le détail d'un panier, avec la **note moyenne** du commerce
- Créer un compte client

### Client
- Réserver un ou plusieurs paniers (un seul panier en cours par client et par offre)
- Consulter ses réservations avec le **code de retrait** et le statut (Réservée, Retirée, Annulée, Expirée)
- Annuler une réservation en cours (le stock est rendu)
- **Télécharger un reçu PDF** pour une réservation en cours ou retirée
- **Noter un commerce** (1 à 5 étoiles et commentaire) après le retrait, une seule fois par réservation
- **Mon impact** : repas sauvés, kg de nourriture, CO₂ évité et économies réalisées (estimations)

### Commerçant
- Tableau de bord : paniers publiés, réservations reçues, chiffre d'affaires, invendus sauvés
- Publier, modifier et supprimer ses paniers (validation champ par champ)
- **Valider un retrait** en saisissant le code du client, et consulter les retraits du jour
- Filtrer ses réservations (statut, période, recherche libre) et les **exporter en CSV** (compatible Excel)
- **Statistiques avec graphiques** : réservations des 14 derniers jours, répartition par statut, paniers les plus retirés, impact
- **Mes avis** : note moyenne et commentaires laissés par les clients

### Administrateur
- Tableau de bord : statistiques globales de la plateforme
- Gérer les utilisateurs : créer (y compris un commerçant avec son commerce), modifier, supprimer
- Rechercher et filtrer les utilisateurs (nom, email, rôle) et les **exporter en CSV**
- **Statistiques de la plateforme** avec graphiques

### Transverses
- Authentification avec trois rôles, mots de passe hachés (BCrypt), contrôle d'accès par rôle
- Expiration automatique des réservations dont la fenêtre de retrait est dépassée et des paniers périmés (tâche planifiée toutes les 15 minutes)
- Pages d'erreur centralisées (400, 403, 404, 405, 500) avec journalisation

---

## Règles métier principales

- **Réservation** : transaction avec verrou sur le panier ; contrôle du statut, de la date, du stock et des doublons ; décrément du stock ; le panier passe à *épuisé* quand il ne reste rien ; génération d'un code de retrait de 6 caractères unique.
- **Annulation** : le stock est rendu et un panier épuisé redevient disponible.
- **Retrait** : le code doit appartenir à un panier du commerce du commerçant et à une réservation encore en cours ; la réservation passe à *retirée*. Deux validations simultanées du même code ne créent qu'un seul retrait.
- **Paniers** : seul le commerçant propriétaire peut modifier ou supprimer ; un panier déjà réservé ne peut plus être supprimé.
- **Utilisateurs** : il reste toujours au moins un administrateur ; un compte commerçant est toujours lié à un commerce.

Le détail (messages d'erreur, transitions de statut, routes) est dans [`docs/contrat-interface.md`](docs/contrat-interface.md).

---

## Architecture

```
Navigateur ── JSP (vues) ◄── Servlets (web) ──► Services (logique métier) ──► DAO ──► JPA/Hibernate ──► Base de données
                                   ▲                  ▲
                                Filtres         Bean Validation
                         (AuthFilter, FlashFilter)    et exceptions métier
```

| Couche | Package / dossier | Rôle |
|---|---|---|
| Modèle | `com.antigaspi.model` | Entités JPA et énumérations |
| Accès aux données | `com.antigaspi.dao`, `dao.impl` | Requêtes, transactions (`JpaUtil`) |
| Services | `com.antigaspi.service`, `service.impl` | Règles métier |
| Sécurité | `com.antigaspi.security`, `filter` | Hachage, contrôle d'accès par rôle |
| Présentation | `com.antigaspi.web.*`, `src/main/webapp/WEB-INF/views` | Servlets et pages JSP |

Documents de conception dans [`docs/`](docs) : diagramme de classes, cas d'utilisation et leurs descriptions, maquettes, parcours utilisateur, contrat d'interface.

---

## Prérequis

| Outil | Version |
|---|---|
| JDK | **17** |
| Apache Tomcat | **10.1** (Jakarta EE 10 : ne pas utiliser Tomcat 9) |
| Maven | inclus (wrapper `mvnw`, rien à installer) |
| MySQL / MariaDB (XAMPP) | facultatif |

Une connexion internet est nécessaire au premier lancement pour télécharger les dépendances.

---

## Installation

```bash
git clone https://github.com/ImaneKhibi2003/projet-java.git
cd projet-java
./mvnw clean package        # Windows : mvnw.cmd clean package
```

Le fichier `target/antigaspi.war` est généré.

### Graphiques (Chart.js)

Les graphiques des statistiques utilisent **Chart.js**, servi en local (la démo fonctionne sans internet). Le fichier doit se trouver dans `src/main/webapp/js/chart.umd.min.js` ; il est versionné avec le dépôt. S'il manque, téléchargez-le une fois :

```bash
curl -L -o src/main/webapp/js/chart.umd.min.js https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js
```

Sans ce fichier, les statistiques restent consultables : un message remplace les graphiques et les tableaux affichent les mêmes chiffres.

---

## Lancement

### Avec IntelliJ IDEA (recommandé)

1. Ouvrir le projet (le projet Maven est détecté) et vérifier que le SDK est **JDK 17**.
2. **Run → Edit Configurations → + → Tomcat Server → Local**, choisir le dossier de Tomcat 10.1.
3. Onglet *Deployment* : ajouter l'artefact `antigaspi:war exploded`, contexte d'application **`/antigaspi`**.
4. *Before launch* : ajouter *Run Maven Goal* `package`.
5. Lancer, puis ouvrir <http://localhost:8080/antigaspi/>.

### Sans IDE

Copier `target/antigaspi.war` dans le dossier `webapps` de Tomcat 10.1, démarrer Tomcat (`bin/startup.sh` ou `bin/startup.bat`), puis ouvrir <http://localhost:8080/antigaspi/>.

---

## Base de données

### H2 en mémoire (par défaut)

Aucune installation : les tables (`schema.sql`) et les données de démonstration (`data.sql`) sont chargées **à chaque démarrage**. Les données saisies disparaissent à l'arrêt du serveur.

### MySQL / MariaDB (données conservées)

1. Démarrer MySQL (par exemple depuis XAMPP) et créer la base :
   ```sql
   CREATE DATABASE antigaspi CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```
2. Importer `src/main/resources/schema.sql` puis `src/main/resources/data.sql` (phpMyAdmin, onglet *Importer*).
3. Ajouter aux *VM options* de Tomcat : `-Dantigaspi.pu=antigaspiMysqlPU`.

L'utilisateur par défaut est `root` sans mot de passe (configuration XAMPP) : à adapter dans `src/main/resources/META-INF/persistence.xml` (unité `antigaspiMysqlPU`) si besoin.

---

## Comptes de test

Mot de passe de tous les comptes : **`password123`**

| Email | Rôle | Remarque |
|---|---|---|
| `admin@antigaspi.ma` | Administrateur | |
| `boulangerie@antigaspi.ma` | Commerçant | Boulangerie Al Baraka |
| `restaurant@antigaspi.ma` | Commerçant | Restaurant Dar Zitoun |
| `primeur@antigaspi.ma` | Commerçant | Primeur Les Délices |
| `sara@antigaspi.ma` | Client | a une réservation en cours, code `A1B2C3` (boulangerie) |
| `karim@antigaspi.ma` | Client | |

### Parcours de démonstration

1. Se connecter en **client** (`karim@antigaspi.ma`), ouvrir un panier, le **réserver** : un code de retrait s'affiche.
2. Se déconnecter, se connecter en **commerçant** du panier (par exemple `primeur@antigaspi.ma` pour la « Cagette de saison »).
3. Menu **Valider un retrait** : saisir le code. La réservation passe à *Retirée*.
4. Le tableau de bord du commerçant affiche le chiffre d'affaires et les invendus sauvés mis à jour ; le menu **Statistiques** montre les graphiques.
5. Retourner en **client** (`karim@antigaspi.ma`) : dans *Mes réservations*, **noter** le commerce, télécharger le **reçu PDF**, puis ouvrir **Mon impact**.
6. Revenir en **commerçant** : le menu **Mes avis** affiche la note moyenne et le commentaire.
7. Se connecter en **administrateur** pour voir les statistiques globales, exporter les utilisateurs en CSV et gérer les comptes.

Pour tester une page **sans données**, utiliser `primeur@antigaspi.ma` (aucun avis ni retrait).

---

## Tests

```bash
./mvnw test                 # Windows : mvnw.cmd test
```

Environ 176 tests JUnit 5 (DAO, services, validation, gestion des erreurs, concurrence). Ils utilisent H2 en mémoire et ne nécessitent aucune installation.

Quelques lignes `ERROR` ou `SEVERE` dans la sortie sont **normales** : certains tests provoquent exprès une erreur (email en double, code déjà utilisé, base indisponible simulée) pour vérifier qu'elle est bien gérée. Le test `MysqlConnexionTest` ne s'exécute que si MySQL tourne sur le port 3306 ; sinon il est ignoré.

---

## Structure du dépôt

```
├── docs/                          conception, contrat d'interface, maquettes
├── src/main/java/com/antigaspi/   code source (model, dao, service, security, filter, web)
├── src/main/resources/            persistence.xml, schema.sql, data.sql
├── src/main/webapp/               pages JSP (WEB-INF/views), CSS, web.xml
├── src/test/java/                 tests
└── pom.xml                        configuration Maven
```

---

## Technologies

Java 17 · Jakarta EE 10 (Servlet 6, JSP, JSTL) · Hibernate 6 (JPA) · Hibernate Validator · H2 · MySQL/MariaDB · jBCrypt · JUnit 5 · Mockito · Maven · Tomcat 10.1

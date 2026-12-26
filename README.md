# Monde de Dév (MDD)

Développé par **ORION**, Monde de Dév est un réseau social qui met en relation des développeurs afin de favoriser l'entraide dans leur recherche d'emploi.

Cette première version (MVP) permet de :

- créer un compte et se connecter ;
- consulter son profil et ses abonnements ;
- découvrir des thèmes et s'y abonner ;
- consulter un fil d'actualité composé des articles liés aux thèmes suivis ;
- créer et commenter des articles.

Le MVP est destiné à être déployé d'abord en interne, afin de tester le principe avant une mise à disposition auprès d'un public plus large.

- **Back-end :** Java, Spring Boot et MySQL
- **Front-end :** Angular et TypeScript

**Sommaire**

- [1. Back-end](#1-back-end)
  - [1.1. Prérequis](#11-prérequis)
  - [1.2. Choix techniques et architecture](#12-choix-techniques-et-architecture)
  - [1.3. API REST](#13-api-rest)
  - [1.4. Lancement de l'application](#14-lancement-de-lapplication)
  - [1.5. Tests](#15-tests)
    - [1.5.1. Lancement des tests](#151-lancement-des-tests)
    - [1.5.2. Couverture](#152-couverture)
- [2. Front-end](#2-front-end)
  - [2.1. Prérequis](#21-prérequis)
  - [2.2. Choix techniques et architecture](#22-choix-techniques-et-architecture)
  - [2.3. Compatibilité des navigateurs](#23-compatibilité-des-navigateurs)
  - [2.4. Lancement de l'application](#24-lancement-de-lapplication)
  - [2.5. Tests](#25-tests)
    - [2.5.1. Lancement des tests](#251-lancement-des-tests)
    - [2.5.2. Couverture](#252-couverture)

# 1. Back-end

## 1.1. Prérequis

- **Java 21**
- **Docker** avec Docker Compose, pour lancer la base de données MySQL 8.4
- Un fichier `back/.env` contenant les paramètres de connexion à la base de données et le secret JWT :

```properties
DB_HOST=localhost
DB_PORT=3006
DB_NAME=<nom_de_la_base>
DB_USER=<utilisateur>
DB_PASSWORD=<mot_de_passe>
TOKEN_SECRET=<secret_jwt>
```

Le projet inclut le Maven Wrapper : aucune installation séparée de Maven n'est nécessaire.

## 1.2. Choix techniques et architecture

### Librairies principales

- **Spring Boot** pour l'application et son API REST
- **Spring Data JPA** et **MySQL** pour la persistance des données
- **Spring Security** et **JJWT** pour la sécurité et l'authentification par jeton
- **Spring Validation** pour la validation des données entrantes
- **Springdoc OpenAPI** pour la documentation de l'API
- **MapStruct** pour les conversions entre entités et DTO, et **Lombok** pour réduire le code répétitif

### Organisation

Le code est organisé en couches : les contrôleurs exposent l'API, les services portent la logique métier et les repositories gèrent l'accès aux données. Les modèles représentent les entités, tandis que les DTO et les mappers structurent les échanges avec l'API. La configuration de sécurité JWT et la gestion centralisée des exceptions sont séparées dans leurs propres packages.

## 1.3. API REST

L'API est accessible sur `http://localhost:8080`. Une fois le back-end démarré, la documentation interactive est disponible dans [Swagger UI](http://localhost:8080/swagger-ui/index.html).

Les routes d'inscription et de connexion sont publiques. Les autres endpoints nécessitent un jeton JWT dans l'en-tête `Authorization: Bearer <token>`. Dans Swagger UI, utilisez le bouton **Authorize** pour renseigner le jeton.

### Authentification

| Méthode | Endpoint             | Description                                   |
| ------- | -------------------- | --------------------------------------------- |
| `POST`  | `/api/auth/register` | Inscrire un utilisateur et recevoir un jeton. |
| `POST`  | `/api/auth/login`    | Se connecter et recevoir un jeton.            |

### Profil utilisateur

| Méthode | Endpoint    | Description                                       |
| ------- | ----------- | ------------------------------------------------- |
| `GET`   | `/api/user` | Consulter le profil de l'utilisateur connecté.    |
| `PUT`   | `/api/user` | Modifier son profil et recevoir un nouveau jeton. |

### Sujets

| Méthode  | Endpoint                     | Description                                          |
| -------- | ---------------------------- | ---------------------------------------------------- |
| `GET`    | `/api/topics`                | Lister tous les sujets.                              |
| `GET`    | `/api/topics/subscribed`     | Lister les sujets auxquels l'utilisateur est abonné. |
| `POST`   | `/api/topics/{id}/subscribe` | S'abonner à un sujet.                                |
| `DELETE` | `/api/topics/{id}/subscribe` | Se désabonner d'un sujet.                            |

### Publications et commentaires

| Méthode | Endpoint                   | Description                                   |
| ------- | -------------------------- | --------------------------------------------- |
| `GET`   | `/api/posts`               | Lister toutes les publications.               |
| `GET`   | `/api/posts/feed`          | Consulter les publications des sujets suivis. |
| `GET`   | `/api/posts/{id}`          | Consulter une publication.                    |
| `POST`  | `/api/posts`               | Créer une publication.                        |
| `GET`   | `/api/posts/{id}/comments` | Lister les commentaires d'une publication.    |
| `POST`  | `/api/posts/{id}/comments` | Ajouter un commentaire à une publication.     |

## 1.4. Lancement de l'application

Depuis la racine du dépôt, lancez l'application avec le Maven Wrapper :

```powershell
cd back
.\mvnw.cmd spring-boot:run
```

Au démarrage, Spring Boot lance le service MySQL défini dans `back/compose.yaml`. Vérifiez que Docker est démarré et que les variables du fichier `.env` sont renseignées.

### Premier démarrage : données de démonstration

Lors du premier lancement, démarrez l'application avec la commande ci-dessus et attendez que le schéma de la base soit créé. Dans une seconde fenêtre **Invite de commandes Windows** (et non PowerShell), depuis la racine du dépôt, exécutez le script fourni pour ajouter des utilisateurs, sujets, publications et commentaires de démonstration :

```cmd
cd back
docker exec -i mdd_mysql mysql --user="VOTRE_UTILISATEUR" --password="VOTRE_MOT_DE_PASSE" --database="VOTRE_BASE" < src\main\resources\sql\test_data.sql
```

Remplacez les valeurs par celles de `back/.env`. Exécutez ce script une seule fois sur une base fraîche.

> **Attention :** ce script contient uniquement des données de test et de démonstration. Ne l'utilisez pas en production.

## 1.5. Tests

### 1.5.1. Lancement des tests

Depuis le dossier `back`, lancez les tests unitaires :

```powershell
.\mvnw.cmd test
```

Pour lancer la suite complète, tests unitaires et d'intégration :

```powershell
.\mvnw.cmd clean verify
```

Docker doit être démarré pour les tests d'intégration.

### 1.5.2. Couverture

La commande `.\mvnw.cmd clean verify` génère le rapport HTML dans `back/target/site/jacoco/index.html`. Elle vérifie également un seuil minimum de 70 % de lignes couvertes pour chaque package inclus dans l'analyse.

# 2. Front-end

## 2.1. Prérequis

- **Node.js**, compatible avec Angular CLI 22
- **npm** (version déclarée pour le projet : `11.21.3`)
- Le back-end démarré sur `http://localhost:8080` pour les appels à l'API

## 2.2. Choix techniques et architecture

### Librairies principales

- **Angular 22** et **TypeScript** pour l'application
- **Angular Material** pour les composants d'interface
- **RxJS** pour la gestion des flux asynchrones
- **Vitest** pour les tests unitaires et **Cypress** pour les tests end-to-end

### Organisation

Le code applicatif se trouve dans `front/src/app` et est organisé par rôle :

- **`core/`** — regroupe les éléments transversaux utilisés dans l'application : services communs, modèles de données, gardes de routes, intercepteurs HTTP et layouts.
- **`feature/`** — contient les fonctionnalités métier, regroupées par domaine (`auth/`, `post/`, `topic/`, `user/`), avec leurs composants, services et routes.
- **`pages/`** — contient les pages accessibles de l'application, comme l'accueil (`landing/`) et le profil (`profile/`).
- **`shared/`** — accueille les composants d'interface réutilisables par plusieurs parties de l'application, comme le bouton de retour et le champ de saisie.
- **`styles/`** — contient les styles SCSS partagés, notamment les variables, les couleurs du thème.

En développement, le proxy Angular redirige les requêtes `/api` vers le back-end sur `http://localhost:8080`.

## 2.3. Compatibilité des navigateurs

| Navigateur | Version minimale visée |
| ---------- | ---------------------- |
| Chrome     | 132                    |
| Edge       | 132                    |
| Firefox    | 134                    |
| Safari     | 18.3                   |

Ou tout navigateur récent

## 2.4. Lancement de l'application

Depuis la racine du dépôt, installez les dépendances puis démarrez le serveur de développement :

```powershell
cd front
npm install
npm start
```

L'application est disponible à l'adresse `http://localhost:4200/`. Pour construire le projet, utilisez depuis `front` :

```powershell
npm run build
```

## 2.5. Tests

### 2.5.1. Lancement des tests

Depuis le dossier `front`, lancez les tests unitaires :

```powershell
npm test
```

Pour les tests end-to-end, démarrez le back-end et le serveur front-end (`npm start`) dans des terminaux séparés, puis lancez depuis `front` :

```powershell
npm run cypress:run
```

### 2.5.2. Couverture

#### Tests unitaires

Depuis `front`, lancez les tests unitaires avec la génération du rapport de couverture :

```powershell
npm run test:coverage
```

Le rapport HTML est disponible dans `front/coverage/front/index.html`. Un seuil global de 70 % est vérifié pour chacune des métriques : instructions, branches, fonctions et lignes.

#### Tests end-to-end (E2E)

La couverture est générée pendant l'exécution Cypress avec `npm run cypress:run`. Le rapport HTML est disponible dans `front/coverage-e2e/istanbul/index.html`.

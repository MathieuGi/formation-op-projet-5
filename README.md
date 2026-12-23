# Back-end

## Prérequis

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

## Choix techniques et architecture

### Librairies principales

- **Spring Boot** pour l'application et son API REST
- **Spring Data JPA** et **MySQL** pour la persistance des données
- **Spring Security** et **JJWT** pour la sécurité et l'authentification par jeton
- **Spring Validation** pour la validation des données entrantes
- **Springdoc OpenAPI** pour la documentation de l'API
- **MapStruct** pour les conversions entre entités et DTO, et **Lombok** pour réduire le code répétitif

### Organisation

Le code est organisé en couches : les contrôleurs exposent l'API, les services portent la logique métier et les repositories gèrent l'accès aux données. Les modèles représentent les entités, tandis que les DTO et les mappers structurent les échanges avec l'API. La configuration de sécurité JWT et la gestion centralisée des exceptions sont séparées dans leurs propres packages.

## Lancement de l'application

Depuis la racine du dépôt, lancez l'application avec le Maven Wrapper :

```powershell
cd back
.\mvnw.cmd spring-boot:run
```

Au démarrage, Spring Boot lance le service MySQL défini dans `back/compose.yaml`. Vérifiez que Docker est démarré et que les variables du fichier `.env` sont renseignées.

# Front-end

## Prérequis

- **Node.js**, compatible avec Angular CLI 22
- **npm** (version déclarée pour le projet : `11.21.3`)
- Le back-end démarré sur `http://localhost:8080` pour les appels à l'API

## Choix techniques et architecture

### Librairies principales

- **Angular 22** et **TypeScript** pour l'application
- **Angular Material** pour les composants d'interface
- **RxJS** pour la gestion des flux asynchrones
- **Vitest** pour les tests unitaires et **Cypress** pour les tests end-to-end

### Organisation

Le code applicatif se trouve dans `front/src/app` et est organisé par rôle :

- **`core/`** — regroupe les éléments transversaux utilisés dans l'application : services communs, modèles de données, gardes de routes, intercepteurs HTTP et layouts.
- **`feature/`** — contient les fonctionnalités métier, regroupées par domaine (`auth/`, `post/`, `topic/`, `user/`), avec leurs composants, services et routes.
- **`pages/`** — contient les pages accessibles de l'application, comme l'accueil (`landing/`) et le profil (`profile/`), ainsi que leurs templates, styles et tests.
- **`shared/`** — accueille les composants d'interface réutilisables par plusieurs parties de l'application, comme le bouton de retour et le champ de saisie.
- **`styles/`** — contient les styles SCSS partagés, notamment les variables, les couleurs du thème et les styles de boutons.

En développement, le proxy Angular redirige les requêtes `/api` vers le back-end sur `http://localhost:8080`.

## Lancement de l'application

Depuis la racine du dépôt, installez les dépendances puis démarrez le serveur de développement :

```powershell
cd front
npm install
npm start
```

L'application est disponible à l'adresse `http://localhost:4200/`. Pour construire le projet ou lancer les tests, utilisez les commandes suivantes depuis `front` :

```powershell
npm run build
npm test
npm run cypress:run
```

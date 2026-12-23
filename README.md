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

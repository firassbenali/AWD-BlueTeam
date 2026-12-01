# User Service — Plateforme de location de voitures (AWD 4SSA11)

Responsable : **taha jaballah**
Rôle : identité, rôles (CLIENT, AGENT, ADMIN) et profils. Aucun mot de passe stocké : l'authentification est gérée par **Keycloak**.

| Élément | Valeur |
|---|---|
| Nom dans Eureka | `USER-SERVICE` (`spring.application.name=user-service`) |
| Port | `8081` (à adapter si un autre service l'utilise) |
| Base | PostgreSQL `users_db` |
| Swagger | http://localhost:8081/swagger-ui.html |
| Événement publié | `UtilisateurInscrit` (exchange `location.events`, clé `user.registered`) |

## Modèle de données (dossier technique §5.1)

```
User (id, email*, nom, prenom, telephone, role, createdAt)  -- table users
 ├── Client (numeroPermis*, dateExpirationPermis, numeroCIN*) -- table clients
 └── Agent  (agenceId, matricule*)                            -- table agents
User 1 ── 0..1 Adresse (id, rue, ville, codePostal, pays)     -- table adresses
Role : CLIENT | AGENT | ADMIN                (* = unique)
```

Héritage JPA `JOINED` : une table mère + une table par sous-classe. Un ADMIN est un simple `User`.

## Structure du projet

```
src/main/java/tn/esprit/userservice
├── UserServiceApplication.java   @EnableDiscoveryClient
├── entity/        User, Client, Agent, Adresse, Role
├── repository/    UserRepository, ClientRepository, AgentRepository
├── dto/           RegisterRequest, UpdateUserRequest, UserResponse, AdresseDto, PermisValiditeResponse
├── mapper/        UserMapper (entité <-> DTO)
├── service/       IUserService, UserServiceImpl (règles métier)
├── controller/    UserController (/api/users)
├── exception/     erreurs 400 / 404 / 409 au format Problem Details
├── event/         UtilisateurInscritEvent + publication RabbitMQ après commit
└── config/        RabbitMQConfig
```

## Contrat d'API (dossier technique §7.1)

| Méthode | Endpoint | Description | Codes |
|---|---|---|---|
| POST | `/api/users/register` | Inscription | 201, 400, 409 |
| GET | `/api/users/{id}` | Consulter un profil | 200, 404 |
| PUT | `/api/users/{id}` | Modifier un profil | 200, 400, 403*, 404, 409 |
| GET | `/api/users?role=CLIENT` | Lister (administration) | 200 |
| GET | `/api/users/{id}/permis-validite?date=` | Validité du permis (pour Reservation / OpenFeign) | 200, 400, 404 |

\* 401 et 403 sont produits par la Gateway (JWT + RBAC).

Règles métier :
- `role` absent → CLIENT.
- CLIENT : `numeroPermis`, `dateExpirationPermis` (non expirée) et `numeroCIN` (8 chiffres) obligatoires.
- AGENT : `agenceId` et `matricule` obligatoires.
- Unicité : email, CIN, numéro de permis, matricule → sinon **409**.
- PUT : email et rôle non modifiables ; `adresse: null` supprime l'adresse.

## Lancer le service

1. **Eureka Server** démarré sur 8761 (projet de l'atelier Eureka).
2. **PostgreSQL** : `docker compose up -d` (crée `users_db`, utilisateur `postgres/postgres`).
   Sans Docker : créer la base `users_db` dans pgAdmin et adapter `DB_USER` / `DB_PASSWORD`.
3. `mvn spring-boot:run` (ou Run sur `UserServiceApplication`).
4. Vérifier `USER-SERVICE` sur http://localhost:8761.

Test rapide sans PostgreSQL (base H2 en mémoire) :
```
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

RabbitMQ (phase Intégration) : décommenter `rabbitmq` dans `docker-compose.yml` puis lancer avec `RABBITMQ_ENABLED=true`.

## Intégration avec la Gateway

Voir `gateway-config/gateway-user-route.properties` :
```
spring.cloud.gateway.routes[0].id=USER-SERVICE
spring.cloud.gateway.routes[0].uri=lb://user-service
spring.cloud.gateway.routes[0].predicates[0]=Path=/api/users/**
```
La doc OpenAPI est servie sur `/api/users/v3/api-docs`, donc accessible via la Gateway pour le portail Swagger unifié.

## Tests Postman

Importer `postman/User-Service.postman_collection.json`.
Variable `baseUrl` : `http://localhost:8085` (Gateway) ou `http://localhost:8081` (direct).
Dossier « Scénario nominal » puis « Cas d'erreur », dans l'ordre, sur une base vide.

Exemple d'inscription :
```json
POST /api/users/register
{
  "email": "taha.jaballah@esprit.tn",
  "nom": "Jaballah",
  "prenom": "Taha",
  "telephone": "+21620123456",
  "role": "CLIENT",
  "adresse": { "rue": "Rue de la Liberté 8", "ville": "Ariana", "codePostal": "2080", "pays": "Tunisie" },
  "numeroPermis": "TN-PERMIS-0001",
  "dateExpirationPermis": "2031-06-30",
  "numeroCIN": "12345678"
}
```
Réponse : `201 Created` + en-tête `Location: http://.../api/users/1`.

Exemple d'erreur 409 (Problem Details) :
```json
{
  "type": "about:blank",
  "title": "Conflit",
  "status": 409,
  "detail": "L'email taha.jaballah@esprit.tn est déjà utilisé.",
  "instance": "/api/users/register"
}
```

## Pour Reservation Service (OpenFeign)

```java
@FeignClient(name = "user-service")
public interface UserClient {
    @GetMapping("/api/users/{id}")
    UserDto getUser(@PathVariable Long id);

    @GetMapping("/api/users/{id}/permis-validite")
    PermisValiditeDto verifierPermis(@PathVariable Long id, @RequestParam LocalDate date);
}
```

## Étapes suivantes

- Lien avec Keycloak : à l'inscription, créer aussi le compte dans Keycloak (Admin API) et stocker son identifiant (`keycloakId`).
- Configuration via Config Server quand il sera en place.
- Tests unitaires du service (Mockito).

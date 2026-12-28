# AutoLoc : plateforme de location de voitures

Projet du module Architecture Web Distribuée, ESPRIT, classe 4SSA11, 2026-2027.
Équipe **BlueTeam**.

L'application gère les clients, les véhicules, les réservations, les paiements, la maintenance et les assurances d'une agence de location. Chaque domaine est un microservice, avec sa propre base de données.

## Microservices

| Service | Port | Base | Responsable |
|---|---|---|---|
| User | 8081 | PostgreSQL | Taha |
| Reservation | 8082 | PostgreSQL | Mahdi |
| Vehicle | 8083 | MySQL | Wissem |
| Payment | 8084 | MongoDB | Firas |
| Maintenance | 8085 | MySQL | Akrem |
| Insurance | 8086 | MySQL | Aziz |
| API Gateway | 8090 | - | équipe |
| Eureka | 8761 | - | équipe |

## Architecture

```mermaid
flowchart TB
    C[Client : Swagger ou Postman] -->|HTTP + token| G[API Gateway :8090]
    K[Keycloak :8080] -.->|vérification du token, mode keycloak| G
    G --> U[User :8081]
    G --> R[Reservation :8082]
    G --> V[Vehicle :8083]
    G --> P[Payment :8084]
    G --> M[Maintenance :8085]
    G --> I[Insurance :8086]
    R -->|OpenFeign| U
    R -->|OpenFeign| V
    U -->|événements| Q((RabbitMQ))
    R -->|événements| Q
    Q -->|notifications| P
    U --- DU[(PostgreSQL users_db)]
    R --- DR[(PostgreSQL reservations_db)]
    V --- DV[(MySQL vehicles_db)]
    M --- DM[(MySQL maintenance_db)]
    I --- DI[(MySQL insurance_db)]
    P --- DP[(MongoDB payment)]
    E[Eureka :8761] -.->|découverte de tous les services| G
```

Plus de détails : [Documentation](Web-Distribu%C3%A9-4SSA11-AWD-BlueTeam/Documentation/Diagrams/architecture.md).

## Lancer avec Docker

Il faut Docker avec Docker Compose. Dans le dossier `Backend` :

```
docker compose up -d --build
```

Attendre environ 2 minutes, puis ouvrir :

- Eureka : http://localhost:8761
- Swagger de tous les services : http://localhost:8090/swagger-ui.html
- RabbitMQ : http://localhost:15673

Pour arrêter : `docker compose down`. Les données sont gardées.

## Lancer dans IntelliJ

1. Démarrer PostgreSQL (bases `users_db` et `reservations_db`), MySQL, MongoDB et RabbitMQ.
2. Lancer Eureka, puis la Gateway, puis les six services.
3. Sans RabbitMQ, mettre la variable d'environnement `RABBITMQ_ENABLED=false`.

## Sécurité

La variable `SECURITY_MODE` choisit le mode de la Gateway et de User :

| Valeur | Qui crée le token |
|---|---|
| `jwt` (par défaut) | User Service, avec `/api/auth/login` |
| `keycloak` | Keycloak 26, realm `AutoLocKeycloak`, client `gateway` |

La Gateway et User doivent utiliser le même mode. Seuls les rôles `AGENT` et `ADMIN` peuvent supprimer.

## Tester

1. Dans Swagger, choisir **User**, puis `register` et `login`.
2. Copier le token dans **Authorize**.
3. Tester les autres services.

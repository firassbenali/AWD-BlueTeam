# Architecture technique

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

## Interactions entre services

| Émetteur | Destinataire | Mode | Données | Si le destinataire est en panne |
|---|---|---|---|---|
| Reservation | User | Synchrone (OpenFeign) | Validité du permis du client | Erreur : la réservation n’est pas créée |
| Reservation | Vehicle | Synchrone (OpenFeign) | Disponibilité et prix par jour | Erreur : la réservation n’est pas créée |
| User | Payment | Asynchrone (RabbitMQ) | `user.registered` | Le message attend dans la queue |
| Reservation | Payment | Asynchrone (RabbitMQ) | `reservation.created`, `reservation.confirmed`, `reservation.cancelled`, `location.terminee` | Le message attend dans la queue |

**Pourquoi synchrone ?** Reservation a besoin de la réponse tout de suite pour accepter ou refuser.

**Pourquoi asynchrone ?** User et Reservation informent seulement Payment. Ils n'attendent pas de réponse.

## RabbitMQ

Exchange `location.events`, de type topic.

| Queue | Routing keys |
|---|---|
| `payment.reservation.queue` | `reservation.*`, `location.terminee` |
| `payment.user.queue` | `user.registered` |

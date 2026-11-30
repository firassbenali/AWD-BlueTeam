# Insurance Service

Microservice de la plateforme de location de voitures : **formules d'assurance** (`Assurance`) et **sinistres** (`Sinistre`).

- Spring Boot 3.5.6 / Java 17 / Spring Cloud 2025.0.0
- MySQL de XAMPP en local (`insurance_db`, créée automatiquement) — PostgreSQL prêt pour le déploiement (voir `application.properties`)
- Client Eureka (`insurance-service`), Actuator, Swagger
- Port : **8086**

## Lancer

1. Démarrer **MySQL** dans le XAMPP Control Panel (utilisateur `root`, sans mot de passe). La base `insurance_db` est créée automatiquement.
2. Démarrer dans l'ordre : **Eureka Server** (8761) → **insurance-service** (8086) → **Gateway** de Firas (8090), après y avoir ajouté les routes de `gateway-config/gateway-insurance-route.properties`.
3. Au premier démarrage, 3 formules sont créées automatiquement (Basique, Confort, Tous risques).

## Endpoints

Directement : `http://localhost:8086/...` — via la Gateway : `http://localhost:8090/...`

| Méthode | Endpoint | Description | Codes |
|---|---|---|---|
| GET | /api/insurances | Formules actives (`?activeOnly=false` pour toutes) | 200 |
| GET | /api/insurances/{id} | Détail d'une formule (appelé par Reservation) | 200, 404 |
| POST | /api/insurances | Créer une formule | 201, 400, 409 |
| PUT | /api/insurances/{id} | Modifier une formule | 200, 400, 404, 409 |
| DELETE | /api/insurances/{id} | Désactiver une formule | 204, 404 |
| PATCH | /api/insurances/{id}/activate | Réactiver une formule | 200, 404 |
| GET | /api/claims | Sinistres (`?statut=` ou `?clientId=`) | 200 |
| GET | /api/claims/{id} | Consulter un sinistre | 200, 404 |
| GET | /api/claims/reservation/{reservationId} | Sinistres d'une réservation | 200 |
| POST | /api/claims | Déclarer un sinistre | 201, 400, 404 |
| PUT | /api/claims/{id} | Modifier (statut DECLARE seulement) | 200, 400, 404, 409 |
| PATCH | /api/claims/{id}/status | DECLARE → EN_EXPERTISE → ACCEPTE/REFUSE → CLOTURE | 200, 400, 404, 409 |
| DELETE | /api/claims/{id} | Supprimer (statut DECLARE seulement) | 204, 404, 409 |

Règle métier : `montantACharge = min(montantEstime, franchise de la formule)`.

### Exemple : déclarer un sinistre

`POST /api/claims`

```json
{
  "reservationId": 45,
  "vehiculeId": 7,
  "clientId": 3,
  "assuranceId": 2,
  "dateSinistre": "2026-11-28",
  "type": "ACCIDENT",
  "description": "Pare-choc avant endommagé",
  "montantEstime": 1800.00
}
```
→ `201 Created`, `statut = DECLARE`, `montantACharge = 800.00` (franchise de la formule Confort).

## Vérifications (ateliers chapitres 4 et 5)

| Quoi | URL |
|---|---|
| Dashboard Eureka (INSURANCE-SERVICE et GATEWAY doivent apparaître) | http://localhost:8761 |
| Santé (db, diskSpace, insuranceCatalog...) | http://localhost:8086/actuator/health |
| Infos du service | http://localhost:8086/actuator/info |
| Métriques | http://localhost:8086/actuator/metrics/http.server.requests |
| Swagger du service | http://localhost:8086/swagger-ui.html |
| Swagger unifié via la Gateway | http://localhost:8090/swagger-ui.html |
| Test via la Gateway | http://localhost:8090/api/insurances |

Test de panne (atelier Actuator) : arrêter MySQL (XAMPP) → `/actuator/health` passe **DOWN** (503) et l'instance passe DOWN dans Eureka ; relancer MySQL → retour **UP**.

## Intégration à la Gateway

Les lignes à ajouter dans la Gateway sont dans `gateway-config/gateway-insurance-route.properties`.

## Prochaine étape

Publier l'événement `SinistreDeclare` sur RabbitMQ après la déclaration d'un sinistre (consommé par Billing, Maintenance et Notification).

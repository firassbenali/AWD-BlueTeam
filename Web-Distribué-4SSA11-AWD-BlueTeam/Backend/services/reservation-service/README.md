# Reservation Service

Microservice de gestion des réservations et contrats de location (`AWD-BlueTeam`, port **8082**).

## Lancer en local (mode standalone sans PostgreSQL / Eureka / RabbitMQ)

```bash
./mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
```

Swagger UI : `http://localhost:8082/swagger-ui.html`

## Lancer en mode intégration (PostgreSQL + Eureka + OpenFeign)

1. Créer la base PostgreSQL `reservations_db` (ou définir `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`).
2. Démarrer Eureka (`8761`), `user-service` (`8081`), `vehicle-service` (`8083`).
3. Lancer :

```bash
./mvnw.cmd spring-boot:run
```

## Intégration avec la Gateway

La Gateway n'a pas été modifiée sur cette branche. Pour l'intégrer, copier les routes de `gateway-config/gateway-reservation-route.properties` dans `Backend/gateway/src/main/resources/application.properties`.

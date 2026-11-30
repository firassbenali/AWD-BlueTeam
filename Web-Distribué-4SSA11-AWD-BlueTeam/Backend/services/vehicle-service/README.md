# vehicle-service

Vehicle catalogue microservice. Spring Boot 3.5.6, Java 21, MySQL, Eureka client.

## Run locally without MySQL

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

Service: `http://localhost:8083`

Swagger: `http://localhost:8083/swagger-ui.html`

H2 console: `http://localhost:8083/h2-console`

## Run with MySQL

Create database `vehicles_db` or use `createDatabaseIfNotExist=true`.

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-21.0.12.101-hotspot'
mvn spring-boot:run
```

Override credentials if needed:

```powershell
$env:DB_USER='root'
$env:SPRING_DATASOURCE_PASSWORD='your-password'
```

XAMPP default: no password. Leave `SPRING_DATASOURCE_PASSWORD` unset.

## Build and test

```powershell
mvn test
mvn package
```

## Endpoints

- `GET /api/vehicles`
- `GET /api/vehicles/{id}`
- `POST /api/vehicles`
- `PUT /api/vehicles/{id}`
- `DELETE /api/vehicles/{id}`
- `PATCH /api/vehicles/{id}/status`
- `GET /api/vehicles/{id}/availability`
- `GET/POST/PUT/DELETE /api/categories`

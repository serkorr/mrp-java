# Media Ratings Platform (MRP) – Java (No Framework)
This project implements the Media Ratings Platform REST API according to the provided OpenAPI specification.

Standalone REST HTTP server in Java (**no Spring/JSP/JSF**), using built-in `HttpServer`, JSON via Jackson, and PostgreSQL via JDBC.

## Architecture

Layered design with clear separation of concerns:

- **HTTP layer** (`com.mrp.http`, `com.mrp.http.handlers`): Router and handlers parse requests, call services, and write HTTP responses. Handlers receive service instances via constructor injection.
- **Service layer** (`com.mrp.service`): AuthService, UserService, MediaService, RatingService, RecommendationService hold all business rules (validation, ownership, moderation, likes, recommendations). They call DAOs for persistence only.
- **Data layer** (`com.mrp.dao`): UserDAO, MediaDAO, RatingDAO, FavoriteDAO perform SQL and ResultSet mapping; no business logic.
- **Composition root** (`com.mrp.AppContext`): Builds single instances of all services; `Router` wires them into handlers. No DI framework; `DB` and `Config` remain static utilities.

## Run locally

1. Ensure Java 17 and Gradle are installed.
2. Configure DB (env vars or `src/main/resources/application.properties`):
   - `MRP_DB_URL=jdbc:postgresql://localhost:5432/mrp`
   - `MRP_DB_USER=mrp`
   - `MRP_DB_PASS=mrp`
3. Create DB and tables:
   ```bash
   psql -U postgres -c "CREATE DATABASE mrp;"
   psql -U postgres -d mrp -f db/schema.sql
   ```
4. Build & run:
   ```bash
   ./gradlew run
   ```
   Server: `http://localhost:8080`

## Testing
```bash
./gradlew test
```

## Postman
Import `postman/MRP.postman_collection.json`.
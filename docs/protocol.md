# Development Protocol (Summary)

## Architecture

The application uses a **layered architecture**:

1. **HTTP layer** – `Router` and handler classes in `com.mrp.http.handlers` deal only with HTTP: parsing path/query/body, calling the composition root’s services, and mapping results/exceptions to status codes and JSON. Handlers do not call DAOs directly; they receive service instances via constructor injection.

2. **Service layer** – `AuthService`, `UserService`, `MediaService`, `RatingService`, `RecommendationService` in `com.mrp.service` contain all business logic (registration validation, creator-only edit/delete, rating moderation and “1 like per user per rating”, comment visibility, recommendations). Services call DAOs for persistence and read-only queries.

3. **Data layer** – `UserDAO`, `MediaDAO`, `RatingDAO`, `FavoriteDAO` in `com.mrp.dao` execute SQL and map `ResultSet`s to models. They do not enforce business rules; ownership and validation live in services.

4. **Composition root** – `AppContext` in `com.mrp` creates one instance of each service. `MRPServer` builds an `AppContext`, passes it to `Router`, and `Router` constructs handlers with the appropriate service references. We use this simple composition root instead of a DI framework; low-level infrastructure (`DB`, `Config`, `Passwords`, `JSON`) stays static.

## Technical choices

- **Auth**: In-memory bearer tokens (`username-mrpToken`). All endpoints except `/api/users/register` and `/api/users/login` require `Authorization: Bearer <token>`. `AuthService` holds the token map per instance.
- **Persistence**: PostgreSQL schema: `users`, `media`, `ratings`, `rating_likes`, `favorites`, and a `leaderboard` view. `avg_score` on media is updated by services after rating changes; only confirmed ratings count toward the average. Comment visibility: unconfirmed comments are hidden from other users (author sees own).
- **Testing**: 20+ JUnit tests cover utilities, parsing, and service behaviour. Tests that call services use `new ServiceName()` where the service is now instance-based.

## Known limitations

- Token store is in-memory (no refresh or logout persistence).
- Password hashing is SHA-256 (suitable for demo; production would use e.g. bcrypt).

# MRP Specification Compliance Checklist

Use this alongside **MRP_Checklist_final (5).xlsx**. The Excel file cannot be read by the editor; export its rows to compare MUST-HAVEs and grading items.

---

## Implementation requirements

| Requirement | Status | Notes |
|-------------|--------|--------|
| REST server, no ASP.NET/Spring/JSP/JSF | OK | Built-in `HttpServer`, no framework |
| HTTP helper for protocol stack | OK | `com.sun.net.httpserver.HttpServer` |
| JSON serialization (e.g. Jackson) | OK | Jackson in `com.mrp.util.JSON` |
| PostgreSQL persistence | OK | JDBC, `db/schema.sql` |
| Postman collection or curl script | OK | `postman/MRP.postman_collection.json` |
| At least 20 unit tests | OK | 23+ test methods in `src/test` |

---

## HTTP and auth

| Requirement | Status | Notes |
|-------------|--------|--------|
| 2XX for success | OK | 200, 201 used |
| 4XX for client errors | OK | 400, 401, 403, 404, 405 |
| 5XX for server errors | OK | 500 in `Responses.error()` |
| Token-based auth; protect all except register/login | OK | Bearer in `AuthService.requireAuthUser()` |
| Login returns token (e.g. `username-mrpToken`) | OK | `AuthService.login()` |
| Profile: GET `/api/users/{username}/profile` with Bearer | OK | `UsersHandler.ProfileOrFavorites` |

---

## User features

| Requirement | Status | Notes |
|-------------|--------|--------|
| Register and login (unique credentials) | OK | POST register, POST login |
| View profile with personal statistics | OK | GET profile: totalRatings, averageScore, favoriteGenre |
| **Edit profile** | GAP | Only GET profile; no PUT for editing profile data |
| Create, update, delete media entries | OK | POST/GET/PUT/DELETE `/api/media`, creator-only edit/delete |
| Rate media (1–5 stars, optional comment) | OK | POST `/api/media/{id}/ratings` |
| Edit or delete own ratings | OK | PUT/DELETE `/api/ratings/{id}` |
| Like other users' ratings (1 like per rating) | OK | `rating_likes` table, one per user per rating; POST like |
| Mark media as favorites | OK | POST/DELETE favorites, GET favorites list |
| **View own rating history** | GAP | No dedicated “my ratings” endpoint; can infer from favorites + media ratings |
| Recommendations (genre + content similarity) | PARTIAL | Genre similarity OK; content similarity (media type, age restriction) not implemented |

---

## Media and ratings model

| Requirement | Status | Notes |
|-------------|--------|--------|
| Media: movie, series, game | OK | `media_type` CHECK |
| Title, description, type, year, genre(s), age restriction | OK | Schema and `Media` model |
| Creator-only edit/delete | OK | `MediaService` checks `MediaDAO.isCreator()` |
| List of ratings and average score | OK | GET media ratings, `avg_score` maintained |
| Rating: stars 1–5, optional comment, timestamp | OK | Schema, `created_at` / `updated_at` |
| Comment visible only after creator confirmation | OK | `confirmed` flag; comment hidden in list until confirmed |
| Likes on ratings | OK | `rating_likes` + count on rating |

---

## Use-cases

| Use-case | Status |
|----------|--------|
| Register and log in | OK |
| Manage media (CRUD) | OK |
| Rate and comment on media | OK |
| Like other users’ ratings | OK |
| Search by title (partial) | OK | `title` query param, LIKE |
| Filter by genre, type, year, age, rating | OK | `genre`, `type`, `year`, `ageMin`/`ageMax`, `minScore` |
| Sort by title, year, score | OK | `sort=title|year|score` |
| Mark/unmark favorites | OK |
| Public leaderboard (most active users) | OK | GET `/api/leaderboard`, view `leaderboard` |
| Recommendations (genre similarity) | OK |
| Recommendations (content similarity) | PARTIAL | Genre only; not media type/age restriction |

---

## Hand-ins (final submission)

| Item | Status |
|------|--------|
| Source code | OK |
| README.md with GitHub link | Add link if required (README exists) |
| Postman or curl | OK |
| protocol.md with architecture, tests, problems, time tracking | OK in `docs/protocol.md`; add time tracking if checklist requires it |

---

## Gaps to fix if the Excel checklist requires them

1. **Edit profile** – Add PUT `/api/users/{username}/profile` if “edit profile” is a MUST.
2. **Rating history** – Add e.g. GET `/api/users/{username}/ratings` returning the list of ratings by that user if “view own rating history” is a MUST.
3. **Recommendations content similarity** – Extend `RecommendationService` to filter by media type and age restriction in addition to genre if the checklist awards points for it.
4. **README GitHub link** – Insert your repo URL in README if the hand-in asks for it.
5. **Protocol time tracking** – Add estimated time per major part in `docs/protocol.md` if the checklist asks for it.

---

## Quick verification commands

- Run server: `.\gradlew.bat run`
- Run tests: `.\gradlew.bat test`
- Postman: import `postman/MRP.postman_collection.json` and run against `http://localhost:8080`

# Must Haves – Checklist (Yes/No)

Use this to fill in the Excel "Yes(1)/No(0)" column. The project **meets all 8** requirements.

| # | Requirement | Yes(1) / No(0) | Evidence |
|---|-------------|----------------|----------|
| 1 | **Uses C# or Java** | **1** | Project is Java (e.g. `build.gradle`, `com.mrp.*`). |
| 2 | **Implements a server listening to incoming clients** | **1** | `com.sun.net.httpserver.HttpServer` in `Router`; `MRPServer.main()` starts server on configurable port (default 8080). |
| 3 | **Builds without errors and runs successfully** | **1** | `.\gradlew.bat build` and `.\gradlew.bat run`; fixed `application.properties` so server starts. |
| 4 | **Uses pure-HTTP library only (no ASP, Spring, JSP, …)** | **1** | Only `HttpServer` (JDK) + Jackson for JSON; no Spring, no ASP, no JSP/JSF. |
| 5 | **Uses a Postgres Database for storing data** | **1** | PostgreSQL via JDBC (`org.postgresql`, `db/schema.sql`, `com.mrp.dao.*`). |
| 6 | **Prevents SQL injection** | **1** | All DB access uses `PreparedStatement` with `?` placeholders and `setObject`/`setInt`/`setString`; no string concatenation of user input into SQL. |
| 7 | **Does not use an OR-Mapping Library** | **1** | Raw JDBC only; no Hibernate, JPA, or other ORM. |
| 8 | **Implements at least 20 meaningful unit tests** | **1** | 23+ JUnit tests in `src/test` (services, config, JSON, passwords, models, router wiring, search, validation). |

**Summary:** You can mark **all 8** as **Yes (1)** in the Excel "Must Haves" sheet.

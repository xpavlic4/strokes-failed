# Strokes Failed

Post-round golf review. After a round, a player steps through it hole by hole, logs only the
shots that went badly for their handicap (lie, distance, club, slope, pin, why it went wrong),
and over time sees the conditions under which their worst shots happen.

Built on Spring Boot, Thymeleaf, htmx, Spring Security, Flyway and PostgreSQL. The project
started as a fork of Spring PetClinic; the PetClinic demo domain has been removed.

## What is in place

- **Accounts**: form login against the `players` table, self sign-up (can be switched off),
  roles `PLAYER` and `ADMIN`.
- **Courses** (shared by all players): only admins create and edit them. A course has tees
  (rating, slope), a hole card (par, length in metres, stroke index) and hazards per hole and
  shot (e.g. *tee shot: out of bounds left*, *approach: water right*).
- **Rounds, holes and shots**: schema and JPA entities, including conditions entered manually
  (wind, temperature, rain) and tournament/casual.
- **Bad-shot reasons**: fixed lists per shot type (tee, approach, around the green, putting) plus
  general ones, adapted to three handicap tiers (28+, 11-27, 10 and below), with "show all".
- **Strokes gained**: `SG = E(start) - E(end) - 1 - penalties`, with E interpolated from the
  `sg_baseline` table for the player's tier. Verdict: bad at or below -0.5 / -0.4 / -0.3
  (by tier), good above +0.2. The baseline values are a v1 approximation and can be tuned
  with a new migration.

The hole-by-hole round review UI is the next step.

## Run locally

Java 17 or later is required.

```bash
./mvnw spring-boot:run
```

This uses the default `dev` profile: in-memory H2 (PostgreSQL mode) with demo data. Open
<http://localhost:8080/> and sign in as `admin` / `admin` (admin) or `player` / `player`.

### Against PostgreSQL

```bash
docker compose up postgres
POSTGRES_PASS=strokes ADMIN_USERNAME=me ADMIN_PASSWORD=change-me ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Configuration (production, `postgres` profile)

| Variable | Purpose |
| --- | --- |
| `SPRING_PROFILES_ACTIVE=postgres` | use PostgreSQL instead of the dev H2 database |
| `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASS` | database connection; `POSTGRES_PASS` is required (no default) |
| `ADMIN_USERNAME`, `ADMIN_PASSWORD`, `ADMIN_NAME` | admin account created at startup if it does not exist |
| `APP_TIME_ZONE` | time zone for the default tee time of a new round (default `Europe/Vienna`) |
| `REGISTRATION_ENABLED` | `true` to let players sign themselves up (closed by default; always open in `dev`) |

The schema is owned by Flyway (`src/main/resources/db/migration`); Hibernate only validates it.
Demo data lives in `db/dev` and is only loaded by the `dev` profile.

## Build and test

```bash
./mvnw verify      # or ./gradlew build
```

`PostgresIntegrationTests` runs the migrations against PostgreSQL from `docker-compose.yml`
and is skipped when Docker is not available.

## License

Apache License 2.0, see [LICENSE.txt](LICENSE.txt). Originally based on
[Spring PetClinic](https://github.com/spring-projects/spring-petclinic).

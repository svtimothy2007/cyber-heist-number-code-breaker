# CYBER HEIST: NUMBER CODE BREAKER

A cyberpunk-themed number-guessing hacker game built with Java 21, Spring Boot 3.5,
Thymeleaf, Spring Security, Spring Data JPA/Hibernate, and MySQL.

## Quick start

1. **Create a MySQL database** (or let the app do it — the JDBC URL has
   `createDatabaseIfNotExist=true`):
   ```sql
   CREATE DATABASE cyber_heist_db;
   ```
2. **Set your DB credentials** in `src/main/resources/application.properties`
   (`spring.datasource.username` / `spring.datasource.password`).
3. **Build and run:**
   ```bash
   mvn clean package
   java -jar target/cyber-heist.jar
   ```
   or, for development:
   ```bash
   mvn spring-boot:run
   ```
4. Open **http://localhost:8080** and register a hacker identity.

Hibernate creates/updates all tables automatically on first run
(`spring.jpa.hibernate.ddl-auto=update`). A hand-written reference schema is
also provided at `db/schema.sql` if you'd rather manage migrations yourself
— in that case set `ddl-auto=validate` (or `none`) afterwards.

## Gameplay

- Pick a difficulty (Easy / Medium / Hard / Extreme) — each has its own
  secret-code range and hint generosity.
- You get **10 attempts** to guess the code. Every wrong guess returns one
  of four feedback tiers: Too High, Too Low, Very Close, Critical Range.
- Winning awards XP (scaled by difficulty and by how few attempts you used),
  levels you up, extends your win streak, and can unlock achievements.
- **Daily Challenge**: once per day (UTC), every player faces the same
  seeded code for a bonus XP payout.

## Project structure

```
src/main/java/com/cyberheist/game/
  config/        Spring Security config + startup achievement seeder
  controller/    MVC controllers (auth, dashboard, game, settings)
  dto/           Request/response payloads (registration, guesses, game state)
  entity/        JPA entities (User, Game, Guess, Achievement, UserAchievement, LeaderboardEntry)
  enums/         Difficulty, GameResult, HintType
  exception/     Custom exceptions + a @ControllerAdvice that hides stack traces
  repository/    Spring Data JPA repositories
  service/       Business logic (game engine, achievements, leaderboard, users)
  util/          Secret-code generation and hint-tier calculation

src/main/resources/
  templates/     Thymeleaf views (auth, dashboard, game, profile, leaderboard, achievements)
  static/css/    Cyberpunk design system (variables, base, components, animations, responsive)
  static/js/     Custom cursor, particle background, Web-Audio sound effects,
                 gameplay AJAX controller, Chart.js wiring

db/schema.sql    Optional hand-written reference schema
```

## Design notes

- **No external audio/image assets required.** Sound effects are synthesized
  in-browser with the Web Audio API (`static/js/sound.js`); the background
  particle field and custom cursor are drawn with Canvas/CSS. Bootstrap,
  Bootstrap Icons, Google Fonts, and Chart.js are pulled from public CDNs.
- **Security:** BCrypt password hashing, CSRF protection is left on (the
  gameplay AJAX calls read the token from a `<meta>` tag and send it as a
  header), and a global exception handler ensures no stack trace ever
  reaches the browser.
- **Persistence:** `Game.user` and `LeaderboardEntry.user` are mapped
  `EAGER` and the guess-history read path is wrapped in a single
  `@Transactional` service method — deliberate choices to avoid
  `LazyInitializationException`s given `spring.jpa.open-in-view=false`.

## A note on verifying the build

This project was written and reviewed in a sandboxed environment without
outbound network access, so `mvn clean package` could not be executed here
to download dependencies and produce a live build log. The code has been
manually reviewed end-to-end for compile-correctness (types, imports,
Lombok-generated accessors, JPA/Thymeleaf expression syntax, and the
JSON contract between the guess endpoint and its JavaScript consumer).
Please run `mvn clean package` in your own environment as the final
verification step, and let me know if anything surfaces — happy to help
fix it.

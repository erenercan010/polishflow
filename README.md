# PolishFlow – Smart Polish Vocabulary Trainer

A full-stack web application for learning Polish vocabulary with flashcards,
spaced repetition (SM-2), quizzes and progress tracking.

> **Status: Phase 3 (authentication).** Users can register, log in and log out;
> all other endpoints require a valid token. Vocabulary management is next.

## Tech stack

| Layer    | Technology                                             |
|----------|--------------------------------------------------------|
| Backend  | Java 21, Spring Boot 3.5, Spring Data JPA, Spring Security, JWT, Maven |
| Database | PostgreSQL, Flyway migrations                          |
| Frontend | React 19, TypeScript, Vite, React Router, Tailwind CSS, Lucide icons |
| Testing  | JUnit 5, Mockito, Spring Boot Test, Vitest, React Testing Library |

## Project structure

```
polishflow/
├── backend/                 Spring Boot REST API
│   ├── pom.xml              Maven dependencies
│   ├── mvnw, mvnw.cmd       Maven wrapper (no Maven install needed)
│   └── src/main/
│       ├── java/com/polishflow/
│       │   ├── config/      Spring configuration (security, CORS, OpenAPI)
│       │   ├── security/    JWT creation/checking and the request filter
│       │   ├── controller/  HTTP endpoints
│       │   ├── service/     Business logic
│       │   ├── repository/  Database access (Spring Data JPA)
│       │   ├── entity/      Classes mapped to database tables
│       │   ├── dto/         Request/response objects
│       │   └── exception/   Custom exceptions + global error handler
│       └── resources/
│           ├── application.yml
│           └── db/migration/   Flyway SQL migrations
├── frontend/                React single-page app
│   └── src/
│       ├── components/      Reusable UI pieces and route guards
│       ├── context/         Login state shared by all pages
│       ├── layouts/         Page frames (auth card, app shell)
│       ├── pages/           One component per screen
│       ├── services/        API calls
│       ├── types/           TypeScript types
│       ├── utils/           Validation and error-message helpers
│       └── i18n/            Interface text (Turkish)
├── database/                One-time local database setup script
├── docker-compose.yml       Optional PostgreSQL in Docker
└── .env.example             Template for local configuration
```

## Running locally

Prerequisites: JDK 21+, Node.js 20+, PostgreSQL 16+ (or Docker).

1. **Create the database** (once). Edit the password in
   `database/create-local-db.sql`, then run it as the `postgres` superuser:

   ```
   psql -U postgres -f database/create-local-db.sql
   ```

2. **Configure the environment.** Copy `.env.example` to `.env`, set
   `DB_PASSWORD` to the password you chose and `JWT_SECRET` to a random value
   (`openssl rand -base64 48`). `.env` is gitignored.

3. **Start the backend** (http://localhost:8081):

   ```
   cd backend
   ./mvnw spring-boot:run
   ```

   Flyway creates the tables on first start.

4. **Start the frontend** (http://localhost:5173):

   ```
   cd frontend
   npm install
   npm run dev
   ```

Open http://localhost:5173 and create an account.

## API documentation

With the backend running, Swagger UI is at http://localhost:8081/swagger-ui.html
and the raw OpenAPI document at http://localhost:8081/v3/api-docs.

Every error uses one JSON shape:

```json
{ "timestamp": "...", "status": 404, "code": "NOT_FOUND",
  "message": "Resource not found", "path": "/api/..." }
```

Validation errors additionally contain `fieldErrors` (field name → message).

## Authentication

| Endpoint                  | Access | Purpose                              |
|---------------------------|--------|--------------------------------------|
| `POST /api/auth/register` | public | Create an account, returns a token   |
| `POST /api/auth/login`    | public | Returns a token                      |
| `GET /api/users/me`       | token  | Profile of the token's owner         |

- Passwords are stored only as BCrypt hashes.
- Login returns a signed JWT (valid 24 hours by default). The browser sends it
  as `Authorization: Bearer <token>`; the server keeps no session.
- Every endpoint except the public ones above, `/api/health` and the API docs
  rejects requests without a valid token with `401`.
- The user id always comes from the verified token, never from the request, so
  one user cannot address another user's data.
- Login gives the same error for an unknown email and a wrong password.
- Errors carry a machine-readable `code` (e.g. `EMAIL_TAKEN`) that the frontend
  translates, which keeps the API independent of the interface language.

Known limitations: there are no refresh tokens and tokens cannot be revoked
before they expire; the token is kept in `localStorage`.

## Database

| Table             | Purpose                                         |
|-------------------|-------------------------------------------------|
| `users`           | Accounts (password stored as a hash)            |
| `vocabulary`      | A user's words                                  |
| `review_progress` | SM-2 spaced repetition state, one row per word  |
| `daily_goals`     | A user's daily targets, one row per user        |
| `daily_activity`  | What a user did on each calendar day            |
| `quiz_results`    | History of finished quizzes                     |

Design decisions:

- **Flyway owns the schema.** Hibernate runs with `ddl-auto: validate`, so it
  refuses to start if an entity and its table disagree, but never changes tables.
- **No derived data is stored.** `review_progress` has no `user_id` (the owner is
  the word's owner) and `quiz_results` has no `score` (it is computed from
  correct/total). Two copies of a fact can disagree; one cannot.
- **Duplicates are blocked by the database.** A unique index on
  `(user_id, lower(polish_word), lower(turkish_translation))` rejects the same
  word twice but still allows homonyms such as *zamek* (castle / lock).
- **Enums are stored as text** with CHECK constraints, so rows stay readable
  and reordering a Java enum cannot corrupt data.
- **Deleting cascades.** Removing a user removes their words; removing a word
  removes its review progress.

## Tests

```
cd backend  && ./mvnw test
cd frontend && npm test
```

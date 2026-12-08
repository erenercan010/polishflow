# PolishFlow – Smart Polish Vocabulary Trainer

A full-stack web application for learning Polish vocabulary with flashcards,
spaced repetition (SM-2), quizzes and progress tracking.

> **Status: Phase 1 (project setup).** The backend, frontend and database are
> wired together and verified with a health check. Features come in later phases.

## Tech stack

| Layer    | Technology                                             |
|----------|--------------------------------------------------------|
| Backend  | Java 21, Spring Boot 3.5, Spring Data JPA, Maven       |
| Database | PostgreSQL, Flyway migrations                          |
| Frontend | React 19, TypeScript, Vite, Tailwind CSS, Lucide icons |
| Testing  | JUnit 5, Mockito, Spring Boot Test, Vitest, React Testing Library |

## Project structure

```
polishflow/
├── backend/                 Spring Boot REST API
│   ├── pom.xml              Maven dependencies
│   ├── mvnw, mvnw.cmd       Maven wrapper (no Maven install needed)
│   └── src/main/
│       ├── java/com/polishflow/
│       │   ├── controller/  HTTP endpoints
│       │   ├── service/     Business logic
│       │   └── dto/         Request/response objects
│       └── resources/
│           ├── application.yml
│           └── db/migration/   Flyway SQL migrations
├── frontend/                React single-page app
│   └── src/
│       ├── components/      Reusable UI pieces
│       ├── services/        API calls
│       ├── types/           TypeScript types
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

2. **Configure the environment.** Copy `.env.example` to `.env` and set
   `DB_PASSWORD` to the password you chose. `.env` is gitignored.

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

Open http://localhost:5173 — all three rows should show "Çalışıyor".

## Tests

```
cd backend  && ./mvnw test
cd frontend && npm test
```

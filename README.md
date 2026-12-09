# PolishFlow – Daily Polish Lessons

A full-stack web application for learning everyday Polish from A1 to B2.
The application supplies the content: a shared catalog of words and
expressions organised into short daily lessons. Users only bring their own
progress, tracked with spaced repetition (SM-2), quizzes and statistics.

![Today page](docs/screenshots/02-today.png)

## Features

- **Levels and topics.** A1–B2, with real-life topics: greetings, shopping,
  transport, health, renting a flat, job search, the office and more.
- **One lesson a day.** 5–10 words and 3–5 expressions, each with Turkish and
  English translations, an example sentence, part of speech, pronunciation
  (text-to-speech) and a usage note.
- **Spaced repetition.** Finished lessons become flashcards scheduled with the
  SM-2 algorithm; every user has their own independent progress.
- **Practice quizzes.** Multiple choice both ways, typing the Polish and
  completing sentences, with instant feedback and an explanation after every
  answer.
- **Goals and statistics.** Daily review goal, current and longest streak,
  words by learning stage, weekly activity chart, quiz accuracy, progress per
  level.
- **Optional AI.** With a Claude API key on the server, any word can get an
  extra AI explanation, clearly labelled as AI-written. Without a key the app
  works exactly the same.
- **Turkish interface,** with all texts in one file so English or Polish can
  be added.

| Daily lesson | Review | Practice |
|---|---|---|
| ![Lesson](docs/screenshots/03-lesson.png) | ![Review](docs/screenshots/04-review.png) | ![Practice](docs/screenshots/05-practice.png) |

| Statistics | Catalog | Start page |
|---|---|---|
| ![Statistics](docs/screenshots/06-stats.png) | ![Catalog](docs/screenshots/07-catalog.png) | ![Start page](docs/screenshots/01-landing.png) |

PolishFlow started as a personal vocabulary notebook (see the Git history up
to "Add vocabulary management") and was then changed into a learning
platform, because learners come to learn, not to type word lists.

## Tech stack

| Layer    | Technology                                             |
|----------|--------------------------------------------------------|
| Backend  | Java 21, Spring Boot 3.5, Spring Data JPA, Spring Security, JWT, Maven |
| Database | PostgreSQL, Flyway migrations                          |
| Frontend | React 19, TypeScript, Vite, React Router, Tailwind CSS, Recharts, Lucide icons |
| AI (optional) | Claude API through the official Anthropic Java SDK         |
| Testing  | JUnit 5, Mockito, Spring Boot Test, Vitest, React Testing Library |
| Delivery | Docker, Docker Compose, nginx, GitHub Actions          |

## Project structure

```
polishflow/
├── backend/                 Spring Boot REST API
│   ├── pom.xml              Maven dependencies
│   ├── mvnw, mvnw.cmd       Maven wrapper (no Maven install needed)
│   └── src/main/
│       ├── java/com/polishflow/
│       │   ├── ai/          Optional AI explanations (Claude)
│       │   ├── content/     Loads and checks the lesson files
│       │   ├── config/      Spring configuration (security, CORS, OpenAPI, AI)
│       │   ├── security/    JWT creation/checking and the request filter
│       │   ├── controller/  HTTP endpoints
│       │   ├── service/     Business logic
│       │   ├── repository/  Database access (Spring Data JPA)
│       │   ├── entity/      Classes mapped to database tables
│       │   ├── dto/         Request/response objects
│       │   └── exception/   Custom exceptions + global error handler
│       └── resources/
│           ├── application.yml
│           ├── content/        Lessons as JSON files
│           └── db/migration/   Flyway SQL migrations
├── frontend/                React single-page app
│   └── src/
│       ├── components/      Reusable UI pieces and route guards
│       ├── hooks/           Data loading and debouncing
│       ├── context/         Login state shared by all pages
│       ├── layouts/         Page frames (auth card, app shell)
│       ├── pages/           One component per screen
│       ├── services/        API calls
│       ├── types/           TypeScript types
│       ├── utils/           Validation and error-message helpers
│       └── i18n/            Interface text (Turkish)
├── database/                One-time local database setup script
├── docs/screenshots/        Images used in this README
├── .github/workflows/       CI: tests, lint, build, Docker images
├── docker-compose.yml       The whole app (or only PostgreSQL) in Docker
└── .env.example             Template for local configuration
```

## Running with Docker

The quickest way: PostgreSQL, the API and the frontend in three containers.

```
cp .env.example .env        # set DB_PASSWORD and JWT_SECRET
docker compose up --build
```

Open http://localhost:3000. nginx serves the frontend and forwards `/api` to
the backend, so the browser talks to a single origin. The database keeps its
data in a Docker volume.

## Running locally (for development)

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

## Catalog and levels

| Endpoint                   | Purpose                                         |
|----------------------------|-------------------------------------------------|
| `GET /api/catalog`         | One page of the shared catalog                  |
| `GET /api/catalog/topics`  | The topics, for the filter                      |
| `PUT /api/users/me/level`  | Choose or change the level (`A1`, `A2`, `B1`, `B2`) |

`GET /api/catalog` accepts `search` (matches the Polish text and both
translations, case-insensitive), `level`, `topic`, `type` (`WORD`,
`EXPRESSION`), `page` and `size` (max 100). The catalog is read-only for users.

### Daily lesson

| Endpoint                            | Purpose                                         |
|-------------------------------------|-------------------------------------------------|
| `GET /api/lessons/today`            | Today's lesson, streak, reviews due, level progress |
| `POST /api/lessons/today/complete`  | Finish today's lesson                           |

**Today's lesson is the first lesson of the user's level that they have not
completed.** It is stored in `user_lessons` with today's date, so the page
shows the same lesson however often it is opened.

- Skipped days do not skip content: the unfinished lesson becomes today's again.
- Changing level replaces an unfinished lesson of today; a finished one stays.
- When every lesson of the level is done, there is no lesson until more
  content is added or the user moves up a level.
- Finishing a lesson creates review progress for each item, with the first
  review the next day, and records the day in `daily_activity`. Finishing
  twice changes nothing.
- The first request of the day locks the user row (`SELECT ... FOR UPDATE`),
  so two requests arriving together cannot both create a lesson.
- "Today" is the date in `APP_TIMEZONE` (default Europe/Warsaw).
- The streak counts days in a row with any learning activity. Today not yet
  studied does not break it, because there is still time until midnight.

### Reviews (SM-2)

| Endpoint                       | Purpose                                      |
|--------------------------------|----------------------------------------------|
| `GET /api/reviews/due`         | Cards due today, most overdue first (max 50) |
| `POST /api/reviews/{itemId}`   | Answer one card: `AGAIN`, `HARD`, `GOOD`, `EASY` |

The algorithm is in `Sm2Scheduler`, a class with no database or clock, so
every rule has a plain unit test (`Sm2SchedulerTest`).

| Answer  | SM-2 quality | Effect                                              |
|---------|--------------|-----------------------------------------------------|
| AGAIN   | 1            | Start over: back tomorrow, easiness factor −0.54    |
| HARD    | 3            | Correct, easiness factor −0.14                      |
| GOOD    | 4            | Correct, easiness factor unchanged                  |
| EASY    | 5            | Correct, easiness factor +0.10                      |

Correct answers space a card out to 1 day, then 6 days, then the previous
gap × easiness factor (never below 1.3). A gap of 21 days or more counts as
mastered.

- Only a card that is due can be answered (`409 REVIEW_NOT_DUE` otherwise),
  so a double-clicked button cannot push a card too far. The card's row is
  locked while the answer is applied.
- A card is looked up by user **and** item, so another user's card is `404`.
- Every answer is counted in `daily_activity.words_reviewed` and keeps the
  streak alive.

### Practice quizzes

| Endpoint                     | Purpose                                         |
|------------------------------|-------------------------------------------------|
| `POST /api/quizzes`          | A new quiz about the user's learned words (default 10 questions) |
| `POST /api/quizzes/results`  | Save a finished quiz                            |

Four kinds of question, chosen at random per word (`QuizGenerator`):

| Type                | The learner sees            | and                         |
|---------------------|-----------------------------|-----------------------------|
| `CHOOSE_TURKISH`    | Polish                      | picks the Turkish meaning   |
| `CHOOSE_POLISH`     | Turkish                     | picks the Polish            |
| `TYPE_POLISH`       | Turkish                     | types the Polish (words only) |
| `COMPLETE_SENTENCE` | Example sentence with a gap | picks the missing word      |

- Wrong options are taken from items of the same kind (word or expression),
  preferably of the same level, so the right answer does not stand out.
- A sentence question is only made when the word appears unchanged in its
  example. Polish words change their endings (*kawa*, *kawę*), so many
  examples cannot be used this way; the generator skips them.
- Typed answers ignore case, extra spaces and final punctuation. Missing
  Polish letters (*dziekuje* for *dziękuję*) count as "almost right": correct,
  but the proper spelling is shown.
- After every answer the word is explained: translation, example and usage.
- `QuizGeneratorTest` runs the generator over every item of the real content.

**Design decision:** questions are sent with their answers and the browser
checks them. That gives instant feedback and keeps the server stateless. A
result could be faked through the API, but the only person fooled would be
the learner; a leaderboard would need server-side checking instead.

### Goals and statistics

| Endpoint          | Purpose                                   |
|-------------------|-------------------------------------------|
| `GET /api/stats`  | Everything the statistics page shows      |
| `GET /api/goals`  | The daily review goal (default 20)        |
| `PUT /api/goals`  | Change it (5–200)                         |

- Words encountered, learning / reviewing / mastered, due today, lessons
  completed, current and longest streak, quiz accuracy, the last seven days
  and progress per level.
- The database does the counting (`group by`, `count`, `sum`), so the work in
  Java stays the same however long a user's history gets.
- The Today page shows how many cards were reviewed against the goal.
- `V4` drops the old "new words per day" goal: the daily lesson now decides
  that, so the setting no longer meant anything.
- The statistics page loads the chart library (Recharts) only when it is
  opened, which keeps the first download small. The weekly chart has a table
  view with the same numbers.

### Optional AI explanations

| Endpoint                                | Purpose                                   |
|-----------------------------------------|-------------------------------------------|
| `GET /api/ai/status`                    | Whether AI is switched on                 |
| `POST /api/ai/explanations/{itemId}`    | Grammar note, three new examples and a memory tip for one item |

The course content is written and checked by hand; AI only adds to it.

- **Optional.** Without `ANTHROPIC_API_KEY` the app starts normally, the AI
  buttons are hidden and the endpoint answers `503 AI_DISABLED`. If the AI
  service fails, the learner sees a short message and nothing else breaks.
- **Clearly labelled.** Every AI text carries a "Yapay zekâ ile oluşturuldu"
  badge, the model's name and a note that it may contain mistakes.
- **Grounded.** The prompt contains the course's own translation, example and
  usage note, and asks the model not to contradict them.
- **Structured output.** The model must answer in a fixed JSON shape
  (`AiExplanationContent`), so the page never has to parse free text.
- **Generated once, shared by all.** The catalog is shared, so each item is
  explained once and stored (`V5`, `ai_explanations`). Later requests are
  instant and free.
- **Cost limit.** One user can cause at most `AI_DAILY_LIMIT` (default 20)
  new explanations a day; stored ones do not count.
- **Key stays on the server.** It is read from the environment by the backend
  only, never sent to the browser and never logged.

To switch it on, put `ANTHROPIC_API_KEY=...` in `.env` (see `.env.example`)
and restart the backend. The model defaults to `claude-opus-5-5` and can be
changed with `AI_MODEL`.

### Natural Polish pronunciation

| Endpoint                         | Purpose                                     |
|----------------------------------|---------------------------------------------|
| `GET /api/tts/status`            | Whether server speech is on, and the voice  |
| `GET /api/tts?text=…&slow=false` | MP3 of a Polish word or sentence            |

Browsers read Polish only as well as the voices installed on the device; on
many machines there is no Polish voice at all and the browser silently uses
a Turkish or English one. So audio is generated on the server with an
**Azure AI Speech neural voice** (`pl-PL-ZofiaNeural` by default).

- **Explicit Polish.** The text is sent as SSML naming the `pl-PL` voice and
  language; the backend refuses to start with a non-Polish voice. Text is
  sent as UTF-8 and normalised (NFC), so ą ć ę ł ń ó ś ź ż arrive intact.
- **Words and sentences.** A single word is read a little slower (-10%) and
  clearly; phrases and sentences keep natural speed so their melody and
  rhythm stay intact. Every speaker button has a slower variant (🐌, -35% /
  -25%), produced by the voice itself (SSML prosody), not by stretching audio.
- **One audio service.** Every button uses `frontend/src/services/audioService.ts`:
  one sound at a time, loading and playing states, clear errors.
- **Generated once.** Each (voice, speed, text) is stored (`V6`, `tts_audio`)
  and served from there; the browser also keeps it for the session. A user
  can cause at most `TTS_DAILY_LIMIT` (default 300) new generations a day.
- **Never the wrong language.** If Azure is not configured or unreachable,
  the browser's own voice is used only if it is a Polish one (neural
  "Natural" voices preferred). Otherwise the learner sees "Lehçe ses şu an
  kullanılamıyor" instead of Polish read with a Turkish accent.
- **Key stays on the server.** `AZURE_SPEECH_KEY` is read by the backend only.

To switch it on, create a free (F0) *Speech* resource in the Azure portal and
put `AZURE_SPEECH_KEY` and `AZURE_SPEECH_REGION` (e.g. `westeurope`) in
`.env`. `TTS_VOICE` can be `pl-PL-ZofiaNeural`, `pl-PL-MarekNeural` or
`pl-PL-AgnieszkaNeural`. To compare voices, run
`node scripts/tts-voice-samples.mjs`: it writes the test sentences in every
Polish voice and speed to `tts-samples/index.html` (gitignored).

### Content

The learning content lives in JSON files, not in Java code or SQL:

```
backend/src/main/resources/content/
├── topics.json
└── lessons/a1/a1-01-greetings.json, ...
```

- Each lesson is one file with 5–10 words and 3–5 expressions on one topic.
- At startup the files are copied into the database. Every topic, lesson and
  item has a stable `code`: existing rows are updated, new ones are created,
  nothing is deleted (users' progress points at the items).
- The files are validated first (unknown fields, missing translations,
  duplicated Polish text, unknown topics, wrong item counts). The same checks
  run in `ContentFilesTest`, so a broken lesson file fails `mvnw test`.
- **Adding a lesson = adding a file.** No code or migration is needed.

The catalog has 283 lessons and 3,400 items, written for this project:

| Level | Lessons | Items |
|-------|---------|-------|
| A1    | 42      | 500   |
| A2    | 58      | 700   |
| B1    | 83      | 1,000 |
| B2    | 100     | 1,200 |

- Every item has an example sentence with its Turkish translation.
- Nouns carry grammatical gender and the plural; verbs carry aspect, the
  aspect pair, present/future forms, past forms and the imperative (`V7`,
  shown by `GrammarInfo` in the UI). The validator checks that these fields
  appear only on nouns and verbs and that the tense matches the aspect.
- A1 items also have a written pronunciation hint; for audio see
  *Natural Polish pronunciation* above.

New lessons are written in a compact one-line-per-item format under
`scripts/content-builder/src/<level>/` and turned into lesson files with
`python scripts/content-builder/build.py scripts/content-builder <lessons dir> <level> [--write]`,
which also reports duplicates against every shipped item.

## Database

| Table             | Purpose                                                    |
|-------------------|------------------------------------------------------------|
| `users`           | Accounts (password stored as a hash) and the chosen level  |
| `topics`          | Real-life themes: shopping, transport, health, ...         |
| `lessons`         | One day's content; ordered inside each level               |
| `catalog_items`   | Shared words and expressions; each belongs to one lesson   |
| `user_lessons`    | Which lesson a user was given on which day                 |
| `review_progress` | One user's SM-2 state for one catalog item                 |
| `daily_goals`     | A user's daily review goal (created when first changed)    |
| `daily_activity`  | What a user did on each calendar day                       |
| `quiz_results`    | History of finished quizzes                                |
| `ai_explanations` | AI-written extra explanations, one per catalog item        |

Design decisions:

- **Flyway owns the schema.** Hibernate runs with `ddl-auto: validate`, so it
  refuses to start if an entity and its table disagree, but never changes tables.
- **Shared content, personal progress.** A catalog item exists once, however
  many people learn it. Everything personal is in `user_lessons` and
  `review_progress`, which is why `review_progress` carries `user_id`.
- **An item belongs to exactly one lesson** (`catalog_items.lesson_id`), so no
  join table is needed and nobody is shown the same item as "new" twice. An
  item's level and topic are those of its lesson and are not stored again.
- **The daily lesson is stored, not computed.** `user_lessons` has one row per
  user and day, so refreshing the page always shows the same lesson.
- **No derived data is stored.** `quiz_results` has no `score` (it is computed
  from correct/total). Two copies of a fact can disagree; one cannot.
- **Enums are stored as text** with CHECK constraints, so rows stay readable
  and reordering a Java enum cannot corrupt data.

## Tests

```
cd backend  && ./mvnw test
cd frontend && npm test
```

- **Backend (166 tests):** services with Mockito (SM-2, streaks, daily
  lesson rules, quiz generation, statistics, AI caching and limits, speech caching and the exact Azure SSML request), web
  layer with MockMvc (security, validation, error codes), and the real lesson
  files (`ContentFilesTest`, and the quiz generator run over every item).
- **Frontend (61 tests):** pages rendered with React Testing Library the way
  a user uses them: login, onboarding, lesson, review, practice, statistics,
  goal setting, AI panel, and the audio service (one sound at a time, Polish-only fallback).
- **CI:** every push runs both test suites, the linter, the production build
  and the Docker image builds (`.github/workflows/ci.yml`).

## Deployment

The Docker images run anywhere that runs containers. A typical small setup:

- a managed PostgreSQL (for example Neon, Supabase, Render or Railway);
- the `backend` image with `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`,
  `JWT_SECRET` and, optionally, `ANTHROPIC_API_KEY` and
  `AZURE_SPEECH_KEY` / `AZURE_SPEECH_REGION` set as secrets;
- the `frontend` image (or the `dist` folder on any static host, with `/api`
  forwarded to the backend).

Secrets are only ever read from the environment; none is in the repository.

## Known limitations and next steps

- The lesson content (3,400 items) was written for this project and has not
  yet been reviewed by a native speaker.
- Login tokens cannot be revoked before they expire and are kept in
  `localStorage`; refresh tokens in an HttpOnly cookie would be safer.
- Quiz answers are checked in the browser (see *Practice quizzes*); a
  leaderboard would need server-side checking.
- The interface is Turkish only so far; the texts are already in one file
  (`frontend/src/i18n/tr.ts`) ready for translation.

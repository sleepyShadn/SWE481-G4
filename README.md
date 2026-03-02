# SWE481-G4

This project involves developing a full-stack web application that enables users to browse, search, and rent movies from the IMDb dataset. Inspired by the UC Irvine CS122B course project, the application includes multiple pages, backend services, database integration, user authentication, and key performance and security features, following the core functionality outlined on the CS122B project webpage.

## Group Members:

- Shadn Alsaif - ID: 443201150
- Shahad Almuhaisin - ID: 444200988
- Roaa Alshahri - ID: 444200999
- Mashael Albugami - ID: 442202218
- Ghadi Alayed - ID: 442202651

## Technical Stack:

- Database: PostgreSQL
- Frontend: Angular 2+
- Backend: Spring Boot Framework

---

## Repository Structure:

- `.github/workflows/` — GitHub checks (secret,Format etc.)
- `backend/` — Spring Boot project
- `frontend/` — Angular project
- `db/` — database scripts
  - `createtable.sql` — schema
  - `movie-data.sql` — dataset load
- `config/`
  - `.env.example` — environment variables template
- `README.md`
- `.gitignore`
- `body.json`- contains dummy data For testing the connection between frontend and backend through login feature (will be deleted)

---

## Environment Variables (Important):

### 1- Create local .env file:

Copy the example file and fill your local values:

- Copy `config/.env.example` → `config/.env`
- Edit `config/.env` and set your values

> `.env` must NOT be committed. It is ignored via `.gitignore`.

### Where the varibles in .env are used:

- Backend (Spring Boot): values are read from environment variables via `backend/src/main/resources/application.yml` during app startup.

### For calling APIs:

- Frontend (Angular): only uses `apiBaseUrl` to call the backend found in `frontend\src\environments\environment.ts` .

---

### Run the backend (Spring Boot):

From the project root, run:
cd backend
cd movie_web
./mvnw spring-boot:run

---

### Run the frontend (Angular):

From the project root, run:
cd frontend
npm install
npm start

---

## Database Setup (PostgreSQL):

### 1- Install PostgreSQL:

Install PostgreSQL and pgAdmin (or `psql`) on your machine.

### 2- Create Database (example):

> Note: The database you create below must match your local `.env` values (copied from `.env.example`).
> You may keep the default values from `.env.example`, or change them, but your SQL setup and `.env` must stay consistent.
> Create a database and a user (you may also use existing local roles if already created)

## 2.1- Open `psql` and run:

````sql
CREATE USER dbUser WITH PASSWORD 'your_password';
CREATE DATABASE moviedb OWNER dbUser;
GRANT ALL PRIVILEGES ON DATABASE moviedb TO dbUser;

> Note: Make sure you're using the correct database
> Before creating the schema, ensure you are connected to the same database you created above (e.g., `moviedb`) with the correct user (e.g., `dbUser`).
>If you run the next steps from the terminal like:
> `psql -d moviedb -U dbUser -f ...`
> then you are **already using** the `moviedb` database (no extra step needed).

> If you opened the interactive `psql` shell, switch to the database first:
> ```sql
> \c moviedb
> -- or connect as the user:
> \c moviedb dbUser
> ```
> If you changed `DB_NAME` / `DB_USER` in your `.env`, replace `moviedb` / `dbUser` in the commands with your own values.

## 2.2- create the database schema
From the project root, run:
psql -d moviedb -U dbUser -f scripts/createtable.sql

## 2.3- Load the IMDb dataset
From the project root, run:
psql -d moviedb -U dbUser -f scripts/movie-data.sql

## 2.4- Verify the dataset loaded successfully,
Run:
SELECT COUNT(*) FROM movies;
SELECT COUNT(*) FROM stars;
SELECT COUNT(*) FROM genres;
SELECT COUNT(*) FROM stars_in_movies;
SELECT COUNT(*) FROM genres_in_movies;
SELECT COUNT(*) FROM ratings;
````
## Testing & Quality Checks:

We validate the project using three complementary layers:

* **Backend tests (Spring Boot / Maven):** verify backend logic and API behavior.
* **E2E UI tests (Playwright):** verify user flows in a real browser (**currently using mocked API responses**, since full backend integration is still in progress).
* **API stress & robustness (k6):** stress and robustness testing for the **Single Movie** API endpoint under concurrent load and expected failure cases.

---

### Backend tests (Spring Boot / Maven):

Run backend tests from:

* **Path:** `backend/movie_web/`

```bash
cd backend/movie_web
./mvnw clean test
```

> Windows: if `./mvnw` doesn’t work, use `mvnw.cmd clean test`.

---

### E2E tests (Playwright):

Playwright tests live under the frontend project.

* **Path:** `frontend/`

```bash
cd frontend
npm ci
npx playwright install --with-deps
npx playwright test
```

---

### API stress & robustness (k6) — Single Movie (k6):

We use **k6** to run stress and robustness tests against the Single Movie endpoint:
`GET /api/v1/movies/movies/{movieId}`

#### Install k6 (Windows)

```powershell
winget install -e --id GrafanaLabs.k6
```

#### Run the Single Movie stress/robustness test (k6):

* **k6 script path:**
  `backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js`

Run:

```bash
k6 run backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js
```

---

## CI (GitHub Actions):

GitHub Actions workflows under `.github/workflows/` run automatically on Pull Requests and include:

* **Backend tests (Maven)**
* **E2E tests (Playwright)**
* **Stress & robustness (k6)**

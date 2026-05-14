# SWE481-G4: Movie Rental Platform

This project is a full-stack web application that allows users to browse, search, and rent movies from the IMDb dataset. The system is inspired by the UC Irvine CS122B project and features a robust architecture including HTTPS support, session-based authentication, cart and checkout functionality, automated testing, and CI quality checks.

---

## Group Members

- **Shadn Alsaif** — ID: 443201150
- **Shahad Almuhaisin** — ID: 444200988
- **Roaa Alshahri** — ID: 444200999
- **Mashael Albugami** — ID: 442202218
- **Ghadi Alayed** — ID: 442202651

---

## Technical Stack

* **Database:** PostgreSQL
* **Frontend:** Angular & Bootstrap
* **Backend:** Spring Boot
* **Testing:** JUnit 5, MockMvc, Vitest, Playwright, k6
* **Quality Checks:** ESLint, Prettier, GitHub Actions

---

## Repository Structure

```text
.github/workflows/      # GitHub Actions workflows for CI checks
backend/                # Spring Boot backend project
frontend/               # Angular frontend project
db/                     # Database scripts
  ├── createtable.sql   # Schema creation
  └── movie-data.sql    # Dataset loading
  └── performance-indexes  # Database Indexing
config/
  └── .env.example      # Template for local environment variables
README.md
.gitignore
body.json               # Optional local dummy request body used during development/testing
```

---

## Environment Variables

### 1. Create a local environment file

Copy the example file and fill in your local values:

```bash
cp config/.env.example config/.env
```

Edit `config/.env` and set your local values. This file must not be committed and is already ignored by `.gitignore`.

### 2. Where these variables are used

* **Backend:** Values are read from environment variables through `backend/movie_web/src/main/resources/application.yml`
* **Frontend:** API requests use `apiBaseUrl` from `frontend/src/environments/environment.ts`

### HTTPS and CORS Configuration

For Phase 6, the backend and frontend run over HTTPS during local development.

Backend HTTPS URL:

```text
https://localhost:8443
```

Frontend HTTPS URL:

```text
https://localhost:4200
```

The backend reads the allowed frontend origin from the `FRONTEND_URL` environment variable. If it is not provided, the backend uses the default configured in `application.yml`:

```yaml
app:
  cors:
    allowed-origin: ${FRONTEND_URL:https://localhost:4200}
```

The backend HTTPS port is configured as:

```yaml
server:
  port: ${BACKEND_PORT:8443}
```

The Angular frontend API base URL should point to the HTTPS backend:

```ts
apiBaseUrl: 'https://localhost:8443/api/v1'
```

---

## Running the Project with HTTPS

### Run the Backend

From the project root:

```bash
cd backend/movie_web
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
cd backend/movie_web
.\mvnw spring-boot:run
```

The backend runs with HTTPS on:

```text
https://localhost:8443
```

The backend uses a self-signed development certificate stored as:

```text
backend/movie_web/src/main/resources/keystore.p12
```

Because this is a self-signed local certificate, the browser may show a **"Not secure"** warning. This is expected during local development. To continue testing locally, open a backend HTTPS endpoint such as:

```text
https://localhost:8443/api/v1/movies/search
```

Then choose:

```text
Advanced → Proceed to localhost
```

### Run the Frontend

From the project root:

```bash
cd frontend
npm install
npm start
```

The frontend runs with HTTPS on:

```text
https://localhost:4200
```

The frontend is configured to call the HTTPS backend API:

```text
https://localhost:8443/api/v1
```

> Important: `npm start` should run Angular with SSL enabled for Phase 6. In `frontend/package.json`, the start script should be configured like this:

```json
"start": "ng serve --ssl true --host localhost --port 4200"
```

---

## Phase 6: HTTPS and Session-Based Authentication

For Phase 6, the project was updated to support HTTPS and server-side session authentication.

### HTTPS Support

The Spring Boot backend runs over HTTPS using a self-signed PKCS12 certificate configured in `application.yml`.

Backend HTTPS URL:

```text
https://localhost:8443
```

The Angular frontend also runs over HTTPS during development using Angular's SSL dev server.

Frontend HTTPS URL:

```text
https://localhost:4200
```

Since the certificates are self-signed for local development, browsers may show a **"Not secure"** warning. This is expected and does not mean HTTPS is disabled.

### Server-Side Session Authentication

Authentication was changed from JWT/localStorage-based authentication to server-side session authentication.

After a successful login:

1. The backend validates the user's email and password.
2. The backend creates an `HttpSession`.
3. The authenticated user's email and role are stored in the server-side session.
4. The browser receives a secure `JSESSIONID` cookie.
5. The frontend does not store authentication tokens in `localStorage`.

The session cookie is configured as:

```yaml
server:
  servlet:
    session:
      cookie:
        same-site: lax
        secure: true
        http-only: true
```

This means:

* `HttpOnly`: JavaScript cannot read the session cookie.
* `Secure`: the cookie is only sent over HTTPS.
* `SameSite=Lax`: helps reduce cross-site request risks.

### Backend Session Verification

The frontend verifies authentication by calling:

```text
GET /api/v1/auth/me
```

The backend checks the current server-side session. If the session is valid, the backend returns the authenticated user. If no valid session exists, the request is rejected.

Protected frontend routes such as `/cart` and `/checkout` depend on this backend verification. Users who are not logged in are redirected to the login page.

### No localStorage Authentication

The application does not store authentication tokens, JWTs, or login flags in `localStorage`.

The following are not used for authentication:

```text
auth_token
token
jwt
isLoggedIn
Authorization: Bearer ...
```

Authentication is controlled by the backend session instead.

---

## Database Setup PostgreSQL

> **Note:** After Phase 6, the credit card encryption enhancement requires a larger column size for encrypted credit card values. The `creditcards.id` column and the related `customers.ccid` reference column should both use `VARCHAR(500)`. If your local PostgreSQL schema was created before this update, open **pgAdmin** and update both columns from their previous `character varying` length to `500` to avoid checkout or customer credit card reference errors.

### 1. Install PostgreSQL

Install PostgreSQL and either pgAdmin or the `psql` command-line tool.

### 2. Create the database and user

Open `psql` and run the following commands:

```sql
CREATE USER dbUser WITH PASSWORD 'your_password';
CREATE DATABASE moviedb OWNER dbUser;
GRANT ALL PRIVILEGES ON DATABASE moviedb TO dbUser;
```

Make sure you are connected to the correct database before loading the schema.

Interactive `psql` command:

```text
\c moviedb
```

or:

```text
\c moviedb dbUser
```

If you changed `DB_NAME` or `DB_USER` in `.env`, replace `moviedb` and `dbUser` with your own values.

### 3. Create the schema

From the project root:

```bash
psql -d moviedb -U dbUser -f db/createtable.sql
```

### 4. Load the IMDb dataset

From the project root:

```bash
psql -d moviedb -U dbUser -f db/movie-data.sql
```

### 5. Verify the dataset

Run the following queries to ensure data populated correctly:

```sql
SELECT COUNT(*) FROM movies;
SELECT COUNT(*) FROM stars;
SELECT COUNT(*) FROM genres;
SELECT COUNT(*) FROM stars_in_movies;
SELECT COUNT(*) FROM genres_in_movies;
SELECT COUNT(*) FROM ratings;
```

---

# Phase 6 Performance Improvements and HTTPS and Session-Based Authentication

## Performance Improvement

To address the Phase 6 performance requirements, we improved data retrieval from both the database side and the application caching side.

### Database Query Optimization

We added a database optimization script at:
`db/performance-indexes.sql`

This file contains **PostgreSQL indexes** for the main movie retrieval operations, including movie search, browsing by title character, browsing by genre, sorting by rating, and loading related genres/stars. The indexes target frequently searched, sorted, and joined columns such as movie title, director, star name, rating, and movie IDs in join tables.

To apply these optimizations, the SQL statements in `db/performance-indexes.sql` can be copied and executed in **pgAdmin** using the Query Tool, or the file can be opened and executed directly from pgAdmin. After running the script, PostgreSQL creates the required indexes to reduce full table scans and make repeated retrieval operations faster.

We also configured **Hibernate batch fetching** to reduce repeated lazy-loading queries when mapping movie results with their related genres, stars, and ratings.

### Backend Caching

Backend caching was added for the main movie retrieval operations where repeated requests are expected. This includes movie search, browsing by genre, browsing by title character.

For movie search and browsing, the cache key includes the full request conditions such as filters, sorting, page number, and page size. This allows the backend to cache different result sets separately. For example, a request for page 0 with page size 10 is cached separately from page 1 or page size 50. This reduces repeated PostgreSQL calls when the same movie list or search result is requested again.

### Frontend In-Memory Caching

Frontend caching was also added using **Angular in-memory storage**.

- **Genres List:** The genres list is cached in the Angular movie service because genres rarely change. The frontend fetches the genres from the backend only once during the current app session, then reuses the cached list instead of repeatedly calling the `/genres` API.
- **Page State:** The movie list page state is stored in memory. When a user searches for movies, opens a movie details page, and then goes back, the previous search fields, sorting, pagination, and movie results are restored without repeating the same request again. This improves the user experience and avoids unnecessary API calls.

### Performance Measurement

Performance was tested using **Chrome DevTools Network Timing**. The main values checked were the total request time and the time spent waiting for the server response (TTFB). The focus was on important retrieval operations such as default movie loading, movie search, browsing by genre, browsing by title character, and movie details.

The goal was to keep important retrieval operations around **500 ms** where reasonably possible. Larger requests, such as page sizes 50 or 100, naturally require more data to be loaded, so database indexes and caching were used to improve these heavier cases and reduce repeated database work.

## Testing Documentation

### Types of Tests Implemented

**Backend:**

* Unit tests
* Controller tests
* Service tests
* Integration tests
* API endpoint tests using Spring Boot and MockMvc
* Stress / Robustness tests using k6 for the Single Movie API endpoint

**Frontend:**

- Unit / Component tests
- Angular page/component tests
- Frontend service tests
- End-to-end tests

---

## HTTPS and Session-Based Authentication

For Phase 6, the project was updated to support HTTPS and server-side session authentication.

### HTTPS Support

The Spring Boot backend runs over HTTPS using a self-signed PKCS12 certificate configured in `application.yml`.

Backend HTTPS URL:

```text
https://localhost:8443
```

The Angular frontend also runs over HTTPS during development using Angular's SSL dev server.

Frontend HTTPS URL:

```text
https://localhost:4200
```

Since the certificates are self-signed for local development, browsers may show a **"Not secure"** warning. This is expected and does not mean HTTPS is disabled.

### Server-Side Session Authentication

Authentication was changed from JWT/localStorage-based authentication to server-side session authentication.

After a successful login:

1. The backend validates the user's email and password.
2. The backend creates an `HttpSession`.
3. The authenticated user's email and role are stored in the server-side session.
4. The browser receives a secure `JSESSIONID` cookie.
5. The frontend does not store authentication tokens in `localStorage`.

The session cookie is configured as:

```yaml
server:
  servlet:
    session:
      cookie:
        same-site: lax
        secure: true
        http-only: true
```

This means:

- `HttpOnly`: JavaScript cannot read the session cookie.
- `Secure`: the cookie is only sent over HTTPS.
- `SameSite=Lax`: helps reduce cross-site request risks.

### Backend Session Verification

The frontend verifies authentication by calling:

```text
GET /api/v1/auth/me
```

The backend checks the current server-side session. If the session is valid, the backend returns the authenticated user. If no valid session exists, the request is rejected.

Protected frontend routes such as `/cart` and `/checkout` depend on this backend verification. Users who are not logged in are redirected to the login page.

### No localStorage Authentication

The application does not store authentication tokens, JWTs, or login flags in `localStorage`.

The following are not used for authentication:

```text
auth_token
token
jwt
isLoggedIn
Authorization: Bearer ...
```

Authentication is controlled by the backend session instead.

---

## Main Scenarios Tested

### Backend: Authentication

* Login with valid credentials creates a server-side session and returns user data.
* Login with invalid credentials returns an authentication error.
* `/api/v1/auth/me` returns the authenticated user when a valid session exists.
* `/api/v1/auth/me` rejects requests when no valid session exists.
* Logout invalidates the current server-side session.
* Authentication does not return JWT tokens.
* Authentication does not use `Authorization: Bearer` headers.
* Authentication does not store session data or tokens in `localStorage`.

### Backend: Cart

* Viewing the cart in a new session returns an empty cart.
* Adding a valid movie to the cart stores it in the session cart.
* Adding the same movie more than once increments quantity.
* Invalid cart payload returns 400 Bad Request.
* Updating quantity for an existing item works correctly.
* Updating quantity for a missing item returns 404 Not Found.
* Removing an item from the cart works correctly.
* Clearing the cart removes all session cart data.
* Checkout succeeds for valid request data.
* Checkout with an empty cart returns 400 Bad Request.
* Cart endpoints require a valid authenticated server-side session.

### Backend: Movies

* Searching movies returns paged results.
* Retrieving genres returns a valid list.
* Retrieving movies by genre returns paged results.
* Retrieving movies by title character returns paged results.
* Retrieving a movie by valid ID returns full movie details.
* Retrieving a missing movie returns 404.
* Retrieving a star by valid ID returns star details.
* Retrieving a missing star returns 404.

### Frontend: Login Page

* Login component renders correctly.
* Valid credentials trigger the authentication service.
* Loading state is shown while login is pending.
* Successful login redirects to `/movies`.
* Failed login displays backend error message.
* Missing backend error falls back to `"Invalid email or password"`.
* Submit button is disabled when the form is invalid.
* Submit button is enabled when valid credentials are entered.

### Frontend: Movie List Page

* Component initializes correctly.
* Title browse characters are generated from 0–9 and A–Z.
* Genres are loaded on initialization.
* Search calls the movie service with the correct mapped parameters.
* Empty search fields are converted to undefined before calling the service.
* Search uses the selected sort field and direction.
* Search uses the selected page size.
* Search does not run while loading is already in progress.
* Successful search updates movie list, total elements, and total pages.
* Failed search resets results and shows an error.
* Clearing search resets filters, pagination, and default sorting.
* Browse-by-genre UI toggles correctly and loads results/handles failures.
* Browse-by-title-character UI toggles correctly and loads results/handles failures.
* Sorting changes reset pagination and trigger a new search.
* Page size changes reset pagination and trigger a new search using selected items-per-page.
* Next-page, previous-page, and disabled-state pagination behaviors are tested.
* Add-to-cart success and failure are tested.
* Logout success and failure from the movie list page are tested.

### Frontend: Pages & Services

* **Single Movie Page:** Initializes correctly, details are loaded via route parameters, data is stored correctly, and genre names are formatted.
* **Single Star Page:** Initializes correctly, details are loaded via route parameters, and related movies are stored correctly.
* **Cart Page:** Initializes correctly, loads cart, displays empty state, renders rows, calculates total quantity, removes items, clears cart, validates quantity parsing, and handles backend errors.
* **Checkout Page:** Initializes correctly.
* **AuthService:** Logs in through the backend session endpoint, calls `/auth/me` to verify the current session, logs out by invalidating the backend session, and confirms no authentication token is stored in `localStorage`.
* **CartService:** Gets cart, adds to cart, updates quantity, removes items, clears cart, and handles backend errors.
* **MovieService:** Gets movie by ID, searches with query parameters, gets genres, and gets movies by genre/title character.

---

## End-to-End Testing Playwright

A Playwright E2E test validates the main user journey across the Angular frontend using mocked API responses. This ensures stable, repeatable UI tests without depending on the backend or database.

**User Flow Covered:**

- **Login:** Visit `/login`, enter valid credentials, verify redirect to `/movies`.
- **Search & Results:** Verify header, search using title field, wait for results, empty state, or error.
- **Add to Cart:** Select row, click add to cart, auto-accept browser alert.
- **Movie Details:** Verify navigation to `/movies/movies/:id` and correct title display.
- **Bidirectional Navigation:** Click star link, verify navigation to `/movies/stars/:id`, click movie link to return.
- **Cart Page:** Open cart via header, verify `/cart` navigation, verify cart table contains items.
- **Checkout:** Proceed to checkout, verify `/checkout` navigation, fill form, submit, verify success UI.
- **Back Navigation:** Test "Back to cart" and "Continue shopping" links.
- **Logout:** Click logout in header, verify redirect to `/login` and form visibility.

---

## Stress & Robustness Testing k6

Implemented using k6 targeting the backend Single Movie endpoint:

```text
GET /api/v1/movies/movies/{movieId}
```

### Stress Test

### Stress Test

### Robustness Test

* **Parameters:** Mixes valid and invalid movie IDs.
* **Validations:** Valid IDs return 200, invalid IDs return 404 with expected `"Movie not found"` message.
* **Thresholds:** `unexpected_fail_rate < 1%` and `p95 http_req_duration < 600ms`.

---

## Test File Locations

**Backend:**

* `backend/movie_web/src/test/java/com/example/movie_web/controller/`
* `backend/movie_web/src/test/java/com/example/movie_web/service/`
* `backend/movie_web/src/test/java/com/example/movie_web/integration/`
* **k6 Stress Script:** `backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js`
* **k6 Robustness Script:** `backend/movie_web/src/test/java/com/example/movie_web/single-movie-robustness.js`

**Frontend:**

- `frontend/src/app/pages/**/**/*.spec.ts`
- `frontend/src/app/services/*.spec.ts`
- `frontend/tests/e2e.spec.ts`
- `frontend/tests/mock-api.ts`

---

## How to Run the Tests

### Backend Unit & Integration Tests

```bash
cd backend/movie_web
./mvnw clean test
```

On Windows PowerShell:

```powershell
cd backend/movie_web
.\mvnw clean test
```

### Backend Stress & Robustness Tests

```bash
k6 run backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js
k6 run backend/movie_web/src/test/java/com/example/movie_web/single-movie-robustness.js
```

### Frontend Unit/Component Tests

```bash
cd frontend
npm test
```

or:

```bash
cd frontend
npm run test
```

### Frontend End-to-End Tests

```bash
cd frontend
npx playwright install --with-deps
npx playwright test
```

### Frontend Lint & Formatting Checks

```bash
cd frontend
npm run lint
npx prettier . --check
```

---

## Continuous Integration GitHub Actions

GitHub Actions workflows under `.github/workflows/` run automatically on pull requests and include:

* Backend tests using Maven
* Frontend checks
* E2E tests using Playwright
* Stress and robustness tests using k6
* Formatting and quality checks

---

## Notes for Local Development

* The backend and frontend use HTTPS locally .
* The local certificates are self-signed, so browser warnings are expected.
* Authentication uses server-side sessions and the `JSESSIONID` cookie.
* `localStorage` must not be used to store authentication state or tokens.
* Protected pages such as `/cart` and `/checkout` require a valid authenticated session.
* If requests fail because of certificate warnings, open the backend URL manually first and choose **Advanced → Proceed to localhost**.
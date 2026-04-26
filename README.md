# SWE481-G4: Movie Rental Platform

This project is a full-stack web application that allows users to browse, search, and rent movies from the IMDb dataset. The system is inspired by the UC Irvine CS122B project and features a robust architecture including authentication, cart and checkout functionality, automated testing, and CI quality checks.

## Group Members

* **Shadn Alsaif** — ID: 443201150
* **Shahad Almuhaisin** — ID: 444200988
* **Roaa Alshahri** — ID: 444200999
* **Mashael Albugami** — ID: 442202218
* **Ghadi Alayed** — ID: 442202651

---

## Technical Stack

* **Database:** PostgreSQL
* **Frontend:** Angular
* **Backend:** Spring Boot
* **Testing:** JUnit 5, MockMvc, Vitest, Playwright, k6
* **Quality Checks:** ESLint, Prettier, GitHub Actions

---

## Repository Structure

```text
.github/workflows/   # GitHub Actions workflows for CI checks
backend/             # Spring Boot backend project
frontend/            # Angular frontend project
db/                  # Database scripts
  ├── createtable.sql  # Schema creation
  └── movie-data.sql   # Dataset loading
config/
  └── .env.example     # Template for local environment variables
README.md
.gitignore
body.json            # Dummy data used temporarily for frontend/backend login testing

```

---

## Environment Variables

**1. Create a local environment file**
Copy the example file and fill in your local values:

```bash
cp config/.env.example config/.env

```

Edit `config/.env` and set your local values. This file must not be committed and is already ignored by `.gitignore`.

**2. Where these variables are used**

* **Backend:** Values are read from environment variables through `backend/src/main/resources/application.yml`
* **Frontend:** API requests use `apiBaseUrl` from `frontend/src/environments/environment.ts`

---

## Running the Project

### Run the Backend

From the project root:

```bash
cd backend/movie_web
./mvnw spring-boot:run

```

*On Windows:* `mvnw.cmd spring-boot:run`

### Run the Frontend

From the project root:

```bash
cd frontend
npm install
npm start

```

---

## Database Setup (PostgreSQL)

**1. Install PostgreSQL**
Install PostgreSQL and either pgAdmin or the `psql` command-line tool.

**2. Create the database and user**
Open `psql` and run the following commands:

```sql
CREATE USER dbUser WITH PASSWORD 'your_password';
CREATE DATABASE moviedb OWNER dbUser;
GRANT ALL PRIVILEGES ON DATABASE moviedb TO dbUser;

```

Make sure you are connected to the correct database before loading the schema.
Interactive `psql` command: `\c moviedb` or `\c moviedb dbUser` *(Note: If you changed DB_NAME or DB_USER in `.env`, replace `moviedb` and `dbUser` with your own values).*

**3. Create the schema**
From the project root:

```bash
psql -d moviedb -U dbUser -f db/createtable.sql

```

**4. Load the IMDb dataset**
From the project root:

```bash
psql -d moviedb -U dbUser -f db/movie-data.sql

```

**5. Verify the dataset**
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

## Cart and checkout (API)

Cart and checkout use **`/api/v1/cart`**. The cart is kept in the **HTTP session** (`SHOPPING_CART`), so the browser needs session cookies (e.g. `JSESSIONID`). The Angular app uses `withCredentials: true` and the base URL from `frontend/src/environments/environment.ts` (usually ends with `/api/v1`).

* **Cart:** `GET` and `POST` on `/api/v1/cart`, `PUT` / `DELETE` on `/api/v1/cart/{movieId}`, `DELETE` on `/api/v1/cart` to clear.
* **Checkout:** `POST /api/v1/cart/checkout`.

Session cart lines are **`movieId`** + **`quantity`**. JSON responses also include **`title`** (looked up from `movies`, or the id if not found) for the UI only—it is not written into the session.

Checkout expects **`Content-Type: application/json`**. It inserts one **`sales`** row per unit sold. Each **`movieId`** must exist in **`movies`**. A **`customers`** row with **`id = 1`** must exist. **`expirationDate`** cannot be before today. **`cardNumber`** is checked after stripping non-digits: **13–19** digits and **Luhn**-valid.

### Checkout request body

| Field | Type | Notes |
| ----- | ---- | ----- |
| `firstName` | string | Required |
| `lastName` | string | Required |
| `cardNumber` | string | Required; Luhn-valid, 13–19 digits after normalization |
| `expirationDate` | string (date) | Required ISO date (e.g. `"2030-12-31"`), not before today |

Example:

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "cardNumber": "4242424242424242",
  "expirationDate": "2030-12-31"
}
```

### Checkout success (200)

Same envelope as other cart calls (`success`, `message`, `data`). Example:

```json
{
  "success": true,
  "message": "Checkout successful",
  "data": {
    "saleDate": "2026-04-21",
    "customerId": 1,
    "saleIds": [42, 43, 44]
  }
}
```

* **`saleDate`** — date checkout ran on the server.
* **`customerId`** — fixed at **`1`** for now; that customer must exist.
* **`saleIds`** — one **`sales.id`** per unit; transactional insert, then session cart cleared.

### Checkout errors (400)

Often `{ "success": false, "message": "<text>" }`:

| `message` | Meaning |
| --------- | ------- |
| `Cart is empty` | No session cart or empty list |
| `Missing required payment fields` | Blank name/card or missing expiration |
| `Invalid cart format in session` | Bad cart entry shape |
| `Cart item must contain movieId and quantity >= 1` | Bad line |
| `Checkout is not available: missing default customer record (id=1)` | No customer row with id `1` |
| `Unknown movie in cart: <movieId>` | Movie id not in `movies` |
| `Expiration date must be today or in the future.` | Expiration in the past |
| `Invalid card number.` | Fails Luhn or length after normalization |
| `Checkout could not be completed (database constraint violation)` | DB insert failed; cart not cleared |

Invalid JSON or bean validation may return **`ErrorBody`** from `GlobalExceptionHandler` instead (Spring-style `status`, `error`, `message`, `path`). The frontend should tolerate **both** `{ success, message }` and **`ErrorBody`** on **400** when showing errors.

---

## Testing Documentation

### Types of Tests Implemented

**Backend:**

* Unit tests
* Controller tests
* Service tests
* Integration tests
* API endpoint tests using Spring Boot and MockMvc
* Stress / Robustness tests (k6-based load testing for the Single Movie API endpoint)

**Frontend:**

* Unit / Component tests
* Angular page/component tests
* Frontend service tests
* End-to-end tests

---

## Main Scenarios Tested

### Backend: Authentication

* Login with valid credentials returns a JWT token and user data
* Login with invalid credentials returns an error
* Retrieving the currently authenticated user works correctly
* Logout works with or without authorization header in the supported flow
* Stateless logout does not invalidate an already issued JWT token

### Backend: Cart

* Viewing the cart in a new session returns an empty cart
* Adding a valid movie to the cart stores it in the session
* Adding the same movie more than once increments quantity
* Invalid cart payload returns 400 Bad Request
* Updating quantity for an existing item works correctly
* Updating quantity for a missing item returns 404 Not Found
* Removing an item from the cart works correctly
* Clearing the cart removes all session cart data
* Checkout succeeds for valid request data
* Checkout with an empty cart returns 400 Bad Request

### Backend: Movies

* Searching movies returns paged results
* Retrieving genres returns a valid list
* Retrieving movies by genre returns paged results
* Retrieving movies by title character returns paged results
* Retrieving a movie by valid ID returns full movie details
* Retrieving a missing movie returns 404
* Retrieving a star by valid ID returns star details
* Retrieving a missing star returns 404

### Frontend: Login Page

* Login component renders correctly
* Valid credentials trigger the authentication service
* Loading state is shown while login is pending
* Successful login redirects to `/movies`
* Failed login displays backend error message
* Missing backend error falls back to "Login failed"
* Submit button is disabled when the form is invalid
* Submit button is enabled when valid credentials are entered

### Frontend: Movie List Page

* Component initializes correctly
* Title browse characters are generated from 0–9 and A–Z
* Genres are loaded on initialization
* Search calls the movie service with the correct mapped parameters
* Empty search fields are converted to undefined before calling the service
* Search uses the selected sort field and direction
* Search uses the selected page size
* Search does not run while loading is already in progress
* Successful search updates movie list, total elements, and total pages
* Failed search resets results and shows an error
* Clearing search resets filters, pagination, and default sorting
* Browse-by-genre UI toggles correctly and loads results/handles failures
* Browse-by-title-character UI toggles correctly and loads results/handles failures
* Sorting changes reset pagination and trigger a new search
* Page size changes reset pagination and trigger a new search using selected items-per-page
* Next-page, previous-page, and disabled-state pagination behaviors are tested
* Add-to-cart success and failure are tested
* Logout success and failure from the movie list page are tested

### Frontend: Pages & Services

* **Single Movie Page:** Initializes correctly, details loaded via route parameters, data stored correctly, genre names formatted.
* **Single Star Page:** Initializes correctly, details loaded via route parameters, related movies stored correctly.
* **Cart Page:** Initializes correctly, loads cart, displays empty state, renders rows, calculates total quantity, removes items, clears cart, validates quantity parsing (clamped to min 1), handles backend errors.
* **Checkout Page:** Initializes correctly.
* **AuthService:** Stores token, calls authenticated user endpoint, removes/keeps token on logout depending on success, checks login state.
* **CartService:** Gets cart, adds to cart, updates quantity, removes items, clears cart, handles backend errors.
* **MovieService:** Gets movie by ID, searches with query params, gets genres, gets movies by genre/title character.

---

## End-to-End Testing (Playwright)

A Playwright E2E test validates the main user journey across the Angular frontend using mocked API responses. This ensures stable, repeatable UI tests without depending on the backend or database.

**User Flow Covered:**

* **Login:** Visit `/login`, enter valid credentials, verify redirect to `/movies`.
* **Search & Results:** Verify header, search using title field, wait for results, empty state, or error.
* **Add to Cart:** Select row, click add to cart, auto-accept browser alert.
* **Movie Details:** Verify navigation to `/movies/movies/:id` and correct title display.
* **Bidirectional Navigation:** Click star link, verify navigation to `/movies/stars/:id`, click movie link to return.
* **Cart Page:** Open cart via header, verify `/cart` navigation, verify cart table contains items.
* **Checkout:** Proceed to checkout, verify `/checkout` navigation, fill form, submit, verify success UI.
* **Back Navigation:** Test "Back to cart" and "Continue shopping" links.
* **Logout:** Click logout in header, verify redirect to `/login` and form visibility.

---

## Stress & Robustness Testing (k6)

Implemented using k6 targeting the backend Single Movie endpoint: `GET /api/v1/movies/movies/{movieId}`

**Stress Test**

* **Parameters:** 200 virtual users for 2 minutes duration.
* **Validations:** Status is 200, content type is JSON, returned ID matches expected ID.
* **Thresholds:** `http_req_failed < 1%` and `p95 http_req_duration < 400ms`.

**Robustness Test**

* **Parameters:** Mixes valid and invalid movie IDs.
* **Validations:** Valid IDs return 200, invalid IDs return 404 with expected "Movie not found" message.
* **Thresholds:** `unexpected_fail_rate < 1%` and `p95 http_req_duration < 600ms`.

---

## Test File Locations

**Backend:**

* `backend/movie_web/src/test/java/com/example/movie_web/controller/`
* `backend/movie_web/src/test/java/com/example/movie_web/service/`
* `backend/movie_web/src/test/java/com/example/movie_web/integration/`
* **k6 Scripts:** `backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js` and `single-movie-robustness.js`

**Frontend:**

* `frontend/src/app/pages/**/**/*.spec.ts`
* `frontend/src/app/services/*.spec.ts`
* `frontend/tests/e2e.spec.ts`
* `frontend/tests/mock-api.ts`

---

## How to Run the Tests

**Backend Unit & Integration Tests**

```bash
cd backend/movie_web
./mvnw clean test

```

*On Windows:* `mvnw.cmd clean test`


**Backend Stress & Robustness Tests**

```bash
k6 run backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js
k6 run backend/movie_web/src/test/java/com/example/movie_web/single-movie-robustness.js

```

**Frontend Unit/Component Tests**

```bash
cd frontend
ng test

```

**Frontend End-to-End Tests**

```bash
cd frontend
npx playwright install --with-deps
npx playwright test

```

**Frontend Lint & Formatting Checks**

```bash
cd frontend
npm run lint
npx prettier . --check

```

---

## Continuous Integration (GitHub Actions)

GitHub Actions workflows under `.github/workflows/` run automatically on pull requests and include:

* Backend tests (Maven)
* Frontend checks
* E2E tests (Playwright)
* Stress and robustness tests (k6)
* Formatting and quality checks

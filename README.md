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

## Checkout API contract (internal REST)

This documents the **checkout** endpoint used by the Angular app (`CartService.checkout`). The cart lives in the **server HTTP session**; the browser must send cookies (`JSESSIONID`) on checkout requests (the frontend uses `withCredentials: true`).

**Base path (relative to backend context):** `/api/v1/cart`  
**Checkout:** `POST /api/v1/cart/checkout`

**Full URL example:** `{apiBaseUrl}/cart/checkout` where `apiBaseUrl` is the value in `frontend/src/environments/environment.ts` (typically ends with `/api/v1`).

### Prerequisites

* The same session must already contain a **non-empty** cart (via `POST /api/v1/cart`, etc.). If the session cart is missing or empty, checkout returns **400** with the business error envelope below.
* **Content-Type:** `application/json`
* **Database:** Checkout inserts one row into the PostgreSQL **`sales`** table for each purchased unit (`quantity` on each cart line). Each `movieId` in the cart must exist in **`movies`**. A **`customers`** row with **`id = 1`** must exist (see `customerId` below); the schema’s FK from `sales` to `customers` and `movies` is enforced at insert time.

### Request body (JSON)

| Field | Type | Constraints |
| ----- | ---- | ------------- |
| `firstName` | string | Required, non-blank (`@NotBlank` on `CheckoutRequest`) |
| `lastName` | string | Required, non-blank |
| `cardNumber` | string | Required, non-blank |
| `expirationDate` | string (JSON date) | Required; ISO-8601 **date** only, e.g. `"2030-12-31"` (`LocalDate` in `CheckoutRequest`) |

**Example:**

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "cardNumber": "1111-2222-3333-4444",
  "expirationDate": "2030-12-31"
}
```

### Success response (**200 OK**)

Envelope matches other cart endpoints: `success`, `message`, and `data`.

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

* **`saleDate`:** server date when checkout ran (`LocalDate`, serialized as an ISO date string).
* **`customerId`:** currently **fixed to `1`** (temporary until checkout is wired to the authenticated user). The row **must exist** in `customers` or checkout fails before any insert.
* **`saleIds`:** one database-generated **`sales.id`** (IDENTITY) per purchased unit (each cart line’s `quantity` produces that many inserts). Processing is **transactional**: if persistence fails, no sale rows from that request remain and the **session cart is not cleared**.
* On success, after all inserts commit, the **session cart is cleared** (`SHOPPING_CART` removed).

### Business-rule errors (**400 Bad Request**)

When `CartService.processCheckout` rejects the request, the body is a small map (not the global `ErrorBody` shape):

```json
{
  "success": false,
  "message": "Cart is empty"
}
```

Possible `message` values from checkout logic today:

| `message` | Meaning |
| --------- | ------- |
| `Cart is empty` | No session cart or empty list |
| `Missing required payment fields` | Blank name/card or null expiration (also guarded by `@Valid` for normal JSON bodies) |
| `Invalid cart format in session` | A cart entry is not a map |
| `Cart item must contain movieId and quantity >= 1` | Bad or missing `movieId` / `quantity` on a line |
| `Checkout is not available: missing default customer record (id=1)` | No `customers` row with id `1` |
| `Unknown movie in cart: <movieId>` | `movieId` is not present in `movies` |
| `Checkout could not be completed (database constraint violation)` | Insert failed (e.g. FK); the transaction is rolled back |

### Validation / parse errors (**400 Bad Request**)

If the JSON fails bean validation (`@Valid` on `CheckoutRequest`) or is malformed, `GlobalExceptionHandler` returns **`ErrorBody`** (different from the `{ success, message }` cart envelope):

```json
{
  "timestamp": "2026-04-21T12:00:00.123Z",
  "status": 400,
  "error": "Bad Request",
  "exception": "org.springframework.web.bind.MethodArgumentNotValidException",
  "message": "Validation failed: firstName: must not be blank; ...",
  "path": "/api/v1/cart/checkout"
}
```

Malformed JSON uses the same `ErrorBody` shape with `message` describing the parse error.

### Notes for frontend clients

* **200** cart-style responses: read `success` and `data` for checkout result fields.
* **400** responses may be either **`{ success: false, message }`** or **`ErrorBody`**; clients that display errors should handle **both** shapes until a future refactor unifies them.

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

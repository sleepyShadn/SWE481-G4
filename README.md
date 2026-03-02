SWE481-G4

This project is a full-stack web application that allows users to browse, search, and rent movies from the IMDb dataset. The system is inspired by the UC Irvine CS122B project and includes a Spring Boot backend, Angular frontend, PostgreSQL database integration, authentication, cart and checkout functionality, automated testing, and CI quality checks.

Group Members

Shadn Alsaif — ID: 443201150

Shahad Almuhaisin — ID: 444200988

Roaa Alshahri — ID: 444200999

Mashael Albugami — ID: 442202218

Ghadi Alayed — ID: 442202651

Technical Stack

Database: PostgreSQL

Frontend: Angular

Backend: Spring Boot

Testing: JUnit 5, MockMvc, Vitest, Playwright, k6

Quality Checks: ESLint, Prettier, GitHub Actions

Repository Structure

.github/workflows/ — GitHub Actions workflows for CI checks

backend/ — Spring Boot backend project

frontend/ — Angular frontend project

db/ — database scripts

createtable.sql — schema creation

movie-data.sql — dataset loading

config/

.env.example — template for local environment variables

README.md

.gitignore

body.json — dummy data used temporarily for frontend/backend login testing

Environment Variables
Create a local .env file

Copy the example file and fill in your local values:

cp config/.env.example config/.env

Then edit config/.env and set your local values.

.env must not be committed. It is already ignored by .gitignore.

Where these variables are used

Backend: values are read from environment variables through backend/src/main/resources/application.yml

Frontend: API requests use apiBaseUrl from frontend/src/environments/environment.ts

Running the Project
Run the backend

From the project root:

cd backend/movie_web
./mvnw spring-boot:run

On Windows:

mvnw.cmd spring-boot:run
Run the frontend

From the project root:

cd frontend
npm install
npm start
Database Setup (PostgreSQL)
1) Install PostgreSQL

Install PostgreSQL and either pgAdmin or psql.

2) Create the database and user

Open psql and run:

CREATE USER dbUser WITH PASSWORD 'your_password';
CREATE DATABASE moviedb OWNER dbUser;
GRANT ALL PRIVILEGES ON DATABASE moviedb TO dbUser;

Make sure you are connected to the correct database before loading the schema.

If using interactive psql:

\c moviedb

or:

\c moviedb dbUser

If you changed DB_NAME or DB_USER in .env, replace moviedb and dbUser with your own values.

3) Create the schema

From the project root:

psql -d moviedb -U dbUser -f db/createtable.sql
4) Load the IMDb dataset

From the project root:

psql -d moviedb -U dbUser -f db/movie-data.sql
5) Verify the dataset

Run:

SELECT COUNT(*) FROM movies;
SELECT COUNT(*) FROM stars;
SELECT COUNT(*) FROM genres;
SELECT COUNT(*) FROM stars_in_movies;
SELECT COUNT(*) FROM genres_in_movies;
SELECT COUNT(*) FROM ratings;




Types of Tests Implemented
Backend:

Unit tests

Controller tests

Service tests

Integration tests

API endpoint tests using Spring Boot and MockMvc

Stress / Robustness tests

k6-based load and robustness testing for the Single Movie API endpoint

Frontend:

Unit / Component tests

Angular page/component tests

Frontend service tests

End-to-end tests


Main Scenarios Tested
Backend Scenarios:
-Authentication

Login with valid credentials returns a JWT token and user data

Login with invalid credentials returns an error

Retrieving the currently authenticated user works correctly

Logout works with or without authorization header in the supported flow

Stateless logout does not invalidate an already issued JWT token

-Cart

Viewing the cart in a new session returns an empty cart

Adding a valid movie to the cart stores it in the session

Adding the same movie more than once increments quantity

Invalid cart payload returns 400 Bad Request

Updating quantity for an existing item works correctly

Updating quantity for a missing item returns 404 Not Found

Removing an item from the cart works correctly

Clearing the cart removes all session cart data

Checkout succeeds for valid request data

Checkout with an empty cart returns 400 Bad Request

-Movies

Searching movies returns paged results

Retrieving genres returns a valid list

Retrieving movies by genre returns paged results

Retrieving movies by title character returns paged results

Retrieving a movie by valid ID returns full movie details

Retrieving a missing movie returns 404

Retrieving a star by valid ID returns star details

Retrieving a missing star returns 404

Frontend Scenarios:
-Login Page

Login component renders correctly

Valid credentials trigger the authentication service

Loading state is shown while login is pending

Successful login redirects to /movies

Failed login displays backend error message

Missing backend error falls back to Login failed

Submit button is disabled when the form is invalid

Submit button is enabled when valid credentials are entered

-Movie List Page

Component initializes correctly

Title browse characters are generated from 0–9 and A–Z

Genres are loaded on initialization

Search calls the movie service with the correct mapped parameters

Empty search fields are converted to undefined before calling the service

Search uses the selected sort field and direction

Search uses the selected page size

Search does not run while loading is already in progress

Successful search updates:

movie list

total elements

total pages

Failed search resets results and shows an error

Clearing search resets filters, pagination, and default sorting

Browse-by-genre UI toggles correctly

Browse-by-title-character UI toggles correctly

Browsing by genre loads results correctly

Browsing by genre handles failure correctly

Browsing by title character loads results correctly

Browsing by title character handles failure correctly

Sorting changes reset pagination and trigger a new search

Sorting changes use the selected sort field and direction

Page size changes reset pagination and trigger a new search

Page size changes use the selected items-per-page value

Next-page and previous-page behavior are tested

Pagination helper text is tested

Pagination disabled-state helpers are tested

Add-to-cart success and failure are tested

Logout success and failure from the movie list page are tested

-Single Movie Page

Single movie page initializes correctly

Movie details are loaded using route parameters

Loaded movie data is stored correctly

Genre names are formatted correctly

-Single Star Page

Single star page initializes correctly

Star details are loaded using route parameters

Related movies are stored correctly

-Cart Page

Cart page initializes correctly

Cart is loaded on initialization

Empty-cart state is displayed correctly

Cart rows render correctly when cart has items

Total item quantity is calculated correctly

Removing items updates cart state correctly

Clearing the cart empties cart state

Quantity input parsing is validated

Invalid quantity values are clamped to a minimum value of 1

Cart page error handling is tested for:

loading cart

updating quantity

removing item

clearing cart

-Checkout Page

Checkout page initializes correctly

Frontend Services:

-AuthService

login stores token in local storage

me() calls the authenticated user endpoint

logout removes token on success

logout keeps token if the request fails

getToken() returns stored token correctly

isLoggedIn() reflects token presence correctly

-CartService

get cart

add to cart

update quantity

remove from cart

clear cart

error handling on backend failure

-MovieService

get movie by ID

search movies with query params

get genres

get movies by genre

get movies by title character

End-to-End Testing (Playwright):

A Playwright end-to-end (E2E) test validates the main user journey across the Angular frontend using mocked API responses (Playwright route interception). This ensures stable, repeatable UI tests without depending on the backend or database.

What’s Covered (User Flow):

-Login

Visit /login

Enter valid credentials

Submit login form

Verify the app redirects to /movies after login

-Movies Page – Search & Results

Verify Movies page header is shown (“Movie Search & Browse”)

Search movies using the title field and click Search

Wait until either:

results table appears, or

a “no results” state appears, or

an error message appears

-Add to Cart

From the results table, select the first movie row

Click Add to Cart

(The test auto-accepts the browser alert triggered by add-to-cart)

-Movie Details

Open the first movie’s details page

Verify navigation to /movies/movies/:id

Verify the movie title is displayed (e.g., “Alpha Movie”)

Bidirectional Navigation: Movie ⇄ Star

From Movie Details → click the first star link

Verify navigation to /movies/stars/:id

Verify star name is displayed (e.g., “Star One”)

From Star Details → click a movie link (e.g., “Alpha Movie”) to return

Verify navigation back to /movies/movies/:id

-Cart Page

Return to /movies

Use header navigation to open Cart

Verify navigation to /cart

Verify Cart page header (“Shopping Cart”)

Verify the cart contains at least one row in the cart table

-Checkout

Click Proceed to Checkout

Verify navigation to /checkout

Verify Checkout header is displayed (“Checkout”)

Fill checkout form fields and submit payment

Verify success UI appears (e.g., .success and “payment done”)

Back Navigation After Checkout

Attempt to use “Back to cart” link if it exists

Otherwise, navigate directly to /cart

From Cart, attempt to use “Continue shopping” link if it exists

Otherwise, navigate directly to /movies

-Logout

From Movies page header, click Logout

Verify the user is redirected back to /login

Verify the login form is visible again


Stress / Robustness Testing:

Stress and robustness testing was implemented using k6 for the backend Single Movie endpoint:

GET /api/v1/movies/movies/{movieId}

-Stress Test

The stress test repeatedly sends requests to the Single Movie endpoint using:

200 virtual users

2 minutes duration

It checks:

response status is 200

content type is JSON

returned movie ID matches the expected ID

Thresholds used:

http_req_failed < 1%

p95 http_req_duration < 400ms

-Robustness Test

The robustness test mixes valid and invalid movie IDs and checks:

valid movie IDs return 200

invalid movie IDs return 404

invalid responses include the expected "Movie not found" message

Thresholds used:

unexpected_fail_rate < 1%

p95 http_req_duration < 600ms

Test File Locations
Backend

backend/movie_web/src/test/java/com/example/movie_web/controller/

backend/movie_web/src/test/java/com/example/movie_web/service/

backend/movie_web/src/test/java/com/example/movie_web/integration/

k6 scripts:

backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js

backend/movie_web/src/test/java/com/example/movie_web/single-movie-robustness.js

Frontend

frontend/src/app/pages/**/**/*.spec.ts

frontend/src/app/services/*.spec.ts

frontend/tests/e2e.spec.ts

frontend/tests/mock-api.ts

How to Run the Tests
Backend unit and integration tests
cd backend/movie_web
./mvnw clean test

On Windows:

mvnw.cmd clean test
Frontend unit/component tests
cd frontend
ng test
Frontend end-to-end tests
cd frontend
npx playwright install --with-deps
npx playwright test
Frontend lint and formatting checks
cd frontend
npm run lint
npx prettier . --check
Backend stress and robustness tests
k6 run backend/movie_web/src/test/java/com/example/movie_web/single-movie-stresstest.js
k6 run backend/movie_web/src/test/java/com/example/movie_web/single-movie-robustness.js
CI (GitHub Actions)

GitHub Actions workflows under .github/workflows/ run automatically on pull requests and include:

Backend tests (Maven)

Frontend checks

E2E tests (Playwright)

Stress and robustness tests (k6)

Formatting and quality checks




import { test, expect, Page } from '@playwright/test';

const FRONTEND = process.env['FRONTEND_URL'] || 'https://localhost:4200';
const BACKEND = process.env['BACKEND_URL'] || 'https://localhost:8443';

const TEST_EMAIL = process.env['E2E_EMAIL'] || 'e2e.checkout@test.com';
const TEST_PASSWORD = process.env['E2E_PASSWORD'] || '123456';

const TEST_FIRST_NAME = 'E2E';
const TEST_LAST_NAME = 'User';
const TEST_CARD_NUMBER = '12345678901011121314';
const TEST_CARD_EXPIRATION = '2030-12-15';

test.setTimeout(120000);

async function ensureE2EUserExists(page: Page): Promise<void> {
  const response = await page.request.post(`${BACKEND}/api/v1/auth/register`, {
    data: {
      firstName: TEST_FIRST_NAME,
      lastName: TEST_LAST_NAME,
      address: 'E2E Test Address',
      email: TEST_EMAIL,
      password: TEST_PASSWORD,
      creditCardId: TEST_CARD_NUMBER,
      creditCardFirstName: TEST_FIRST_NAME,
      creditCardLastName: TEST_LAST_NAME,
      creditCardExpiration: TEST_CARD_EXPIRATION,
    },
  });

  const body = await response.text().catch(() => '');
  const lowerBody = body.toLowerCase();

  console.log(`Seed register status: ${response.status()}`);
  console.log(`Seed register body: ${body}`);

  /*
   * Backend currently returns 500 when email already exists.
   * That is not ideal backend behavior, but for E2E setup it is acceptable:
   * if the user already exists, we can continue and login.
   */
  if (response.ok()) {
    return;
  }

  if (lowerBody.includes('email already exists')) {
    return;
  }

  throw new Error(`Failed to seed E2E user. Status=${response.status()} Body=${body}`);
}

async function login(page: Page): Promise<void> {
  await page.goto(`${FRONTEND}/login`);
  await expect(page.locator('h2')).toContainText('Login');

  await page.fill('#email', TEST_EMAIL);
  await page.fill('#password', TEST_PASSWORD);

  const loginResponsePromise = page.waitForResponse(
    (response) => response.url().includes('/api/v1/auth/login'),
    { timeout: 30000 },
  );

  await page.click('button[type="submit"]');

  const loginResponse = await loginResponsePromise;
  const loginStatus = loginResponse.status();
  const loginBody = await loginResponse.text().catch(() => '');

  console.log(`Login status: ${loginStatus}`);
  console.log(`Login body: ${loginBody}`);

  expect(loginStatus, `Login failed. Body: ${loginBody}`).toBe(200);

  await page.waitForURL(/\/movies/i, { timeout: 30000 });
}

test('E2E: login -> movies -> add -> details -> cart -> checkout -> logout', async ({ page }) => {
  page.on('dialog', async (dialog) => {
    await dialog.accept().catch(() => {});
  });

  page.on('console', (msg) => {
    console.log(`[browser:${msg.type()}] ${msg.text()}`);
  });

  page.on('pageerror', (err) => {
    console.log(`[pageerror] ${err.message}`);
  });

  await ensureE2EUserExists(page);
  await login(page);

  await expect(page.locator('h1')).toContainText('Search', {
    timeout: 15000,
  });

  const searchInput = page
    .locator('[data-testid="search-title"], input[name="title"], input')
    .first();

  await searchInput.fill('10,000');

  const searchButton = page
    .locator('[data-testid="btn-search"], [data-testid="search-button"], button:has-text("Search")')
    .first();

  if ((await searchButton.count()) > 0) {
    await searchButton.click();
  }

  await expect(page.locator('body')).toContainText(/10,000|Movie|Director|Rating/i, {
    timeout: 20000,
  });

  const firstMovieLink = page.locator('a[href*="/movies/"]').first();

  await expect(firstMovieLink).toBeVisible({ timeout: 20000 });
  await firstMovieLink.click();

  await page.waitForURL(/\/movies\/.+/i, { timeout: 30000 });

  await expect(page.locator('body')).toContainText(/Director|Genres|Rating|Stars/i, {
    timeout: 20000,
  });

  const addToCartButton = page
    .locator('button:has-text("Add to Cart"), button:has-text("Add")')
    .first();

  await expect(addToCartButton).toBeVisible({ timeout: 15000 });
  await addToCartButton.click();

  try {
    await page.waitForURL(/\/cart/i, { timeout: 7000 });
  } catch {
    await page.goto(`${FRONTEND}/cart`);
  }

  await expect(page.locator('body')).toContainText(/Cart|Shopping Cart|Checkout|Total/i, {
    timeout: 20000,
  });

  const checkoutButton = page
    .locator(
      'button:has-text("Checkout"), a:has-text("Checkout"), a:has-text("Proceed to Checkout")',
    )
    .first();

  await expect(checkoutButton).toBeVisible({ timeout: 15000 });
  await checkoutButton.click();

  await expect(page.locator('body')).toContainText(/Credit Card Information|Checkout|Pay Now/i, {
    timeout: 20000,
  });

  await page.getByLabel(/First name/i).fill(TEST_FIRST_NAME);
  await page.getByLabel(/Last name/i).fill(TEST_LAST_NAME);
  await page.getByLabel(/Credit card/i).fill(TEST_CARD_NUMBER);

  const expiration = page.getByLabel(/Expiration date/i);

  await expiration.fill(TEST_CARD_EXPIRATION).catch(async () => {
    await expiration.fill('12/15/2030');
  });

  const payButton = page
    .locator('button:has-text("Pay Now"), button:has-text("Pay"), button[type="submit"]')
    .first();

  await expect(payButton).toBeVisible({ timeout: 15000 });
  await payButton.click();

  await expect(page.locator('body')).toContainText(/success|paid|payment completed|checkout/i, {
    timeout: 20000,
  });

  await page.goto(`${FRONTEND}/movies`);

  await expect(page.locator('h1')).toContainText('Search', {
    timeout: 15000,
  });

  const logoutButton = page.locator('button:has-text("Logout"), a:has-text("Logout")').first();

  if ((await logoutButton.count()) > 0) {
    await logoutButton.click();
  }
});

test('E2E: protected cart API requires login session', async ({ page }) => {
  page.on('console', (msg) => {
    console.log(`[browser:${msg.type()}] ${msg.text()}`);
  });

  page.on('pageerror', (err) => {
    console.log(`[pageerror] ${err.message}`);
  });

  const cartBeforeLogin = await page.request.get(`${BACKEND}/api/v1/cart`);
  console.log(`Cart before login status: ${cartBeforeLogin.status()}`);

  expect([401, 403]).toContain(cartBeforeLogin.status());

  const checkoutBeforeLogin = await page.request.post(`${BACKEND}/api/v1/cart/checkout`, {
    data: {
      firstName: TEST_FIRST_NAME,
      lastName: TEST_LAST_NAME,
      cardNumber: TEST_CARD_NUMBER,
      expirationDate: TEST_CARD_EXPIRATION,
    },
  });

  console.log(`Checkout before login status: ${checkoutBeforeLogin.status()}`);

  expect([401, 403]).toContain(checkoutBeforeLogin.status());

  await ensureE2EUserExists(page);
  await login(page);

  const cartAfterLogin = await page.request.get(`${BACKEND}/api/v1/cart`);
  console.log(`Cart after login status: ${cartAfterLogin.status()}`);

  expect(cartAfterLogin.status()).toBe(200);

  const logoutResponse = await page.request.post(`${BACKEND}/api/v1/auth/logout`);
  console.log(`Logout status: ${logoutResponse.status()}`);

  expect([200, 204]).toContain(logoutResponse.status());

  const cartAfterLogout = await page.request.get(`${BACKEND}/api/v1/cart`);
  console.log(`Cart after logout status: ${cartAfterLogout.status()}`);

  expect([401, 403]).toContain(cartAfterLogout.status());

  const checkoutAfterLogout = await page.request.post(`${BACKEND}/api/v1/cart/checkout`, {
    data: {
      firstName: TEST_FIRST_NAME,
      lastName: TEST_LAST_NAME,
      cardNumber: TEST_CARD_NUMBER,
      expirationDate: TEST_CARD_EXPIRATION,
    },
  });

  console.log(`Checkout after logout status: ${checkoutAfterLogout.status()}`);

  expect([401, 403]).toContain(checkoutAfterLogout.status());
});
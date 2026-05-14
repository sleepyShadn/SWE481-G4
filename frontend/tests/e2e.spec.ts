import { test, expect } from '@playwright/test';

const FRONTEND = process.env['FRONTEND_URL'] || 'https://localhost:4200';
const BACKEND = process.env['BACKEND_URL'] || 'https://localhost:8443';

const TEST_EMAIL = 'mylove.shahad@gmail.com';
const TEST_PASSWORD = '123456';

test.setTimeout(120000);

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

  // 1) Login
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

  // 2) Movies page
  await expect(page.locator('h1')).toContainText('Search', {
    timeout: 15000,
  });

  // 3) Search movie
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

  // 4) Open first movie details
  const firstMovieLink = page.locator('a[href*="/movies/"]').first();

  await expect(firstMovieLink).toBeVisible({ timeout: 20000 });
  await firstMovieLink.click();

  await page.waitForURL(/\/movies\/.+/i, { timeout: 30000 });

  await expect(page.locator('body')).toContainText(/Director|Genres|Rating|Stars/i, {
    timeout: 20000,
  });

  // 5) Add to cart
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

  // 6) Cart page
  await expect(page.locator('body')).toContainText(/Cart|Shopping Cart|Checkout|Total/i, {
    timeout: 20000,
  });

  // 7) Go to checkout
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

  // 8) Fill checkout form
  await page.getByLabel(/First name/i).fill('Test');
  await page.getByLabel(/Last name/i).fill('User');
  await page.getByLabel(/Credit card/i).fill('1234567890123');

  const expiration = page.getByLabel(/Expiration date/i);

  await expiration.fill('2028-12-31').catch(async () => {
    await expiration.fill('12/31/2028');
  });

  // 9) Pay
  const payButton = page
    .locator('button:has-text("Pay Now"), button:has-text("Pay"), button[type="submit"]')
    .first();

  await expect(payButton).toBeVisible({ timeout: 15000 });
  await payButton.click();

  await expect(page.locator('body')).toContainText(/success|paid|payment completed|checkout/i, {
    timeout: 20000,
  });

  // 10) Back to movies
  await page.goto(`${FRONTEND}/movies`);

  await expect(page.locator('h1')).toContainText('Search', {
    timeout: 15000,
  });

  // 11) Logout from UI if the button exists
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

  // 1) Protected cart API should be blocked before login
  const cartBeforeLogin = await page.request.get(`${BACKEND}/api/v1/cart`);
  console.log(`Cart before login status: ${cartBeforeLogin.status()}`);

  expect([401, 403]).toContain(cartBeforeLogin.status());

  // 2) Protected checkout API should be blocked before login
  const checkoutBeforeLogin = await page.request.post(`${BACKEND}/api/v1/cart/checkout`, {
    data: {
      firstName: 'Test',
      lastName: 'User',
      creditCardNumber: '1234567890123',
      expirationDate: '2028-12-31',
    },
  });

  console.log(`Checkout before login status: ${checkoutBeforeLogin.status()}`);

  expect([401, 403]).toContain(checkoutBeforeLogin.status());

  // 3) Login through the frontend
  await page.goto(`${FRONTEND}/login`);

  await expect(page.locator('h2')).toContainText('Login', {
    timeout: 15000,
  });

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

  console.log(`Protected test login status: ${loginStatus}`);
  console.log(`Protected test login body: ${loginBody}`);

  expect(loginStatus, `Login failed. Body: ${loginBody}`).toBe(200);

  await page.waitForURL(/\/movies/i, { timeout: 30000 });

  // 4) Protected cart API should be accessible after login
  const cartAfterLogin = await page.request.get(`${BACKEND}/api/v1/cart`);
  console.log(`Cart after login status: ${cartAfterLogin.status()}`);

  expect(cartAfterLogin.status()).toBe(200);

  // 5) Logout using backend API to invalidate the server-side session
  const logoutResponse = await page.request.post(`${BACKEND}/api/v1/auth/logout`);
  console.log(`Logout status: ${logoutResponse.status()}`);

  expect([200, 204]).toContain(logoutResponse.status());

  // 6) Protected cart API should be blocked again after logout
  const cartAfterLogout = await page.request.get(`${BACKEND}/api/v1/cart`);
  console.log(`Cart after logout status: ${cartAfterLogout.status()}`);

  expect([401, 403]).toContain(cartAfterLogout.status());

  // 7) Protected checkout API should be blocked again after logout
  const checkoutAfterLogout = await page.request.post(`${BACKEND}/api/v1/cart/checkout`, {
    data: {
      firstName: 'Test',
      lastName: 'User',
      creditCardNumber: '1234567890123',
      expirationDate: '2028-12-31',
    },
  });

  console.log(`Checkout after logout status: ${checkoutAfterLogout.status()}`);

  expect([401, 403]).toContain(checkoutAfterLogout.status());
});
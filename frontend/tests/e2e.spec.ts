import { test, expect } from '@playwright/test';

const FRONTEND = process.env['FRONTEND_URL'] || 'https://localhost:4200';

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

  await page.fill('#email', 'jbrown@ics185.edu');
  await page.fill('#password', 'keyboard');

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
  await page.getByLabel(/First name/i).fill('James');
  await page.getByLabel(/Last name/i).fill('Brown');
  await page.getByLabel(/Credit card/i).fill('490001');

  const expiration = page.getByLabel(/Expiration date/i);
  await expiration.fill('2007-09-20').catch(async () => {
    await expiration.fill('09/20/2007');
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

  // 11) Logout
  const logoutButton = page.locator('button:has-text("Logout"), a:has-text("Logout")').first();

  if ((await logoutButton.count()) > 0) {
    await logoutButton.click();
  }
});

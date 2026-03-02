import { test, expect } from '@playwright/test';
import { mockApi } from './mock-api';

const FRONTEND = 'http://localhost:4200';

async function waitForMoviesReady(page: any, timeout = 20000) {
  const table = page.locator('[data-testid="movies-table"]');
  const noResults = page.locator('.no-results');
  const err = page.locator('p.error');

  await Promise.race([
    table.waitFor({ state: 'visible', timeout }),
    noResults.waitFor({ state: 'visible', timeout }),
    err.waitFor({ state: 'visible', timeout }),
  ]);
}

test('E2E: login -> movies -> add -> details <-> star -> cart -> checkout -> back -> logout', async ({
  page,
}) => {
  test.setTimeout(120000);

  await mockApi(page);
  page.on('dialog', async (d) => d.accept().catch(() => {}));

  // 1) Login
  await page.goto(`${FRONTEND}/login`, { waitUntil: 'domcontentloaded' });
  await page.fill('#email', 'admin@demo.com');
  await page.fill('#password', 'admin123');
  await page.click('button[type="submit"]');

  // Should navigate to /movies
  await page.waitForURL(/\/movies/i, { timeout: 30000 });
  await expect(page.locator('h1')).toHaveText('Movie Search & Browse', { timeout: 15000 });

  // 2) Search
  await page.fill('[data-testid="search-title"]', 'Mock');
  await page.click('[data-testid="btn-search"]');
  await waitForMoviesReady(page, 20000);

  const table = page.locator('[data-testid="movies-table"]');
  await expect(table).toBeVisible({ timeout: 15000 });

  // 3) Add first movie to cart
  const firstRow = table.locator('tbody tr').first();
  await expect(firstRow).toBeVisible({ timeout: 15000 });
  await firstRow.locator('button.add-cart-btn').click();

  // 4) Open first movie details
  const firstMovieLink = firstRow.locator('a.movie-link');
  await expect(firstMovieLink).toBeVisible({ timeout: 15000 });
  await firstMovieLink.click();

  await page.waitForURL(/\/movies\/movies\/.+/i, { timeout: 20000 });
  await expect(page.locator('h1')).toContainText('Alpha Movie', { timeout: 20000 });

  // 5) Movie -> Star
  const firstStarLink = page.locator('ul li a').first();
  await expect(firstStarLink).toBeVisible({ timeout: 15000 });
  await firstStarLink.click();

  await page.waitForURL(/\/movies\/stars\/.+/i, { timeout: 20000 });
  await expect(page.locator('h1')).toHaveText('Star One', { timeout: 20000 });

  // 6) Star -> Movie
  const backMovieLink = page.locator('a', { hasText: 'Alpha Movie' }).first();
  await expect(backMovieLink).toBeVisible({ timeout: 15000 });
  await backMovieLink.click();

  await page.waitForURL(/\/movies\/movies\/.+/i, { timeout: 20000 });
  await expect(page.locator('h1')).toContainText('Alpha Movie', { timeout: 20000 });

  // 7) Go to Cart from header
  await page.goto(`${FRONTEND}/movies`, { waitUntil: 'domcontentloaded' });
  await page.click('a.nav-btn:has-text("Cart")');
  await page.waitForURL(/\/cart/i, { timeout: 20000 });
  await expect(page.locator('h1')).toHaveText('Shopping Cart', { timeout: 15000 });

  // Cart should have rows
  const cartRows = page.locator('table.cart-table tbody tr');
  await expect(cartRows.first()).toBeVisible({ timeout: 15000 });

  // 8) Proceed to checkout
  const proceedBtn = page.locator('a.btn.btn-success', { hasText: 'Proceed to Checkout' });
  await expect(proceedBtn).toBeVisible({ timeout: 15000 });
  await proceedBtn.click();

  await page.waitForURL(/\/checkout/i, { timeout: 20000 });
  await expect(page.locator('h2')).toHaveText('Checkout', { timeout: 15000 });

  // 9) Fill checkout + Pay
  await page.fill('input[name="firstName"]', 'A');
  await page.fill('input[name="lastName"]', 'B');
  await page.fill('input[name="cardNumber"]', '4111111111111111');
  await page.fill('input[name="expirationDate"]', '2030-01-01');
  await page.click('button[type="submit"]');

  await expect(page.locator('.success')).toBeVisible({ timeout: 20000 });
  await expect(page.locator('.success h3')).toHaveText(/payment done/i);

  // 10) Back navigation: checkout -> cart -> movies

  const backToCartLink = page.locator('a', { hasText: /back to cart/i });
  if (await backToCartLink.count()) {
    await backToCartLink.first().click();
  } else {
    await page.goto(`${FRONTEND}/cart`, { waitUntil: 'domcontentloaded' });
  }

  await page.waitForURL(/\/cart/i, { timeout: 20000 });
  await expect(page.locator('h1')).toHaveText('Shopping Cart', { timeout: 15000 });

  const continueShopping = page.locator('a', { hasText: /continue shopping/i });
  if (await continueShopping.count()) {
    await continueShopping.first().click();
  } else {
    await page.goto(`${FRONTEND}/movies`, { waitUntil: 'domcontentloaded' });
  }

  await page.waitForURL(/\/movies/i, { timeout: 20000 });
  await expect(page.locator('h1')).toHaveText('Movie Search & Browse', { timeout: 15000 });

  // 11) Logout from header
  await page.click('button.nav-btn.logout-btn:has-text("Logout")');
  await page.waitForURL(/\/login/i, { timeout: 20000 });

  await expect(page.locator('button[type="submit"]')).toBeVisible({ timeout: 15000 });
});

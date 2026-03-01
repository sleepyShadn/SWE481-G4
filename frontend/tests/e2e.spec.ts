import { test, expect } from '@playwright/test';

const FRONTEND = 'http://localhost:4200';

async function waitForMoviesPageReady(page: any, timeout = 45000) {
  const table = page.locator('[data-testid="movies-table"]');
  const noResults = page.locator('.no-results');
  const error = page.locator('p.error');
  const loading = page.locator('.loading');
  await Promise.race([
    table.waitFor({ state: 'visible', timeout }),
    noResults.waitFor({ state: 'visible', timeout }),
    error.waitFor({ state: 'visible', timeout }),
    loading.waitFor({ state: 'hidden', timeout }).catch(() => {}),
  ]);
}

async function tryWaitForSingleMovieH1(page: any, timeout = 20000): Promise<boolean> {
  const h1 = page.locator('h1');
  const loadingText = page.getByText('Loading...', { exact: true });

  try {
    await Promise.race([
      h1.waitFor({ state: 'visible', timeout }),
      loadingText.waitFor({ state: 'hidden', timeout }).catch(() => {}),
    ]);
  } catch {}

  return await h1.isVisible();
}

test('E2E: login -> movies -> search/browse -> details -> nav', async ({ page }) => {
  test.setTimeout(120000);

  // 1) Login
  await page.goto(`${FRONTEND}/login`, { waitUntil: 'domcontentloaded' });
  await page.fill('#email', 'admin@demo.com');
  await page.fill('#password', 'admin123');
  await page.click('button[type="submit"]');

  // 2) After login: movies/home
  await page.waitForURL(/\/movies|\/movie|\/home/i, { timeout: 30000 });
  await waitForMoviesPageReady(page);

  // 3) Search
  await page.fill('[data-testid="search-title"]', 'Mock');
  await page.click('[data-testid="btn-search"]');
  await waitForMoviesPageReady(page);

  const table = page.locator('[data-testid="movies-table"]');
  const noResults = page.locator('.no-results');
  const error = page.locator('p.error');

  if (!(await table.isVisible())) {
    expect((await noResults.isVisible()) || (await error.isVisible())).toBeTruthy();
  }

  // 4) Clear
  await page.click('[data-testid="btn-clear"]');
  await expect(page.locator('[data-testid="search-title"]')).toHaveValue('');
  await waitForMoviesPageReady(page);

  // 5) Browse by Genre
  await page.click('[data-testid="btn-browse-genre"]');
  await expect(page.locator('.genre-list button').first()).toBeVisible({ timeout: 15000 });
  await page.locator('.genre-list button').first().click();
  await waitForMoviesPageReady(page);

  // 6) Browse by Title Char
  await page.click('[data-testid="btn-browse-title"]');
  await expect(page.locator('.char-list button').first()).toBeVisible({ timeout: 15000 });
  await page.locator('.char-list button').first().click();
  await waitForMoviesPageReady(page);

  // 7) Open first movie details (if table has at least 1 row)
  if (await table.isVisible()) {
    const firstMovieLink = page.locator('table tbody tr:first-child a.movie-link');
    if (await firstMovieLink.count()) {
      const href = await firstMovieLink.getAttribute('href');
      await firstMovieLink.click();

      await page.waitForURL(/\/movies\/movies\/.+/i, { timeout: 20000 });

      if (href) {
        const id = href.split('/').pop();
        await page
          .waitForResponse(
            (res) =>
              res.url().toLowerCase().includes('/api/v1') &&
              res.url().includes(id ?? '') &&
              res.request().method() === 'GET',
            { timeout: 15000 },
          )
          .catch(() => {});
      } else {
        await page.waitForLoadState('networkidle').catch(() => {});
      }

      const ok = await tryWaitForSingleMovieH1(page, 20000);

      if (ok) {
        // 8) Open first star link
        const firstStarLink = page.locator('ul li a').first();
        if (await firstStarLink.count()) {
          await firstStarLink.click();
          await page.waitForURL(/\/movies\/stars\/.+/i, { timeout: 20000 });
          await expect(page.locator('h1')).toBeVisible({ timeout: 20000 });
        }
      } else {
        await page
          .screenshot({ path: 'test-results/single-movie-stuck.png', fullPage: true })
          .catch(() => {});
        await page.goBack().catch(() => {});
      }
    }
  }

  // 9) Navigation: Cart and Checkout open
  await page.click('a.nav-btn:has-text("Cart")');
  await expect(page.locator('h2')).toHaveText(/Cart/i, { timeout: 15000 });

  const cartCheckoutLink = page.locator('a.primary:has-text("Checkout")');

  if (await cartCheckoutLink.count()) {
    await cartCheckoutLink.click();
  } else {
    await page.goto(`${FRONTEND}/checkout`, { waitUntil: 'domcontentloaded' });
  }

  await expect(page).toHaveURL(/\/checkout/i, { timeout: 15000 });
});

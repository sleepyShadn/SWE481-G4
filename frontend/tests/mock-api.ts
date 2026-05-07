import type { Page } from '@playwright/test';

type CartItem = { movieId: string; quantity: number };

const ANY_API = '**/api/**';

function safeJson(req: any): any | null {
  try {
    const raw = req.postData?.();
    if (!raw) return null;
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export async function mockApi(page: Page) {
  let cart: CartItem[] = [];

  const movies = [
    {
      id: 'm1',
      title: 'Alpha Movie',
      year: 2020,
      director: 'Director A',
      rating: 8,
      genres: [{ id: 1, name: 'Action' }],
      stars: [{ id: 's1', name: 'Star One' }],
    },
    {
      id: 'm2',
      title: 'Beta Movie',
      year: 2021,
      director: 'Director B',
      rating: 7.5,
      genres: [{ id: 2, name: 'Drama' }],
      stars: [{ id: 's2', name: 'Star Two' }],
    },
  ];

  const genres = [
    { id: 1, name: 'Action' },
    { id: 2, name: 'Drama' },
  ];

  const ok = <T>(data?: T) => ({ success: true as const, data });
  const fail = (message: string) => ({ success: false as const, message });

  await page.route(ANY_API, async (route) => {
    const req = route.request();
    const url = req.url();
    const method = req.method();

    // -------------------------
    // AUTH
    // -------------------------
    if (
      method === 'POST' &&
      (/(\/api)?\/auth\/login\b/i.test(url) || /\/api\/auth\/login\b/i.test(url))
    ) {
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({ token: 'fake-jwt-token' }),
      });
    }

    if (
      method === 'POST' &&
      (/(\/api)?\/auth\/logout\b/i.test(url) || /\/api\/auth\/logout\b/i.test(url))
    ) {
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({}),
      });
    }
    // -------------------------
    // MOVIES
    // -------------------------
    if (method === 'GET' && /\/movies\/genres\b/i.test(url)) {
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(genres),
      });
    }

    if (method === 'GET' && /\/movies\/search\b/i.test(url)) {
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          content: movies,
          pageNumber: 0,
          pageSize: 10,
          totalElements: movies.length,
          totalPages: 1,
        }),
      });
    }

    if (method === 'GET' && /\/movies\/by-genre\/\d+\b/i.test(url)) {
      const m = url.match(/\/movies\/by-genre\/(\d+)\b/i);
      const gid = m ? Number(m[1]) : 1;
      const filtered = movies.filter((x) => Number(x.genres?.[0]?.id) === gid);
      const content = filtered.length ? filtered : movies;

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          content,
          pageNumber: 0,
          pageSize: 10,
          totalElements: content.length,
          totalPages: 1,
        }),
      });
    }

    if (method === 'GET' && /\/movies\/by-title-char\/[A-Z0-9]\b/i.test(url)) {
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          content: [movies[0]],
          pageNumber: 0,
          pageSize: 10,
          totalElements: 1,
          totalPages: 1,
        }),
      });
    }

    if (method === 'GET' && /\/movies\/movies\/[^/?#]+/i.test(url)) {
      const id = url.split('/movies/movies/')[1]?.split(/[/?#]/)[0] ?? 'm1';
      const found = movies.find((m) => m.id === id) ?? movies[0];

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(found),
      });
    }

    if (method === 'GET' && /\/movies\/stars\/[^/?#]+/i.test(url)) {
      const id = url.split('/movies/stars/')[1]?.split(/[/?#]/)[0] ?? 's1';

      const star =
        id === 's2'
          ? {
              id: 's2',
              name: 'Star Two',
              birthYear: 1988,
              movies: [{ id: 'm2', title: 'Beta Movie', year: 2021 }],
            }
          : {
              id: 's1',
              name: 'Star One',
              birthYear: 1990,
              movies: [{ id: 'm1', title: 'Alpha Movie', year: 2020 }],
            };

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(star),
      });
    }

    // -------------------------
    // CART
    // -------------------------
    if (method === 'GET' && /\/cart\b/i.test(url) && !/\/checkout\b/i.test(url)) {
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(ok({ cart })),
      });
    }

    // POST /cart
    if (method === 'POST' && /\/cart\b/i.test(url) && !/\/checkout\b/i.test(url)) {
      const data = safeJson(req) as { movieId?: string; quantity?: number } | null;

      const movieId = data?.movieId ?? 'm1';
      const qty = Math.max(1, Number(data?.quantity ?? 1));

      const existing = cart.find((x) => x.movieId === movieId);
      if (existing) existing.quantity += qty;
      else cart.push({ movieId, quantity: qty });

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(ok({ cart })),
      });
    }

    // PUT /cart/:movieId
    if (method === 'PUT' && /\/cart\/[^/?#]+/i.test(url)) {
      const movieId = url.split('/cart/')[1]?.split(/[/?#]/)[0] ?? '';
      const data = safeJson(req) as { quantity?: number } | null;
      const qty = Math.max(1, Number(data?.quantity ?? 1));

      const existing = cart.find((x) => x.movieId === movieId);
      if (existing) existing.quantity = qty;

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(ok({ cart })),
      });
    }

    // DELETE /cart/:movieId
    if (method === 'DELETE' && /\/cart\/[^/?#]+/i.test(url) && !/\/checkout\b/i.test(url)) {
      const movieId = url.split('/cart/')[1]?.split(/[/?#]/)[0] ?? '';
      cart = cart.filter((x) => x.movieId !== movieId);

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(ok({ cart })),
      });
    }

    // DELETE /cart (clear)
    if (method === 'DELETE' && /\/cart\b/i.test(url) && !/\/checkout\b/i.test(url)) {
      cart = [];
      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(ok({})),
      });
    }

    // POST /cart/checkout
    if (method === 'POST' && /\/cart\/checkout\b/i.test(url)) {
      if (cart.length === 0) {
        return route.fulfill({
          status: 400,
          contentType: 'application/json',
          body: JSON.stringify(fail('Cart is empty')),
        });
      }

      cart = [];

      return route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify(
          ok({
            saleDate: '2026-03-02',
            customerId: 123,
            saleIds: [1001, 1002],
          }),
        ),
      });
    }

    return route.fallback();
  });
}

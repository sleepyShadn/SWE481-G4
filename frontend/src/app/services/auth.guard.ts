import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Route guard used to protect pages that require login.
 *
 * Phase 6 requirement:
 * - Do not trust localStorage.
 * - Do not check fake frontend state like isLoggedIn = true.
 * - Ask the backend whether the current browser session is authenticated.
 *
 * Flow:
 * 1. Call /api/v1/auth/me.
 * 2. Backend checks the server-side session.
 * 3. If session is valid, allow route access.
 * 4. If session is missing/invalid, redirect to login with returnUrl so the user
 *    can resume after signing in (login reads returnUrl safely).
 */
export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  return auth.me().pipe(
    map(() => true),
    catchError(() => {
      void router.navigate(['/login'], { queryParams: { returnUrl: state.url } });
      return of(false);
    }),
  );
};

import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

interface LoginResponse {
  token: string;
}

export interface MeResponse {
  email: string;
}

/**
 * AuthService handles:
 * - calling backend auth endpoints (login/me/logout)
 * - saving/removing JWT token in localStorage
 *
 * Backend endpoints:
 * - POST {base}/api/auth/login  -> returns token
 * - GET  {base}/api/auth/me     -> requires Authorization header
 * - POST {base}/api/auth/logout -> 204 (stateless)
 *
 * Note:
 * - With JWT, "logout" is mostly client-side: remove token.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'auth_token';

  // Base URL of backend, ex: http://localhost:8080
  private readonly base = environment.apiBaseUrl;

  constructor(private readonly http: HttpClient) {}

  /**
   * Login with email/password.
   * Saves token returned from backend into localStorage.
   */
  login(body: { email: string; password: string }) {
    return this.http
      .post<LoginResponse>(`${this.base}/auth/login`, body)
      .pipe(tap((res) => localStorage.setItem(this.TOKEN_KEY, res.token)));
  }

  /**
   * Returns current user info from backend.
   * Requires Authorization header (added by interceptor).
   */
  me(): Observable<MeResponse> {
    return this.http.get<MeResponse>(`${this.base}/auth/me`);
  }
  /**
   * Logout endpoint (optional server call).
   * Always removes token locally on success.
   *
   * FIXME:
   * - If you want to log out even when server call fails, clear token before calling backend.
   */
  logout() {
    return this.http
      .post<void>(`${this.base}/auth/logout`, {})
      .pipe(tap(() => localStorage.removeItem(this.TOKEN_KEY)));
  }

  /** Returns JWT token from localStorage (used by interceptor/guard). */
  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  /** Quick check: user is considered logged in if token exists. */
  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}

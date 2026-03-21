import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

export interface LoginResponse {
  token: string;
}

export interface MeResponse {
  email: string;
  role?: string;
}

/**
 * AuthService handles:
 * - calling backend auth endpoints (login/me/logout)
 * - saving/removing JWT token in localStorage
 *
 * Backend endpoints:
 * - POST {base}/auth/login  -> returns token
 * - GET  {base}/auth/me     -> requires Authorization header
 * - POST {base}/auth/logout -> 204 (stateless)
 *
 * Note:
 * - With JWT, logout here is mostly client-side after server success:
 *   if logout succeeds, token is removed from localStorage.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly base = environment.apiBaseUrl;

  constructor(private readonly http: HttpClient) {}

  /**
   * Login with email/password.
   * Saves token returned from backend into localStorage.
   */
  login(body: { email: string; password: string }): Observable<LoginResponse> {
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
   * Calls backend logout endpoint.
   * Removes token from localStorage only if request succeeds.
   */
  logout(): Observable<void> {
    return this.http
      .post<void>(`${this.base}/auth/logout`, {})
      .pipe(tap(() => localStorage.removeItem(this.TOKEN_KEY)));
  }

  /**
   * Returns JWT token from localStorage.
   */
  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  /**
   * Quick check: user is considered logged in if token exists.
   */
  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}

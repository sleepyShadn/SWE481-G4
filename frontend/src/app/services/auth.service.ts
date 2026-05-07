import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { Observable } from 'rxjs';

/**
 * Response returned by the backend for the authenticated user.
 *
 * Important:
 * - There is no JWT token here anymore.
 * - Authentication is stored in a server-side session.
 * - The browser only sends the session cookie automatically.
 */
export interface MeResponse {
  email: string;
  role?: string;
}

/**
 * Request body used when registering a new customer.
 */
export interface RegisterRequest {
  firstName: string;
  lastName: string;
  address: string;
  email: string;
  password: string;
  creditCardId: string;
  creditCardFirstName: string;
  creditCardLastName: string;
  creditCardExpiration: string;
}

/**
 * Response returned after successful registration.
 */
export interface RegisterResponse {
  email: string;
  role?: string;
}

/**
 * AuthService handles frontend authentication API calls.
 *
 * Phase 6 authentication approach:
 * - This service does not store anything in localStorage.
 * - This service does not attach JWT tokens.
 * - Login creates a backend server-side session.
 * - The session cookie is sent automatically using withCredentials: true.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  /**
   * Base backend API URL.
   *
   * Example:
   * https://localhost:8443/api/v1
   */
  private readonly base = environment.apiBaseUrl;

  constructor(private readonly http: HttpClient) {}

  /**
   * Registers a new user.
   */
  register(body: RegisterRequest): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${this.base}/auth/register`, body, {
      withCredentials: true,
    });
  }

  /**
   * Logs in a user.
   *
   * The backend creates the server-side session.
   * The frontend does not store a token.
   */
  login(body: { email: string; password: string }): Observable<MeResponse> {
    return this.http.post<MeResponse>(`${this.base}/auth/login`, body, {
      withCredentials: true,
    });
  }

  /**
   * Checks the currently authenticated user.
   *
   * Used by the route guard to verify the backend session.
   */
  me(): Observable<MeResponse> {
    return this.http.get<MeResponse>(`${this.base}/auth/me`, {
      withCredentials: true,
    });
  }

  /**
   * Logs out the current user.
   *
   * The backend invalidates the server-side session.
   */
  logout(): Observable<void> {
    return this.http.post<void>(
      `${this.base}/auth/logout`,
      {},
      {
        withCredentials: true,
      },
    );
  }
}

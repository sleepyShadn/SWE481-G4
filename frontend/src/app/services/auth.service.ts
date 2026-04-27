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

export interface RegisterResponse {
  email: string;
  role?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'auth_token';
  private readonly base = environment.apiBaseUrl;

  constructor(private readonly http: HttpClient) {}

  register(body: RegisterRequest): Observable<RegisterResponse> {
    return this.http.post<RegisterResponse>(`${this.base}/auth/register`, body);
  }

  login(body: { email: string; password: string }): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${this.base}/auth/login`, body)
      .pipe(tap((res) => localStorage.setItem(this.TOKEN_KEY, res.token)));
  }

  me(): Observable<MeResponse> {
    return this.http.get<MeResponse>(`${this.base}/auth/me`);
  }

  logout(): Observable<void> {
    return this.http
      .post<void>(`${this.base}/auth/logout`, {})
      .pipe(tap(() => localStorage.removeItem(this.TOKEN_KEY)));
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }
}

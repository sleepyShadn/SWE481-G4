import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface UserResponse {
  email: string;
  role: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  expiresIn: number;
  user: UserResponse;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly TOKEN_KEY = 'accessToken';
  private readonly baseUrl = environment.apiBaseUrl;

  

  constructor(private readonly http: HttpClient) {}

  login(req: LoginRequest) {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/api/auth/login`, req)
      .pipe(tap((res) => localStorage.setItem(this.TOKEN_KEY, res.accessToken)));
  }

  me() {
    return this.http.get<UserResponse>(`${this.baseUrl}/api/auth/me`);
  }

  getToken(): string | null {
    return localStorage.getItem(this.TOKEN_KEY);
  }

 
  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  logout() {
    localStorage.removeItem(this.TOKEN_KEY);
  }
}

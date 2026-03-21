import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { AuthService, LoginResponse, MeResponse } from './auth.service';
import { environment } from '../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const base = environment.apiBaseUrl;
  const tokenKey = 'auth_token';

  beforeEach(() => {
    localStorage.clear();

    TestBed.configureTestingModule({
      providers: [AuthService, provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should login and store token in localStorage', () => {
    const body = { email: 'admin@demo.com', password: 'admin123' };
    const mockResponse: LoginResponse = { token: 'mock-jwt-token' };

    service.login(body).subscribe((res) => {
      expect(res.token).toBe('mock-jwt-token');
      expect(localStorage.getItem(tokenKey)).toBe('mock-jwt-token');
    });

    const req = httpMock.expectOne(`${base}/auth/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(body);

    req.flush(mockResponse);
  });

  it('should call me endpoint with GET', () => {
    const mockResponse: MeResponse = {
      email: 'admin@demo.com',
      role: 'USER',
    };

    service.me().subscribe((res) => {
      expect(res.email).toBe('admin@demo.com');
      expect(res.role).toBe('USER');
    });

    const req = httpMock.expectOne(`${base}/auth/me`);
    expect(req.request.method).toBe('GET');

    req.flush(mockResponse);
  });

  it('should logout and remove token from localStorage', () => {
    localStorage.setItem(tokenKey, 'mock-jwt-token');

    service.logout().subscribe(() => {
      expect(localStorage.getItem(tokenKey)).toBeNull();
    });

    const req = httpMock.expectOne(`${base}/auth/logout`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({});

    req.flush(null);
  });

  it('should NOT remove token from localStorage if logout request fails', () => {
    localStorage.setItem(tokenKey, 'mock-jwt-token');

    service.logout().subscribe({
      next: () => {
        throw new Error('expected logout to fail');
      },
      error: () => {
        expect(localStorage.getItem(tokenKey)).toBe('mock-jwt-token');
      },
    });

    const req = httpMock.expectOne(`${base}/auth/logout`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({});

    req.flush('logout failed', { status: 500, statusText: 'Server Error' });
  });

  it('should return token from localStorage in getToken', () => {
    localStorage.setItem(tokenKey, 'saved-token');

    expect(service.getToken()).toBe('saved-token');
  });

  it('should return null from getToken when no token exists', () => {
    expect(service.getToken()).toBeNull();
  });

  it('should return true from isLoggedIn when token exists', () => {
    localStorage.setItem(tokenKey, 'saved-token');

    expect(service.isLoggedIn()).toBe(true);
  });

  it('should return false from isLoggedIn when token does not exist', () => {
    expect(service.isLoggedIn()).toBe(false);
  });
});

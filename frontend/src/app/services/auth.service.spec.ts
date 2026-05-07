import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { AuthService, MeResponse, RegisterRequest, RegisterResponse } from './auth.service';
import { environment } from '../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  const base = environment.apiBaseUrl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [AuthService, provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);

    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should login using server-side session without storing token in localStorage', () => {
    const mockResponse: MeResponse = {
      email: 'test@demo.com',
      role: 'USER',
    };

    service.login({ email: 'test@demo.com', password: '1234' }).subscribe((res) => {
      expect(res.email).toBe('test@demo.com');
      expect(res.role).toBe('USER');

      expect(localStorage.getItem('auth_token')).toBeNull();
      expect(localStorage.getItem('token')).toBeNull();
      expect(localStorage.getItem('jwt')).toBeNull();
      expect(localStorage.getItem('isLoggedIn')).toBeNull();
    });

    const req = httpMock.expectOne(`${base}/auth/login`);

    expect(req.request.method).toBe('POST');
    expect(req.request.withCredentials).toBe(true);

    req.flush(mockResponse);
  });

  it('should call /auth/me with credentials to verify session', () => {
    const mockResponse: MeResponse = {
      email: 'test@demo.com',
      role: 'USER',
    };

    service.me().subscribe((res) => {
      expect(res.email).toBe('test@demo.com');
      expect(res.role).toBe('USER');
    });

    const req = httpMock.expectOne(`${base}/auth/me`);

    expect(req.request.method).toBe('GET');
    expect(req.request.withCredentials).toBe(true);

    req.flush(mockResponse);
  });

  it('should logout using backend session endpoint without touching localStorage', () => {
    service.logout().subscribe((res) => {
      expect(res).toBeNull();
      expect(localStorage.getItem('auth_token')).toBeNull();
    });

    const req = httpMock.expectOne(`${base}/auth/logout`);

    expect(req.request.method).toBe('POST');
    expect(req.request.withCredentials).toBe(true);

    req.flush(null);
  });

  it('should register user with credentials enabled', () => {
    const body: RegisterRequest = {
      firstName: 'Test',
      lastName: 'User',
      address: 'Riyadh',
      email: 'test@demo.com',
      password: '1234',
      creditCardId: '1234567890123456',
      creditCardFirstName: 'Test',
      creditCardLastName: 'User',
      creditCardExpiration: '2030-12-31',
    };

    const mockResponse: RegisterResponse = {
      email: 'test@demo.com',
      role: 'USER',
    };

    service.register(body).subscribe((res) => {
      expect(res.email).toBe('test@demo.com');
      expect(res.role).toBe('USER');
    });

    const req = httpMock.expectOne(`${base}/auth/register`);

    expect(req.request.method).toBe('POST');
    expect(req.request.withCredentials).toBe(true);

    req.flush(mockResponse);
  });
});

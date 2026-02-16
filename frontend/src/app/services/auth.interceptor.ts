import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * HTTP Interceptor that attaches JWT token to outgoing requests:
 *   Authorization: Bearer <token>
 *
 * This is required for protected endpoints like /api/auth/me.
 */
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private auth: AuthService) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const token = this.auth.getToken();

    // No token -> send request without Authorization header
    if (!token) return next.handle(req);

    // Optional: don't attach token to login request
    if (req.url.includes('/api/auth/login')) return next.handle(req);

    // Clone request and add Authorization header
    const cloned = req.clone({
      setHeaders: { Authorization: `Bearer ${token}` },
    });

    return next.handle(cloned);
  }
}

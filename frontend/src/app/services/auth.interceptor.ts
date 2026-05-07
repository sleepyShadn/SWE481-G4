import { Injectable } from '@angular/core';
import { HttpInterceptor, HttpRequest, HttpHandler, HttpEvent } from '@angular/common/http';
import { Observable } from 'rxjs';

/**
 * HTTP interceptor used for session-based authentication.
 *
 * Phase 6 authentication approach:
 * - No JWT token is attached.
 * - No Authorization header is added.
 * - Browser session cookies are sent using withCredentials.
 */
@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  /**
   * Adds withCredentials to every HTTP request.
   *
   * This allows the browser to include the JSESSIONID cookie when calling
   * backend endpoints such as /auth/me, /cart, and /auth/logout.
   */
  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    return next.handle(
      req.clone({
        withCredentials: true,
      }),
    );
  }
}

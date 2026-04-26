// cart.service.ts
import { Injectable } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { catchError, map, Observable, throwError } from 'rxjs';

export interface CartItem {
  movieId: string;
  quantity: number;
  /** Present when returned from GET/POST/PUT/DELETE cart (resolved server-side for display). */
  title?: string;
}

export interface CartData {
  cart?: CartItem[];
}

export interface CheckoutPayload {
  firstName: string;
  lastName: string;
  cardNumber: string;
  expirationDate: string; // YYYY-MM-DD
}

export interface CheckoutResult {
  saleDate: string;
  customerId: number;
  saleIds: number[];
}

export interface ApiOk<TData = unknown> {
  success: true;
  message?: string;
  data?: TData;
}

export interface ApiFail {
  success: false;
  message: string;
}

export type ApiRes<TData = unknown> = ApiOk<TData> | ApiFail;

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly base = environment.apiBaseUrl;
  private readonly url = `${this.base}/cart`;

  // ✅ مهم: يرسل الكوكيز مع الطلبات (JSESSIONID)
  private readonly opts = { withCredentials: true };

  constructor(private readonly http: HttpClient) {}

  /**
   * Maps HTTP failures and Spring {@code ErrorBody} / cart envelope JSON to a single message string.
   */
  private parseBackendError(err: unknown): string {
    if (err instanceof HttpErrorResponse) {
      const body = err.error;
      if (typeof body === 'string' && body.trim()) {
        return body.trim();
      }
      if (body && typeof body === 'object') {
        const o = body as Record<string, unknown>;
        if (typeof o['message'] === 'string' && (o['message'] as string).trim()) {
          return (o['message'] as string).trim();
        }
        if (typeof o['error'] === 'string' && (o['error'] as string).trim()) {
          return (o['error'] as string).trim();
        }
      }
      if (err.status === 401) {
        return 'You are not signed in or your session expired. Please log in again.';
      }
      if (err.status === 0) {
        return 'Cannot reach the server. Check your network and API configuration.';
      }
      if (err.status >= 500) {
        return 'The server had a problem processing checkout. Please try again later.';
      }
      return err.message || `Request failed (${err.status})`;
    }
    if (err instanceof Error) {
      return err.message;
    }
    return 'Request failed';
  }

  getCart(): Observable<CartItem[]> {
    return this.http.get<ApiRes<CartData>>(this.url, this.opts).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return res.data?.cart ?? [];
      }),
      catchError((err) => throwError(() => new Error(this.parseBackendError(err)))),
    );
  }

  addToCart(movieId: string, quantity: number): Observable<CartItem[]> {
    return this.http.post<ApiRes<CartData>>(this.url, { movieId, quantity }, this.opts).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return res.data?.cart ?? [];
      }),
    );
  }

  updateQuantity(movieId: string, quantity: number): Observable<CartItem[]> {
    return this.http
      .put<ApiRes<CartData>>(`${this.url}/${encodeURIComponent(movieId)}`, { quantity }, this.opts)
      .pipe(
        map((res) => {
          if (!res.success) throw new Error(res.message);
          return res.data?.cart ?? [];
        }),
      );
  }

  removeFromCart(movieId: string): Observable<CartItem[]> {
    return this.http
      .delete<ApiRes<CartData>>(`${this.url}/${encodeURIComponent(movieId)}`, this.opts)
      .pipe(
        map((res) => {
          if (!res.success) throw new Error(res.message);
          return res.data?.cart ?? [];
        }),
      );
  }

  clearCart(): Observable<void> {
    return this.http.delete<ApiRes<unknown>>(this.url, this.opts).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return;
      }),
    );
  }

  checkout(payload: CheckoutPayload): Observable<CheckoutResult> {
    return this.http.post<ApiRes<CheckoutResult>>(`${this.url}/checkout`, payload, this.opts).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        if (!res.data) throw new Error('Missing checkout response data');
        return res.data;
      }),
      catchError((err) => throwError(() => new Error(this.parseBackendError(err)))),
    );
  }
}

// cart.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { map, Observable } from 'rxjs';

export interface CartItem {
  movieId: string;
  quantity: number;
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

  getCart(): Observable<CartItem[]> {
    return this.http.get<ApiRes<CartData>>(this.url, this.opts).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return res.data?.cart ?? [];
      }),
    );
  }

  addToCart(movieId: string, quantity: number): Observable<CartItem[]> {
    return this.http
      .post<ApiRes<CartData>>(this.url, { movieId, quantity }, this.opts)
      .pipe(
        map((res) => {
          if (!res.success) throw new Error(res.message);
          return res.data?.cart ?? [];
        }),
      );
  }

  updateQuantity(movieId: string, quantity: number): Observable<CartItem[]> {
    return this.http
      .put<ApiRes<CartData>>(
        `${this.url}/${encodeURIComponent(movieId)}`,
        { quantity },
        this.opts,
      )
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

  // ✅ أضفناها عشان صفحة checkout ما تفشل build
  checkout(payload: CheckoutPayload): Observable<CheckoutResult> {
    return this.http
      .post<ApiRes<CheckoutResult>>(`${this.url}/checkout`, payload, this.opts)
      .pipe(
        map((res) => {
          if (!res.success) throw new Error(res.message);
          if (!res.data) throw new Error('Missing checkout response data');
          return res.data;
        }),
      );
  }
}
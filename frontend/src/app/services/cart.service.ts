import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../environments/environment';
import { map, Observable } from 'rxjs';

type CartItem = { movieId: string; quantity: number };

type ApiOk = {
  success: true;
  message?: string;
  data?: { cart?: CartItem[] } | any;
};

type ApiFail = { success: false; message: string };

type ApiRes = ApiOk | ApiFail;

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly base = environment.apiBaseUrl;
  private readonly url = `${this.base}/cart`;

  constructor(private http: HttpClient) {}

  getCart(): Observable<CartItem[]> {
    return this.http.get<ApiRes>(this.url).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return res.data?.cart ?? [];
      })
    );
  }

  addToCart(movieId: string, quantity: number): Observable<CartItem[]> {
    return this.http.post<ApiRes>(this.url, { movieId, quantity }).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return res.data?.cart ?? [];
      })
    );
  }

  updateQuantity(movieId: string, quantity: number): Observable<CartItem[]> {
    return this.http.put<ApiRes>(`${this.url}/${encodeURIComponent(movieId)}`, { quantity }).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return res.data?.cart ?? [];
      })
    );
  }

  removeFromCart(movieId: string): Observable<CartItem[]> {
    return this.http.delete<ApiRes>(`${this.url}/${encodeURIComponent(movieId)}`).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return res.data?.cart ?? [];
      })
    );
  }

  clearCart(): Observable<void> {
    return this.http.delete<ApiRes>(this.url).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        return;
      })
    );
  }

  checkout(payload: {
    firstName: string;
    lastName: string;
    cardNumber: string;
    expirationDate: string; // YYYY-MM-DD
  }): Observable<{ saleDate: string; customerId: number; saleIds: number[] }> {
    return this.http.post<ApiRes>(`${this.url}/checkout`, payload).pipe(
      map((res) => {
        if (!res.success) throw new Error(res.message);
        if (!res.data) throw new Error('Missing checkout response data');
        return res.data as { saleDate: string; customerId: number; saleIds: number[] };
      })
    );
  }
}
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface AddToCartPayload {
  movieId: string;
  quantity: number;
}

export interface CheckoutRequestPayload {
  firstName: string;
  lastName: string;
  cardNumber: string;
  expirationDate: string; // YYYY-MM-DD
}

/** What the backend returns for POST /api/checkout (mock CheckoutSummary) */
export interface CheckoutSummaryResponse {
  message: string;
  saleDate: string;     // LocalDate serialized as "YYYY-MM-DD"
  customerId: number;
  saleIds: number[];
}

/** What the backend returns for GET /api/checkout/confirmation/{saleId} (mock Sale) */
export interface SaleResponse {
  id: number;
  customerId: number;
  movieId: string;
  saleDate: string;     // "YYYY-MM-DD"
}

/** Generic error shape you return in backend: { message: "..." } */
export interface ApiMessage {
  message: string;
}

/** Cart add response (if you return something simple) */
export interface AddToCartResponse {
  message: string;
  cartSize?: number;
}

@Injectable({ providedIn: 'root' })
export class CheckoutService {
  private readonly base = environment.apiBaseUrl;

  constructor(private http: HttpClient) {}

  /** Demo cart add -> stores SHOPPING_CART in session */
  addToCart(payload: AddToCartPayload): Observable<AddToCartResponse | ApiMessage> {
    return this.http.post<AddToCartResponse | ApiMessage>(
      `${this.base}/api/cart/add`,
      payload,
      { withCredentials: true },
    );
  }

  /** Checkout -> reads cart from session, validates card (mock), generates sales */
  checkout(payload: CheckoutRequestPayload): Observable<CheckoutSummaryResponse | ApiMessage> {
    return this.http.post<CheckoutSummaryResponse | ApiMessage>(
      `${this.base}/api/checkout`,
      payload,
      { withCredentials: true },
    );
  }

  /** Confirmation */
  getConfirmation(saleId: number): Observable<SaleResponse | ApiMessage> {
    return this.http.get<SaleResponse | ApiMessage>(
      `${this.base}/api/checkout/confirmation/${saleId}`,
      { withCredentials: true },
    );
  }
}

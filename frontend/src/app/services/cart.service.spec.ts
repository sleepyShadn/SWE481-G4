import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { CartService, CartItem } from './cart.service';
import { environment } from '../../environments/environment';

describe('CartService', () => {
  let service: CartService;
  let httpMock: HttpTestingController;

  const url = `${environment.apiBaseUrl}/cart`;

  const cartItem: CartItem = {
    movieId: 'tt0111161',
    title: 'The Shawshank Redemption',
    year: 1994,
    director: 'Frank Darabont',
    rating: 9.3,
    quantity: 2,
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [CartService, provideHttpClient(), provideHttpClientTesting()],
    });

    service = TestBed.inject(CartService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('getCart() should call GET /cart with credentials and return cart array', () => {
    const mockCart: CartItem[] = [cartItem];

    service.getCart().subscribe((items) => {
      expect(items).toEqual(mockCart);
    });

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('GET');
    expect(req.request.withCredentials).toBeTruthy();

    req.flush({
      success: true,
      data: { cart: mockCart },
    });
  });

  it('getCart() should return empty array when cart is missing', () => {
    service.getCart().subscribe((items) => {
      expect(items).toEqual([]);
    });

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('GET');

    req.flush({
      success: true,
      data: {},
    });
  });

  it('getCart() should throw backend message when success is false', () => {
    service.getCart().subscribe({
      next: () => fail('Expected error'),
      error: (err: Error) => {
        expect(err.message).toBe('Boom');
      },
    });

    const req = httpMock.expectOne(url);
    req.flush({ success: false, message: 'Boom' }, { status: 200, statusText: 'OK' });
  });

  it('addToCart() should POST movieId and quantity, then return updated cart', () => {
    const updated: CartItem[] = [{ ...cartItem, quantity: 1 }];

    service.addToCart('tt0111161', 1).subscribe((items) => {
      expect(items).toEqual(updated);
    });

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.withCredentials).toBeTruthy();
    expect(req.request.body).toEqual({
      movieId: 'tt0111161',
      quantity: 1,
    });

    req.flush({
      success: true,
      message: 'Added to cart',
      data: { cart: updated },
    });
  });

  it('updateQuantity() should PUT quantity and return updated cart', () => {
    const updated: CartItem[] = [{ ...cartItem, quantity: 3 }];

    service.updateQuantity('tt0111161', 3).subscribe((items) => {
      expect(items).toEqual(updated);
    });

    const req = httpMock.expectOne(`${url}/tt0111161`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.withCredentials).toBeTruthy();
    expect(req.request.body).toEqual({ quantity: 3 });

    req.flush({
      success: true,
      data: { cart: updated },
    });
  });

  it('removeFromCart() should DELETE movie and return updated cart', () => {
    service.removeFromCart('tt0111161').subscribe((items) => {
      expect(items).toEqual([]);
    });

    const req = httpMock.expectOne(`${url}/tt0111161`);
    expect(req.request.method).toBe('DELETE');
    expect(req.request.withCredentials).toBeTruthy();

    req.flush({
      success: true,
      data: { cart: [] },
    });
  });

  it('clearCart() should DELETE cart and complete with void', () => {
    service.clearCart().subscribe((value) => {
      expect(value).toBeUndefined();
    });

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('DELETE');
    expect(req.request.withCredentials).toBeTruthy();

    req.flush({
      success: true,
      message: 'Cart cleared',
    });
  });

  it('clearCart() should throw backend message when success is false', () => {
    service.clearCart().subscribe({
      next: () => fail('Expected error'),
      error: (err: Error) => {
        expect(err.message).toBe('Not allowed');
      },
    });

    const req = httpMock.expectOne(url);
    req.flush({ success: false, message: 'Not allowed' }, { status: 200, statusText: 'OK' });
  });

  it('checkout() should POST checkout payload and return checkout result', () => {
    const payload = {
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '490001',
      expirationDate: '2007-09-20',
    };

    const result = {
      saleDate: '2026-04-27',
      customerId: 490001,
      saleIds: [13561],
    };

    service.checkout(payload).subscribe((res) => {
      expect(res).toEqual(result);
    });

    const req = httpMock.expectOne(`${url}/checkout`);
    expect(req.request.method).toBe('POST');
    expect(req.request.withCredentials).toBeTruthy();
    expect(req.request.body).toEqual(payload);

    req.flush({
      success: true,
      message: 'Checkout successful',
      data: result,
    });
  });

  it('checkout() should throw backend message when success is false', () => {
    const payload = {
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '490001',
      expirationDate: '2007-09-20',
    };

    service.checkout(payload).subscribe({
      next: () => fail('Expected error'),
      error: (err: Error) => {
        expect(err.message).toBe('Credit card information is invalid');
      },
    });

    const req = httpMock.expectOne(`${url}/checkout`);
    req.flush(
      { success: false, message: 'Credit card information is invalid' },
      { status: 200, statusText: 'OK' },
    );
  });

  it('checkout() should throw when response data is missing', () => {
    const payload = {
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '490001',
      expirationDate: '2007-09-20',
    };

    service.checkout(payload).subscribe({
      next: () => fail('Expected error'),
      error: (err: Error) => {
        expect(err.message).toBe('Missing checkout response data');
      },
    });

    const req = httpMock.expectOne(`${url}/checkout`);
    req.flush({
      success: true,
      message: 'Checkout successful',
    });
  });
});

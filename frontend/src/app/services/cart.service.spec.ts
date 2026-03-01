import { TestBed } from '@angular/core/testing';
import {
  HttpClientTestingModule,
  HttpTestingController,
} from '@angular/common/http/testing';
import { CartService, CartItem } from './cart.service';
import { environment } from '../../environments/environment';

describe('CartService', () => {
  let service: CartService;
  let httpMock: HttpTestingController;

  const base = environment.apiBaseUrl;
  const url = `${base}/cart`;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [CartService],
    });

    service = TestBed.inject(CartService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('getCart() should call GET /cart with withCredentials and return cart array', () => {
    const mockCart: CartItem[] = [{ movieId: 'tt0111161', quantity: 2 }];

    service.getCart().subscribe((items) => {
      expect(items).toEqual(mockCart);
    });

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('GET');
    expect(req.request.withCredentials).toBe(true);

    req.flush({
      success: true,
      data: { cart: mockCart },
    });
  });

  it('getCart() should return [] when data.cart is missing', () => {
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

  it('getCart() should throw Error when success=false', () => {
    service.getCart().subscribe({
      next: () => {
        throw new Error('Expected error, but got success');
      },
      error: (err: Error) => {
        expect(err).toBeTruthy();
        expect(err.message).toBe('Boom');
      },
    });

    const req = httpMock.expectOne(url);
    req.flush({ success: false, message: 'Boom' }, { status: 200, statusText: 'OK' });
  });

  it('addToCart() should POST /cart with payload and return updated cart', () => {
    const updated: CartItem[] = [{ movieId: 'tt0111161', quantity: 1 }];

    service.addToCart('tt0111161', 1).subscribe((items) => {
      expect(items).toEqual(updated);
    });

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('POST');
    expect(req.request.withCredentials).toBe(true);
    expect(req.request.body).toEqual({ movieId: 'tt0111161', quantity: 1 });

    req.flush({
      success: true,
      message: 'Added to cart',
      data: { cart: updated },
    });
  });

  it('updateQuantity() should PUT /cart/{movieId} and return cart', () => {
    const updated: CartItem[] = [{ movieId: 'tt0111161', quantity: 3 }];

    service.updateQuantity('tt0111161', 3).subscribe((items) => {
      expect(items).toEqual(updated);
    });

    const req = httpMock.expectOne(`${url}/${encodeURIComponent('tt0111161')}`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({ quantity: 3 });
    expect(req.request.withCredentials).toBe(true);

    req.flush({
      success: true,
      data: { cart: updated },
    });
  });

  it('removeFromCart() should DELETE /cart/{movieId} and return cart', () => {
    const updated: CartItem[] = [];

    service.removeFromCart('tt0111161').subscribe((items) => {
      expect(items).toEqual(updated);
    });

    const req = httpMock.expectOne(`${url}/${encodeURIComponent('tt0111161')}`);
    expect(req.request.method).toBe('DELETE');
    expect(req.request.withCredentials).toBe(true);

    req.flush({
      success: true,
      data: { cart: updated },
    });
  });

  it('clearCart() should DELETE /cart and complete (void)', () => {
    service.clearCart().subscribe({
      next: (v) => {
        expect(v).toBeUndefined();
      },
      error: () => {
        throw new Error('Expected success');
      },
    });

    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('DELETE');
    expect(req.request.withCredentials).toBe(true);

    req.flush({ success: true, message: 'Cleared' });
  });

  it('clearCart() should throw Error when success=false', () => {
    service.clearCart().subscribe({
      next: () => {
        throw new Error('Expected error');
      },
      error: (err: Error) => {
        expect(err.message).toBe('Not allowed');
      },
    });

    const req = httpMock.expectOne(url);
    req.flush({ success: false, message: 'Not allowed' }, { status: 200, statusText: 'OK' });
  });
});
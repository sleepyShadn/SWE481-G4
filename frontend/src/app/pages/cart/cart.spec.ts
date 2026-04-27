import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { CartPage } from './cart';
import { CartService, CartItem } from '../../services/cart.service';

describe('CartPage', () => {
  let fixture: ComponentFixture<CartPage>;
  let component: CartPage;

  const mockCart: CartItem[] = [
    {
      movieId: 'tt0111161',
      title: 'The Shawshank Redemption',
      year: 1994,
      director: 'Frank Darabont',
      rating: 9.3,
      quantity: 2,
    },
    {
      movieId: 'tt0068646',
      title: 'The Godfather',
      year: 1972,
      director: 'Francis Ford Coppola',
      rating: 9.2,
      quantity: 1,
    },
  ];

  const cartServiceMock = {
    getCart: vi.fn(),
    updateQuantity: vi.fn(),
    removeFromCart: vi.fn(),
    clearCart: vi.fn(),
  };

  beforeEach(async () => {
    vi.clearAllMocks();

    cartServiceMock.getCart.mockReturnValue(of(mockCart));
    cartServiceMock.updateQuantity.mockReturnValue(of(mockCart));
    cartServiceMock.removeFromCart.mockReturnValue(of(mockCart));
    cartServiceMock.clearCart.mockReturnValue(of(void 0));

    await TestBed.configureTestingModule({
      imports: [CartPage],
      providers: [provideRouter([]), { provide: CartService, useValue: cartServiceMock }],
    }).compileComponents();

    fixture = TestBed.createComponent(CartPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load cart on init', () => {
    expect(cartServiceMock.getCart).toHaveBeenCalled();
    expect(component.cart()).toEqual(mockCart);
  });

  it('totalItems should sum quantities', () => {
    component.cart.set(mockCart);
    expect(component.totalItems).toBe(3);
  });

  it('remove should call service and update cart', () => {
    const updated: CartItem[] = [mockCart[1]];
    cartServiceMock.removeFromCart.mockReturnValue(of(updated));

    component.remove('tt0111161');

    expect(cartServiceMock.removeFromCart).toHaveBeenCalledWith('tt0111161');
    expect(component.cart()).toEqual(updated);
  });

  it('clear should empty cart', () => {
    component.cart.set(mockCart);

    component.clear();

    expect(cartServiceMock.clearCart).toHaveBeenCalled();
    expect(component.cart()).toEqual([]);
  });

  it('setQty should update cart', () => {
    const updated: CartItem[] = [{ ...mockCart[0], quantity: 10 }];
    cartServiceMock.updateQuantity.mockReturnValue(of(updated));

    component.setQty('tt0111161', 10);

    expect(cartServiceMock.updateQuantity).toHaveBeenCalledWith('tt0111161', 10);
    expect(component.cart()).toEqual(updated);
  });

  it('should handle getCart error', () => {
    cartServiceMock.getCart.mockReturnValue(throwError(() => new Error('Failed')));

    component.loadCart();

    expect(component.error()).toBe('Failed');
  });
});

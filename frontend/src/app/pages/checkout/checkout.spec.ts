import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, ActivatedRoute } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { CheckoutPage } from './checkout';
import { CartService, CartItem, CheckoutResult } from '../../services/cart.service';

describe('CheckoutPage', () => {
  let component: CheckoutPage;
  let fixture: ComponentFixture<CheckoutPage>;

  const mockCart: CartItem[] = [
    {
      movieId: 'tt0445054',
      title: '7 Days',
      year: 2010,
      director: 'Daniel Grou',
      rating: 6.5,
      quantity: 1,
    },
  ];

  const cartServiceMock = {
    getCart: vi.fn(),
    checkout: vi.fn(),
  };

  beforeEach(async () => {
    vi.clearAllMocks();

    cartServiceMock.getCart.mockReturnValue(of(mockCart));

    await TestBed.configureTestingModule({
      imports: [CheckoutPage],
      providers: [
        provideRouter([]),
        { provide: CartService, useValue: cartServiceMock },
        {
          provide: ActivatedRoute,
          useValue: {
            params: of({}),
            queryParams: of({}),
            snapshot: {
              paramMap: new Map(),
              queryParamMap: new Map(),
            },
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CheckoutPage);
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

  it('should show error when cart is empty', () => {
    component.cart.set([]);

    component.submit();

    expect(component.error()).toBe('Cart is empty');
    expect(cartServiceMock.checkout).not.toHaveBeenCalled();
  });

  it('should show error when required fields are missing', () => {
    component.cart.set(mockCart);

    component.form = {
      firstName: '',
      lastName: 'Brown',
      cardNumber: '490001',
      expirationDate: '2007-09-20',
    };

    component.submit();

    expect(component.error()).toBe('Fill all fields');
    expect(cartServiceMock.checkout).not.toHaveBeenCalled();
  });

  it('should call checkout when form is valid', () => {
    const result: CheckoutResult = {
      saleDate: '2026-04-27',
      customerId: 490001,
      saleIds: [13561],
    };

    cartServiceMock.checkout.mockReturnValue(of(result));

    component.cart.set(mockCart);
    component.form = {
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '490001',
      expirationDate: '2007-09-20',
    };

    component.submit();

    expect(cartServiceMock.checkout).toHaveBeenCalledWith({
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '490001',
      expirationDate: '2007-09-20',
    });

    expect(component.done()).toEqual(result);
    expect(component.cart()).toEqual([]);
    expect(component.error()).toBeNull();
  });

  it('should show error when checkout fails', () => {
    cartServiceMock.checkout.mockReturnValue(
      throwError(() => new Error('Credit card information is invalid')),
    );

    component.cart.set(mockCart);
    component.form = {
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '490001',
      expirationDate: '2007-09-20',
    };

    component.submit();

    expect(component.error()).toBe('Credit card information is invalid');
    expect(component.done()).toBeNull();
  });
});

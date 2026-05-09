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

  function fillValidForm(): void {
    component.form = {
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '4111111111111111',
      expirationDate: '2030-12-31',
    };
  }

  it('should create checkout page', () => {
    expect(component).toBeTruthy();
  });

  it('should load cart on init', () => {
    expect(cartServiceMock.getCart).toHaveBeenCalled();
    expect(component.cart()).toEqual(mockCart);
  });

  it('should show general error when cart is empty', () => {
    component.cart.set([]);

    component.submit();

    expect(component.error()).toBe('Your cart is empty. Add a movie before checkout.');
    expect(cartServiceMock.checkout).not.toHaveBeenCalled();
  });

  it('should show field errors when required fields are missing', () => {
    component.cart.set(mockCart);

    component.form = {
      firstName: '',
      lastName: '',
      cardNumber: '',
      expirationDate: '',
    };

    component.submit();

    expect(component.firstNameError).toBe('First name is required.');
    expect(component.lastNameError).toBe('Last name is required.');
    expect(component.cardNumberError).toBe('Credit card number is required.');
    expect(component.expirationDateError).toBe('Expiration date is required.');

    expect(component.error()).toBeNull();
    expect(cartServiceMock.checkout).not.toHaveBeenCalled();
  });

  it('should show card error when card contains letters', () => {
    component.cart.set(mockCart);
    fillValidForm();
    component.form.cardNumber = 'CC123456789';

    component.submit();

    expect(component.cardNumberError).toBe('Credit card number must contain digits only.');
    expect(cartServiceMock.checkout).not.toHaveBeenCalled();
  });

  it('should show card error when card number is too short', () => {
    component.cart.set(mockCart);
    fillValidForm();
    component.form.cardNumber = '12345';

    component.submit();

    expect(component.cardNumberError).toBe('Credit card number must be between 13 and 19 digits.');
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
    fillValidForm();

    component.submit();

    expect(cartServiceMock.checkout).toHaveBeenCalledWith({
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '4111111111111111',
      expirationDate: '2030-12-31',
    });

    expect(component.done()).toEqual(result);
    expect(component.cart()).toEqual([]);
    expect(component.error()).toBeNull();
    expect(component.loading()).toBe(false);
  });

  it('should show backend error when checkout fails', () => {
    cartServiceMock.checkout.mockReturnValue(
      throwError(() => ({
        error: {
          message: 'Credit card information is invalid',
        },
      })),
    );

    component.cart.set(mockCart);
    fillValidForm();

    component.submit();

    expect(component.error()).toBe('Credit card information is invalid');
    expect(component.done()).toBeNull();
    expect(component.loading()).toBe(false);
  });

  it('should show backend fallback error when checkout fails without message', () => {
    cartServiceMock.checkout.mockReturnValue(throwError(() => ({})));

    component.cart.set(mockCart);
    fillValidForm();

    component.submit();

    expect(component.error()).toBe('Checkout failed. Please check your card information.');
    expect(component.done()).toBeNull();
    expect(component.loading()).toBe(false);
  });
});

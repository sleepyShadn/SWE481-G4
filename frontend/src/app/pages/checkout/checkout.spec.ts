import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';

import { CheckoutPage } from './checkout';
import { CartService } from '../../services/cart.service';

describe('CheckoutPage', () => {
  let component: CheckoutPage;
  let fixture: ComponentFixture<CheckoutPage>;

  let cartServiceSpy: {
    getCart: ReturnType<typeof vi.fn>;
    checkout: ReturnType<typeof vi.fn>;
  };

  const cartItem = {
    movieId: 'tt0443649',
    title: 'Test Movie',
    year: 2001,
    director: 'Test Director',
    quantity: 1,
    rating: 8.5,
  };

  beforeEach(async () => {
    cartServiceSpy = {
      getCart: vi.fn().mockReturnValue(of([cartItem])),
      checkout: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [CheckoutPage],
      providers: [
        provideRouter([]),
        {
          provide: CartService,
          useValue: cartServiceSpy,
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(CheckoutPage);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  function fillValidForm(): void {
    component.form.firstName = 'James';
    component.form.lastName = 'Brown';
    component.form.cardNumber = '12345678901011121314';
    component.form.expirationDate = '2030-12-15';
    component.cart.set([cartItem]);
  }

  it('should create checkout page', () => {
    expect(component).toBeTruthy();
  });

  it('should load cart on init', () => {
    expect(cartServiceSpy.getCart).toHaveBeenCalled();
    expect(component.cart()).toEqual([cartItem]);
    expect(component.loading()).toBe(false);
  });

  it('should show cart load error when backend fails', () => {
    cartServiceSpy.getCart.mockReturnValue(
      throwError(() => ({
        error: {
          message: 'Failed to load cart from backend',
        },
      })),
    );

    fixture = TestBed.createComponent(CheckoutPage);
    component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.error()).toBe('Failed to load cart from backend');
    expect(component.loading()).toBe(false);
  });

  it('should show required field errors when form is empty', () => {
    component.cart.set([cartItem]);

    component.submit();

    expect(component.firstNameError).toBe('First name is required.');
    expect(component.lastNameError).toBe('Last name is required.');
    expect(component.cardNumberError).toBe('Credit card number is required.');
    expect(component.expirationDateError).toBe('Expiration date is required.');
    expect(cartServiceSpy.checkout).not.toHaveBeenCalled();
  });

  it('should show error when cart is empty', () => {
    fillValidForm();
    component.cart.set([]);

    component.submit();

    expect(component.error()).toBe('Your cart is empty. Add a movie before checkout.');
    expect(cartServiceSpy.checkout).not.toHaveBeenCalled();
  });

  it('should show credit card digits-only error', () => {
    fillValidForm();
    component.form.cardNumber = '123ABC';

    component.submit();

    expect(component.cardNumberError).toBe('Credit card number must contain digits only.');
    expect(cartServiceSpy.checkout).not.toHaveBeenCalled();
  });

  it('should show credit card length error when card is too short', () => {
    fillValidForm();
    component.form.cardNumber = '12345';

    component.submit();

    expect(component.cardNumberError).toBe('Credit card number must be between 13 and 19 digits.');
    expect(cartServiceSpy.checkout).not.toHaveBeenCalled();
  });

  it('should call checkout when form is valid', () => {
    cartServiceSpy.checkout.mockReturnValue(
      of({
        saleDate: '2030-12-15',
        customerId: 1,
        saleIds: [10, 11],
      }),
    );

    fillValidForm();

    component.submit();

    expect(cartServiceSpy.checkout).toHaveBeenCalledWith({
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '12345678901011121314',
      expirationDate: '2030-12-15',
    });

    expect(component.done()).toEqual({
      saleDate: '2030-12-15',
      customerId: 1,
      saleIds: [10, 11],
    });

    expect(component.cart()).toEqual([]);
    expect(component.error()).toBe(null);
    expect(component.loading()).toBe(false);
  });

  it('should trim text fields before checkout request', () => {
    cartServiceSpy.checkout.mockReturnValue(
      of({
        saleDate: '2030-12-15',
        customerId: 1,
        saleIds: [10],
      }),
    );

    component.cart.set([cartItem]);
    component.form.firstName = '  James  ';
    component.form.lastName = '  Brown  ';
    component.form.cardNumber = '  12345678901011121314  ';
    component.form.expirationDate = '2030-12-15';

    component.submit();

    expect(cartServiceSpy.checkout).toHaveBeenCalledWith({
      firstName: 'James',
      lastName: 'Brown',
      cardNumber: '12345678901011121314',
      expirationDate: '2030-12-15',
    });
  });

  it('should show backend error when checkout fails', () => {
    cartServiceSpy.checkout.mockReturnValue(
      throwError(() => ({
        error: {
          message: 'Credit card information is invalid',
        },
      })),
    );

    fillValidForm();

    component.submit();

    expect(component.error()).toBe('Credit card information is invalid');
    expect(component.done()).toBe(null);
    expect(component.loading()).toBe(false);
  });

  it('should show backend fallback error when checkout fails without message', () => {
    cartServiceSpy.checkout.mockReturnValue(throwError(() => ({})));

    fillValidForm();

    component.submit();

    expect(component.error()).toBe('Checkout failed. Please check your card information.');
    expect(component.done()).toBe(null);
    expect(component.loading()).toBe(false);
  });
});

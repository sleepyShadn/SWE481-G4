import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { provideRouter } from '@angular/router';

import { CartPage, CartItem } from './cart';
import { CartService } from '../../services/cart.service';

describe('CartPage (Component)', () => {
  let fixture: ComponentFixture<CartPage>;
  let component: CartPage;

  const mockCart: CartItem[] = [
    { movieId: 'tt0111161', quantity: 2 },
    { movieId: 'tt0068646', quantity: 1 },
  ];

  const cartServiceMock = {
    getCart: vi.fn(),
    updateQuantity: vi.fn(),
    removeFromCart: vi.fn(),
    clearCart: vi.fn(),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CartPage], // standalone
      providers: [provideRouter([]), { provide: CartService, useValue: cartServiceMock }],
    }).compileComponents();
  });

  beforeEach(() => {
    cartServiceMock.getCart.mockReturnValue(of([]));
    cartServiceMock.updateQuantity.mockReturnValue(of([]));
    cartServiceMock.removeFromCart.mockReturnValue(of([]));
    cartServiceMock.clearCart.mockReturnValue(of(void 0));

    fixture = TestBed.createComponent(CartPage);
    component = fixture.componentInstance;
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should load cart', () => {
    component.ngOnInit();
    expect(cartServiceMock.getCart).toHaveBeenCalled();
  });

  it('should show empty message when cart is empty', () => {
    cartServiceMock.getCart.mockReturnValue(of([]));

    fixture.detectChanges();

    const text = fixture.nativeElement.textContent as string;
    expect(text).toContain('Your cart is empty.');
  });

  it('should render rows when cart has items', () => {
    cartServiceMock.getCart.mockReturnValue(of(mockCart));

    fixture.detectChanges();

    component.cart.set(mockCart);
    fixture.detectChanges();

    const pageText = fixture.nativeElement.textContent as string;
    expect(pageText).toContain('tt0111161');
    expect(pageText).toContain('tt0068646');
  });

  it('totalItems should sum quantities', () => {
    component.cart.set(mockCart);
    expect(component.totalItems).toBe(3);
  });

  it('should call remove(movieId) when Remove button clicked', () => {
    cartServiceMock.getCart.mockReturnValue(of(mockCart));

    const removeSpy = vi.spyOn(component, 'remove');

    fixture.detectChanges();

    component.cart.set(mockCart);
    fixture.detectChanges();

    const buttons = Array.from((fixture.nativeElement as HTMLElement).querySelectorAll('button'));
    const removeBtn = buttons.find((b) =>
      (b.textContent ?? '').trim().toLowerCase().includes('remove'),
    );

    expect(removeBtn).toBeTruthy();

    removeBtn!.click();
    expect(removeSpy).toHaveBeenCalledWith('tt0111161');
  });

  it('remove(movieId) should call service.removeFromCart and update cart', () => {
    component.cart.set(mockCart);
    cartServiceMock.removeFromCart.mockReturnValue(of([{ movieId: 'tt0068646', quantity: 1 }]));

    component.remove('tt0111161');

    expect(cartServiceMock.removeFromCart).toHaveBeenCalledWith('tt0111161');
    expect(component.cart()).toEqual([{ movieId: 'tt0068646', quantity: 1 }]);
  });

  it('clear() should call service.clearCart and set cart empty', () => {
    component.cart.set(mockCart);
    cartServiceMock.clearCart.mockReturnValue(of(void 0));

    component.clear();

    expect(cartServiceMock.clearCart).toHaveBeenCalled();
    expect(component.cart()).toEqual([]);
  });

  it('setQtyFromInput should parse and clamp quantity >= 1', () => {
    const setQtySpy = vi.spyOn(component, 'setQty');

    component.setQtyFromInput('tt0111161', '5');
    expect(setQtySpy).toHaveBeenCalledWith('tt0111161', 5);

    component.setQtyFromInput('tt0111161', '0');
    expect(setQtySpy).toHaveBeenCalledWith('tt0111161', 1);

    component.setQtyFromInput('tt0111161', 'abc');
    expect(setQtySpy).toHaveBeenCalledWith('tt0111161', 1);
  });

  it('setQty should call service.updateQuantity and update cart', () => {
    const updated: CartItem[] = [{ movieId: 'tt0111161', quantity: 10 }];
    cartServiceMock.updateQuantity.mockReturnValue(of(updated));

    component.setQty('tt0111161', 10);

    expect(cartServiceMock.updateQuantity).toHaveBeenCalledWith('tt0111161', 10);
    expect(component.cart()).toEqual(updated);
  });

  it('should set error signal when getCart fails', () => {
    cartServiceMock.getCart.mockReturnValue(throwError(() => new Error('Failed')));

    fixture.detectChanges();

    expect(component.error()).toBe('Failed');
  });

  it('should set error signal when updateQuantity fails', () => {
    cartServiceMock.updateQuantity.mockReturnValue(throwError(() => new Error('Update failed')));

    component.setQty('tt0111161', 2);

    expect(component.error()).toBe('Update failed');
  });

  it('should set error signal when remove fails', () => {
    cartServiceMock.removeFromCart.mockReturnValue(throwError(() => new Error('Remove failed')));

    component.remove('tt0111161');

    expect(component.error()).toBe('Remove failed');
  });

  it('should set error signal when clear fails', () => {
    cartServiceMock.clearCart.mockReturnValue(throwError(() => new Error('Clear failed')));

    component.clear();

    expect(component.error()).toBe('Clear failed');
  });
});

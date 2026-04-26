import { ComponentFixture, TestBed } from '@angular/core/testing';
import { of, throwError } from 'rxjs';
import { vi } from 'vitest';
import { provideRouter } from '@angular/router';

import { CartPage } from './cart';
import { CartService } from '../../services/cart.service';

describe('CartPage (Component)', () => {
  let fixture: ComponentFixture<CartPage>;
  let component: CartPage;

  const mockCart = [
    { movieId: 'tt0111161', quantity: 2, title: 'The Shawshank Redemption' },
    { movieId: 'tt0068646', quantity: 1, title: 'The Godfather' },
  ];

  const cartServiceMock = {
    getCart: vi.fn(),
    updateQuantity: vi.fn(),
    removeFromCart: vi.fn(),
    clearCart: vi.fn(),
  };

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CartPage],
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

  it('should render titles when cart has items', () => {
    cartServiceMock.getCart.mockReturnValue(of(mockCart));

    fixture.detectChanges();

    const pageText = fixture.nativeElement.textContent as string;
    expect(pageText).toContain('The Shawshank Redemption');
    expect(pageText).toContain('The Godfather');
  });

  it('totalItems should sum quantities', () => {
    cartServiceMock.getCart.mockReturnValue(of(mockCart));
    fixture.detectChanges();

    expect(component.totalItems).toBe(3);
  });

  it('should call remove(movieId) when Remove button clicked', () => {
    cartServiceMock.getCart.mockReturnValue(of(mockCart));

    const removeSpy = vi.spyOn(component, 'remove');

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
    component.cart.set([
      { movieId: 'tt0111161', quantity: 2, title: 'The Shawshank Redemption' },
      { movieId: 'tt0068646', quantity: 1, title: 'The Godfather' },
    ]);
    cartServiceMock.removeFromCart.mockReturnValue(
      of([{ movieId: 'tt0068646', quantity: 1, title: 'The Godfather' }]),
    );

    component.remove('tt0111161');

    expect(cartServiceMock.removeFromCart).toHaveBeenCalledWith('tt0111161');
    expect(component.cart()).toEqual([
      { movieId: 'tt0068646', quantity: 1, title: 'The Godfather' },
    ]);
  });

  it('clear() should call service.clearCart and set cart empty', () => {
    component.cart.set([
      { movieId: 'tt0111161', quantity: 2, title: 'The Shawshank Redemption' },
      { movieId: 'tt0068646', quantity: 1, title: 'The Godfather' },
    ]);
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
    const updated = [{ movieId: 'tt0111161', quantity: 10, title: 'The Shawshank Redemption' }];
    cartServiceMock.updateQuantity.mockReturnValue(of(updated));

    component.setQty('tt0111161', 10);

    expect(cartServiceMock.updateQuantity).toHaveBeenCalledWith('tt0111161', 10);
    expect(component.cart()).toEqual([
      { movieId: 'tt0111161', quantity: 10, title: 'The Shawshank Redemption' },
    ]);
  });

  it('should set error signal when getCart fails', () => {
    cartServiceMock.getCart.mockReturnValue(throwError(() => new Error('Failed')));

    fixture.detectChanges();

    expect(component.error()).toBe('Failed');
    expect(component.loading()).toBe(false);
  });

  it('should set error signal when updateQuantity fails', () => {
    cartServiceMock.updateQuantity.mockReturnValue(throwError(() => new Error('Update failed')));

    component.setQty('tt0111161', 2);

    expect(component.error()).toBe('Update failed');
    expect(component.loading()).toBe(false);
  });

  it('should set error signal when remove fails', () => {
    cartServiceMock.removeFromCart.mockReturnValue(throwError(() => new Error('Remove failed')));

    component.remove('tt0111161');

    expect(component.error()).toBe('Remove failed');
    expect(component.loading()).toBe(false);
  });

  it('should set error signal when clear fails', () => {
    cartServiceMock.clearCart.mockReturnValue(throwError(() => new Error('Clear failed')));

    component.clear();

    expect(component.error()).toBe('Clear failed');
    expect(component.loading()).toBe(false);
  });

  it('should fall back to movieId when API omits title', () => {
    cartServiceMock.getCart.mockReturnValue(of([{ movieId: 'tt0999999', quantity: 1 }]));

    fixture.detectChanges();

    expect(component.cart()).toEqual([{ movieId: 'tt0999999', quantity: 1, title: 'tt0999999' }]);
  });
});

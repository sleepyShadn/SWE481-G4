import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CartItem, CartService } from '../../services/cart.service';
import { CartLineDisplay, cartItemsToDisplayLines } from '../../shared/cart-checkout.utils';

export type { CartLineDisplay };

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './cart.html',
  styleUrls: ['./cart.scss'],
})
export class CartPage implements OnInit {
  loading = signal(false);
  error = signal<string | null>(null);
  cart = signal<CartLineDisplay[]>([]);

  constructor(private cartService: CartService) {}

  ngOnInit(): void {
    this.loadCart();
  }

  private applyCartItems(items: CartItem[]): void {
    this.cart.set(cartItemsToDisplayLines(items));
  }

  loadCart() {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.getCart().subscribe({
      next: (items) => {
        this.applyCartItems(items);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(e?.message ?? 'Failed to load cart');
        this.loading.set(false);
      },
    });
  }

  inc(item: CartLineDisplay) {
    this.setQty(item.movieId, item.quantity + 1);
  }

  dec(item: CartLineDisplay) {
    const next = item.quantity - 1;
    if (next < 1) return;
    this.setQty(item.movieId, next);
  }

  setQty(movieId: string, quantity: number) {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.updateQuantity(movieId, quantity).subscribe({
      next: (items) => {
        this.applyCartItems(items);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(e?.message ?? 'Failed to update');
        this.loading.set(false);
      },
    });
  }

  setQtyFromInput(movieId: string, rawValue: unknown) {
    const quantity = Math.max(1, parseInt(String(rawValue), 10) || 1);
    this.setQty(movieId, quantity);
  }

  remove(movieId: string) {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.removeFromCart(movieId).subscribe({
      next: (items) => {
        this.applyCartItems(items);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(e?.message ?? 'Failed to remove');
        this.loading.set(false);
      },
    });
  }

  clear() {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.clearCart().subscribe({
      next: () => {
        this.cart.set([]);
        this.loading.set(false);
      },
      error: (e) => {
        this.error.set(e?.message ?? 'Failed to clear');
        this.loading.set(false);
      },
    });
  }

  get totalItems(): number {
    return this.cart().reduce((sum, it) => sum + (it.quantity ?? 0), 0);
  }
}

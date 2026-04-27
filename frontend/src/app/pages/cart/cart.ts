import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CartItem, CartService } from '../../services/cart.service';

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
  cart = signal<CartItem[]>([]);

  constructor(private cartService: CartService) {}

  ngOnInit(): void {
    this.loadCart();
  }

  loadCart(): void {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.getCart().subscribe({
      next: (items) => this.cart.set(items),
      error: (e) => this.error.set(e?.message ?? 'Failed to load cart'),
      complete: () => this.loading.set(false),
    });
  }

  setQty(movieId: string, quantity: number): void {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.updateQuantity(movieId, quantity).subscribe({
      next: (items) => this.cart.set(items),
      error: (e) => this.error.set(e?.message ?? 'Failed to update quantity'),
      complete: () => this.loading.set(false),
    });
  }

  setQtyFromInput(movieId: string, rawValue: unknown): void {
    const quantity = Math.max(1, parseInt(String(rawValue), 10) || 1);
    this.setQty(movieId, quantity);
  }

  remove(movieId: string): void {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.removeFromCart(movieId).subscribe({
      next: (items) => this.cart.set(items),
      error: (e) => this.error.set(e?.message ?? 'Failed to remove item'),
      complete: () => this.loading.set(false),
    });
  }

  clear(): void {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.clearCart().subscribe({
      next: () => this.cart.set([]),
      error: (e) => this.error.set(e?.message ?? 'Failed to clear cart'),
      complete: () => this.loading.set(false),
    });
  }

  get totalItems(): number {
    return this.cart().reduce((sum, item) => sum + item.quantity, 0);
  }
}

import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CartService } from '../../services/cart.service';

export interface CartItem {
  movieId: string;
  quantity: number;
}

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

  loadCart() {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.getCart().subscribe({
      next: (items) => this.cart.set(items),
      error: (e) => this.error.set(e?.message ?? 'Failed to load cart'),
      complete: () => this.loading.set(false),
    });
  }

  inc(item: CartItem) {
    this.setQty(item.movieId, item.quantity + 1);
  }

  dec(item: CartItem) {
    const next = item.quantity - 1;
    if (next < 1) return;
    this.setQty(item.movieId, next);
  }

  setQty(movieId: string, quantity: number) {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.updateQuantity(movieId, quantity).subscribe({
      next: (items) => this.cart.set(items),
      error: (e) => this.error.set(e?.message ?? 'Failed to update'),
      complete: () => this.loading.set(false),
    });
  }

  // ✅ الحل النهائي لتحويل القيمة من input
  setQtyFromInput(movieId: string, rawValue: any) {
    const quantity = Math.max(1, parseInt(String(rawValue), 10) || 1);
    this.setQty(movieId, quantity);
  }

  remove(movieId: string) {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.removeFromCart(movieId).subscribe({
      next: (items) => this.cart.set(items),
      error: (e) => this.error.set(e?.message ?? 'Failed to remove'),
      complete: () => this.loading.set(false),
    });
  }

  clear() {
    this.loading.set(true);
    this.error.set(null);

    this.cartService.clearCart().subscribe({
      next: () => this.cart.set([]),
      error: (e) => this.error.set(e?.message ?? 'Failed to clear'),
      complete: () => this.loading.set(false),
    });
  }

  get totalItems(): number {
    return this.cart().reduce((sum, it) => sum + (it.quantity ?? 0), 0);
  }
}
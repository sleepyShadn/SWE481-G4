import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { CartService } from '../../services/cart.service';

export interface CartItem {
  movieId: string;
  quantity: number;
}

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './checkout.html',
  styleUrl: './checkout.scss',
})
export class CheckoutPage implements OnInit {
  loading = signal(false);
  error = signal<string | null>(null);
  cart = signal<CartItem[]>([]);
  done = signal<{ saleDate: string; customerId: number; saleIds: number[] } | null>(null);

  form = {
    firstName: '',
    lastName: '',
    cardNumber: '',
    expirationDate: '', // YYYY-MM-DD
  };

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

  submit() {
    this.error.set(null);
    this.done.set(null);

    if (this.cart().length === 0) {
      this.error.set('Cart is empty');
      return;
    }

    if (
      !this.form.firstName.trim() ||
      !this.form.lastName.trim() ||
      !this.form.cardNumber.trim() ||
      !this.form.expirationDate
    ) {
      this.error.set('Fill all fields');
      return;
    }

    this.loading.set(true);

    this.cartService
      .checkout({
        firstName: this.form.firstName.trim(),
        lastName: this.form.lastName.trim(),
        cardNumber: this.form.cardNumber.trim(),
        expirationDate: this.form.expirationDate,
      })
      .subscribe({
        next: (res) => {
          this.done.set(res);
          this.cart.set([]);
        },
        error: (e) => this.error.set(e?.message ?? 'Checkout failed'),
        complete: () => this.loading.set(false),
      });
  }
}

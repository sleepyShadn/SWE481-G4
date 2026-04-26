import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { CartService } from '../../services/cart.service';
import {
  CartLineDisplay,
  cartItemsToDisplayLines,
  isExpirationDateNotPast,
  isValidCardNumber,
  normalizeCardDigits,
} from '../../shared/cart-checkout.utils';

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
  cart = signal<CartLineDisplay[]>([]);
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

  private applyCartItems(items: { movieId: string; quantity: number; title?: string }[]): void {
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

    const cardDigits = normalizeCardDigits(this.form.cardNumber);
    if (!isValidCardNumber(cardDigits)) {
      this.error.set('Invalid card number.');
      return;
    }

    if (!isExpirationDateNotPast(this.form.expirationDate)) {
      this.error.set('Expiration date must be today or in the future.');
      return;
    }

    this.loading.set(true);

    this.cartService
      .checkout({
        firstName: this.form.firstName.trim(),
        lastName: this.form.lastName.trim(),
        cardNumber: cardDigits,
        expirationDate: this.form.expirationDate,
      })
      .subscribe({
        next: (res) => {
          this.done.set(res);
          this.cart.set([]);
        },
        error: (e) => {
          this.error.set(e?.message ?? 'Checkout failed');
          this.loading.set(false);
        },
        complete: () => this.loading.set(false),
      });
  }
}

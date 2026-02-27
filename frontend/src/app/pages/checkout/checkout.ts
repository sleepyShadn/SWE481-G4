import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CheckoutService } from '../../services/checkout.service';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './checkout.html',
  styleUrl: './checkout.scss',
})
export class Checkout {
  // demo cart inputs
  movieId = '';
  quantity = 1;

  // checkout inputs
  firstName = '';
  lastName = '';
  cardNumber = '';
  expirationDate = ''; // YYYY-MM-DD

  response: unknown;

  constructor(private checkoutSvc: CheckoutService) {}

  addToCartDemo() {
    this.checkoutSvc.addToCart({ movieId: this.movieId, quantity: this.quantity }).subscribe({
      next: (res) => (this.response = res),
      error: (err) => (this.response = err?.error ?? err ?? 'Error ❌'),
    });
  }

  submit() {
    this.checkoutSvc
      .checkout({
        firstName: this.firstName,
        lastName: this.lastName,
        cardNumber: this.cardNumber,
        expirationDate: this.expirationDate,
      })
      .subscribe({
        next: (res) => (this.response = res),
        error: (err) => (this.response = err?.error ?? err ?? 'Error ❌'),
      });
  }
}

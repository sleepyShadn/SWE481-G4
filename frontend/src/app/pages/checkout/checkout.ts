import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { finalize } from 'rxjs';
import { CartItem, CartService } from '../../services/cart.service';

type CheckoutField = 'firstName' | 'lastName' | 'cardNumber' | 'expirationDate';

interface BackendErrorBody {
  message?: string | string[];
  error?: string;
}

interface BackendError {
  status?: number;
  error?: BackendErrorBody | string;
  message?: string;
}

function toBackendError(error: unknown): BackendError {
  return typeof error === 'object' && error !== null ? (error as BackendError) : {};
}

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './checkout.html',
})
export class CheckoutPage implements OnInit {
  loading = signal(false);
  error = signal<string | null>(null);
  cart = signal<CartItem[]>([]);
  done = signal<{ saleDate: string; customerId: number; saleIds: number[] } | null>(null);

  submitted = false;

  form = {
    firstName: '',
    lastName: '',
    cardNumber: '',
    expirationDate: '',
  };

  touched: Record<CheckoutField, boolean> = {
    firstName: false,
    lastName: false,
    cardNumber: false,
    expirationDate: false,
  };

  constructor(private readonly cartService: CartService) {}

  ngOnInit(): void {
    this.loadCart();
  }

  loadCart(): void {
    this.loading.set(true);
    this.error.set(null);

    this.cartService
      .getCart()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (items) => {
          this.cart.set(items);
        },
        error: (error: unknown) => {
          this.error.set(this.getErrorMessage(error, 'Failed to load cart.'));
        },
      });
  }

  markTouched(field: CheckoutField): void {
    this.touched[field] = true;
    this.error.set(null);
  }

  private shouldShow(field: CheckoutField): boolean {
    return this.submitted || this.touched[field];
  }

  get firstNameError(): string {
    if (!this.shouldShow('firstName')) return '';

    const value = this.form.firstName.trim();

    if (!value) return 'First name is required.';
    if (value.length > 50) return 'First name must be 50 characters or less.';

    return '';
  }

  get lastNameError(): string {
    if (!this.shouldShow('lastName')) return '';

    const value = this.form.lastName.trim();

    if (!value) return 'Last name is required.';
    if (value.length > 50) return 'Last name must be 50 characters or less.';

    return '';
  }

  get cardNumberError(): string {
    if (!this.shouldShow('cardNumber')) return '';

    const value = this.form.cardNumber.trim();

    if (!value) return 'Credit card number is required.';
    if (!/^\d+$/.test(value)) return 'Credit card number must contain digits only.';
    if (value.length < 13 || value.length > 19) {
      return 'Credit card number must be between 13 and 19 digits.';
    }

    return '';
  }

  get expirationDateError(): string {
    if (!this.shouldShow('expirationDate')) return '';

    if (!this.form.expirationDate.trim()) {
      return 'Expiration date is required.';
    }

    return '';
  }

  get formInvalid(): boolean {
    return (
      !this.form.firstName.trim() ||
      !this.form.lastName.trim() ||
      !this.form.cardNumber.trim() ||
      !this.form.expirationDate.trim() ||
      !!this.firstNameError ||
      !!this.lastNameError ||
      !!this.cardNumberError ||
      !!this.expirationDateError
    );
  }

  submit(): void {
    this.submitted = true;
    this.error.set(null);
    this.done.set(null);

    if (this.cart().length === 0) {
      this.error.set('Your cart is empty. Add a movie before checkout.');
      return;
    }

    if (this.formInvalid) {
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
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (res) => {
          this.done.set(res);
          this.cart.set([]);
        },
        error: (error: unknown) => {
          console.error('CHECKOUT ERROR:', error);
          this.error.set(
            this.getErrorMessage(error, 'Checkout failed. Please check your card information.'),
          );
        },
      });
  }

  private getErrorMessage(error: unknown, fallback: string): string {
    const e = toBackendError(error);

    if (e.status === 0) {
      return 'Cannot connect to the backend. Make sure the server is running.';
    }

    const body = e.error;

    if (typeof body === 'string') {
      return body;
    }

    if (typeof body?.message === 'string') {
      return body.message;
    }

    if (Array.isArray(body?.message)) {
      return body.message[0] ?? fallback;
    }

    if (typeof body?.error === 'string') {
      return body.error;
    }

    if (typeof e.message === 'string') {
      return e.message;
    }

    return fallback;
  }
}

import { ChangeDetectorRef, Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

type RegisterField =
  | 'firstName'
  | 'lastName'
  | 'address'
  | 'email'
  | 'password'
  | 'creditCardId'
  | 'creditCardFirstName'
  | 'creditCardLastName'
  | 'creditCardExpiration';

interface BackendErrorBody {
  message?: string | string[];
  error?: string;
}

interface BackendError {
  status?: number;
  error?: BackendErrorBody | string;
}

function toBackendError(error: unknown): BackendError {
  return typeof error === 'object' && error !== null ? (error as BackendError) : {};
}

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './register.html',
})
export class RegisterComponent {
  firstName = '';
  lastName = '';
  address = '';
  email = '';
  password = '';

  creditCardId = '';
  creditCardFirstName = '';
  creditCardLastName = '';
  creditCardExpiration = '';

  loading = false;
  submitted = false;
  error = '';

  serverFieldErrors: Partial<Record<RegisterField, string>> = {};

  touched: Record<RegisterField, boolean> = {
    firstName: false,
    lastName: false,
    address: false,
    email: false,
    password: false,
    creditCardId: false,
    creditCardFirstName: false,
    creditCardLastName: false,
    creditCardExpiration: false,
  };

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  markTouched(field: RegisterField): void {
    this.touched = {
      ...this.touched,
      [field]: true,
    };

    this.clearFieldServerError(field);
  }

  clearFieldServerError(field: RegisterField): void {
    const updatedErrors = { ...this.serverFieldErrors };
    delete updatedErrors[field];

    this.serverFieldErrors = updatedErrors;
    this.error = '';
  }

  private shouldShow(field: RegisterField): boolean {
    return this.submitted || this.touched[field] || !!this.serverFieldErrors[field];
  }

  get firstNameError(): string {
    if (!this.shouldShow('firstName')) return '';

    const value = this.firstName.trim();

    if (!value) return 'First name is required.';
    if (value.length < 2) return 'First name must be at least 2 characters.';
    if (value.length > 50) return 'First name must be 50 characters or less.';

    return this.serverFieldErrors.firstName ?? '';
  }

  get lastNameError(): string {
    if (!this.shouldShow('lastName')) return '';

    const value = this.lastName.trim();

    if (!value) return 'Last name is required.';
    if (value.length < 2) return 'Last name must be at least 2 characters.';
    if (value.length > 50) return 'Last name must be 50 characters or less.';

    return this.serverFieldErrors.lastName ?? '';
  }

  get addressError(): string {
    if (!this.shouldShow('address')) return '';

    const value = this.address.trim();

    if (!value) return 'Address is required.';
    if (value.length < 5) return 'Address must be at least 5 characters.';
    if (value.length > 200) return 'Address must be 200 characters or less.';

    return this.serverFieldErrors.address ?? '';
  }

  get emailError(): string {
    if (!this.shouldShow('email')) return '';

    const value = this.email.trim();

    if (!value) return 'Email is required.';
    if (!this.isValidEmail(value)) return 'Enter a valid email address.';
    if (value.length > 50) return 'Email must be 50 characters or less.';

    return this.serverFieldErrors.email ?? '';
  }

  get passwordError(): string {
    if (!this.shouldShow('password')) return '';

    if (!this.password.trim()) return 'Password is required.';
    if (this.password.length < 6) return 'Password must be at least 6 characters.';
    if (this.password.length > 20) return 'Password must be 20 characters or less.';

    return this.serverFieldErrors.password ?? '';
  }

  get creditCardIdError(): string {
    if (!this.shouldShow('creditCardId')) return '';

    const value = this.creditCardId.trim();

    if (!value) return 'Credit card number is required.';
    if (!/^\d+$/.test(value)) return 'Credit card number must contain digits only.';
    if (value.length < 13 || value.length > 19) {
      return 'Credit card number must be between 13 and 19 digits.';
    }

    return this.serverFieldErrors.creditCardId ?? '';
  }

  get creditCardFirstNameError(): string {
    if (!this.shouldShow('creditCardFirstName')) return '';

    const value = this.creditCardFirstName.trim();

    if (!value) return 'Card first name is required.';
    if (value.length < 2) return 'Card first name must be at least 2 characters.';
    if (value.length > 50) return 'Card first name must be 50 characters or less.';

    return this.serverFieldErrors.creditCardFirstName ?? '';
  }

  get creditCardLastNameError(): string {
    if (!this.shouldShow('creditCardLastName')) return '';

    const value = this.creditCardLastName.trim();

    if (!value) return 'Card last name is required.';
    if (value.length < 2) return 'Card last name must be at least 2 characters.';
    if (value.length > 50) return 'Card last name must be 50 characters or less.';

    return this.serverFieldErrors.creditCardLastName ?? '';
  }

  get creditCardExpirationError(): string {
    if (!this.shouldShow('creditCardExpiration')) return '';

    const value = this.creditCardExpiration.trim();

    if (!value) return 'Expiration date is required.';
    if (this.isExpiredDate(value)) return 'Expiration date must be in the future.';

    return this.serverFieldErrors.creditCardExpiration ?? '';
  }

  get formInvalid(): boolean {
    return (
      !this.firstName.trim() ||
      !this.lastName.trim() ||
      !this.address.trim() ||
      !this.email.trim() ||
      !this.password.trim() ||
      !this.creditCardId.trim() ||
      !this.creditCardFirstName.trim() ||
      !this.creditCardLastName.trim() ||
      !this.creditCardExpiration.trim() ||
      !!this.firstNameError ||
      !!this.lastNameError ||
      !!this.addressError ||
      !!this.emailError ||
      !!this.passwordError ||
      !!this.creditCardIdError ||
      !!this.creditCardFirstNameError ||
      !!this.creditCardLastNameError ||
      !!this.creditCardExpirationError
    );
  }

  register(): void {
    this.submitted = true;
    this.error = '';
    this.serverFieldErrors = {};

    if (this.formInvalid) {
      return;
    }

    this.loading = true;

    this.authService
      .register({
        firstName: this.firstName.trim(),
        lastName: this.lastName.trim(),
        address: this.address.trim(),
        email: this.email.trim(),
        password: this.password,
        creditCardId: this.creditCardId.trim(),
        creditCardFirstName: this.creditCardFirstName.trim(),
        creditCardLastName: this.creditCardLastName.trim(),
        creditCardExpiration: this.creditCardExpiration,
      })
      .subscribe({
        next: () => {
          this.loading = false;
          alert('Account created successfully. Please login.');
          this.router.navigate(['/login']);
        },
        error: (error: unknown) => {
          console.error('REGISTER ERROR:', error);

          this.loading = false;
          this.applyBackendError(error);
          this.cdr.detectChanges();
        },
      });
  }

  private applyBackendError(error: unknown): void {
    const e = toBackendError(error);
    const message = this.extractBackendMessage(error);
    const lower = message.toLowerCase();

    this.submitted = true;

    if (e.status === 0) {
      this.error = 'Cannot connect to the backend. Make sure the server is running.';
      return;
    }

    if (lower.includes('email')) {
      this.touched = {
        ...this.touched,
        email: true,
      };

      this.serverFieldErrors = {
        ...this.serverFieldErrors,
        email: message || 'Email already exists.',
      };

      return;
    }

    if (lower.includes('credit') || lower.includes('card')) {
      this.error = message || 'Credit card error. Please check the card information.';
      return;
    }

    if (lower.includes('password')) {
      this.touched = {
        ...this.touched,
        password: true,
      };

      this.serverFieldErrors = {
        ...this.serverFieldErrors,
        password: message,
      };

      return;
    }

    if (lower.includes('first')) {
      this.touched = {
        ...this.touched,
        firstName: true,
      };

      this.serverFieldErrors = {
        ...this.serverFieldErrors,
        firstName: message,
      };

      return;
    }

    if (lower.includes('last')) {
      this.touched = {
        ...this.touched,
        lastName: true,
      };

      this.serverFieldErrors = {
        ...this.serverFieldErrors,
        lastName: message,
      };

      return;
    }

    if (lower.includes('address')) {
      this.touched = {
        ...this.touched,
        address: true,
      };

      this.serverFieldErrors = {
        ...this.serverFieldErrors,
        address: message,
      };

      return;
    }

    this.error = message || 'Registration failed.';
  }

  private extractBackendMessage(error: unknown): string {
    const e = toBackendError(error);
    const backendBody = e.error;

    if (typeof backendBody === 'string') {
      return backendBody;
    }

    if (Array.isArray(backendBody?.message)) {
      return backendBody.message[0] ?? 'Registration failed.';
    }

    if (typeof backendBody?.message === 'string') {
      return backendBody.message;
    }

    if (typeof backendBody?.error === 'string') {
      return backendBody.error;
    }

    return 'Registration failed.';
  }

  private isValidEmail(value: string): boolean {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
  }

  private isExpiredDate(value: string): boolean {
    if (!value) return false;

    const selectedDate = new Date(value);
    const today = new Date();

    selectedDate.setHours(0, 0, 0, 0);
    today.setHours(0, 0, 0, 0);

    return selectedDate <= today;
  }
}

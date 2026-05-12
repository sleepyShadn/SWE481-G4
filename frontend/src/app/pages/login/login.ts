import { Component, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';

type LoginField = 'email' | 'password';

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
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './login.html',
})
export class LoginComponent {
  email = '';
  password = '';

  error = signal('');
  loading = signal(false);
  submitted = signal(false);

  touched: Record<LoginField, boolean> = {
    email: false,
    password: false,
  };

  constructor(
    private readonly auth: AuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
  ) {}

  markTouched(field: LoginField): void {
    this.touched = {
      ...this.touched,
      [field]: true,
    };

    this.error.set('');
  }

  /**
   * Only in-app relative URLs are allowed (prevents open redirects).
   */
  private safeReturnUrl(raw: string | null): string | null {
    if (raw == null) return null;

    const url = raw.trim();

    if (!url.startsWith('/') || url.startsWith('//')) {
      return null;
    }

    return url;
  }

  private navigateAfterLogin(): void {
    const target = this.safeReturnUrl(this.route.snapshot.queryParamMap.get('returnUrl'));

    if (target) {
      void this.router.navigateByUrl(target);
      return;
    }

    void this.router.navigate(['/movies']);
  }

  private shouldShow(field: LoginField): boolean {
    return this.submitted() || this.touched[field];
  }

  get emailError(): string {
    if (!this.shouldShow('email')) return '';

    const value = this.email.trim();

    if (!value) return 'Email is required.';
    if (!this.isValidEmail(value)) return 'Enter a valid email address.';

    return '';
  }

  get passwordError(): string {
    if (!this.shouldShow('password')) return '';

    if (!this.password.trim()) return 'Password is required.';
    if (this.password.length < 6) return 'Password must be at least 6 characters.';

    return '';
  }

  get formInvalid(): boolean {
    return (
      !this.email.trim() ||
      !this.isValidEmail(this.email.trim()) ||
      !this.password.trim() ||
      this.password.length < 6
    );
  }

  submit(): void {
    this.submitted.set(true);
    this.error.set('');

    if (this.formInvalid) {
      return;
    }

    this.loading.set(true);

    this.auth
      .login({
        email: this.email.trim(),
        password: this.password,
      })
      .subscribe({
        next: () => {
          this.loading.set(false);
          this.error.set('');
          this.navigateAfterLogin();
        },
        error: (error: unknown) => {
          this.loading.set(false);
          this.applyBackendError(error);
        },
      });
  }

  private applyBackendError(error: unknown): void {
    const err = toBackendError(error);

    if (err.status === 0) {
      this.error.set('Cannot connect to the backend. Make sure the server is running.');
      return;
    }

    if (err.status === 401 || err.status === 403) {
      this.error.set('Invalid email or password.');
      return;
    }

    const message = this.extractBackendMessage(error);

    this.error.set(message || 'Invalid email or password.');
  }

  private extractBackendMessage(error: unknown): string {
    const err = toBackendError(error);
    const body = err.error;

    if (typeof body === 'string') {
      return body;
    }

    if (Array.isArray(body?.message)) {
      return body.message[0] ?? 'Invalid email or password.';
    }

    if (typeof body?.message === 'string') {
      return body.message;
    }

    if (typeof body?.error === 'string') {
      return body.error;
    }

    return 'Invalid email or password.';
  }

  private isValidEmail(value: string): boolean {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
  }
}

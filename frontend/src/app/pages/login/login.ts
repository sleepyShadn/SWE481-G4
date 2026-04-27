import { Component, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../services/auth.service';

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

  constructor(
    private readonly auth: AuthService,
    private readonly router: Router,
  ) {}

  submit(): void {
    this.error.set('');
    this.loading.set(true);

    this.auth.login({ email: this.email, password: this.password }).subscribe({
      next: () => {
        this.loading.set(false);
        this.error.set('');
        this.router.navigate(['/movies']);
      },
      error: (err) => {
        console.log('LOGIN ERROR RESPONSE:', err);
        console.log('LOGIN ERROR BODY:', err?.error);

        this.loading.set(false);
        this.error.set(err?.error?.message || 'Invalid email or password');
      },
    });
  }

  clearServerError(): void {
    if (this.error()) {
      this.error.set('');
    }
  }
}

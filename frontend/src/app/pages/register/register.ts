import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth.service';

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
  error = '';

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router,
  ) {}

  register(): void {
    this.error = '';

    if (
      !this.firstName.trim() ||
      !this.lastName.trim() ||
      !this.address.trim() ||
      !this.email.trim() ||
      !this.password.trim() ||
      !this.creditCardId.trim() ||
      !this.creditCardFirstName.trim() ||
      !this.creditCardLastName.trim() ||
      !this.creditCardExpiration.trim()
    ) {
      this.error = 'Please fill in all required fields.';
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
        error: (e) => {
          console.error(e);
          this.loading = false;
          this.error = e?.error?.message ?? 'Registration failed.';
        },
      });
  }
}

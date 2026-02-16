import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h2>Main Page</h2>
    <p>User: {{ email }}</p>
    <button type="button" (click)="logout()">Logout</button>
<<<<<<< HEAD
  `,
})
export class HomeComponent implements OnInit {
  email = '';
  constructor(
    private auth: AuthService,
    private router: Router,
  ) {}
=======
  `
})
export class HomeComponent implements OnInit {
  email = '';

  constructor(private auth: AuthService, private router: Router) {}
>>>>>>> 15ae108d3585fbe42b81d29c7d6491ee7a3b87f6

  ngOnInit() {
    this.auth.me().subscribe({
      next: (u) => (this.email = u.email),
      error: () => {
        this.auth.logout();
        this.router.navigate(['/login']);
<<<<<<< HEAD
      },
=======
      }
>>>>>>> 15ae108d3585fbe42b81d29c7d6491ee7a3b87f6
    });
  }

  logout() {
<<<<<<< HEAD
    this.auth.logout();
    this.router.navigate(['/login']);
  }
=======
  // clear locally first so user is logged out immediately
  localStorage.removeItem('auth_token');

  this.auth.logout().subscribe({
    next: () => this.router.navigate(['/login']),
    error: () => this.router.navigate(['/login'])
  });
}
>>>>>>> 15ae108d3585fbe42b81d29c7d6491ee7a3b87f6
}

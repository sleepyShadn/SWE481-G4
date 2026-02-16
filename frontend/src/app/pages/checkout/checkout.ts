import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './checkout.html',
  styleUrl: './checkout.scss',
})
export class Checkout {
  movieId = '';
  quantity = 1;
  response: unknown;

  constructor(private http: HttpClient) {}

  submit() {
    this.http
      .post('http://localhost:8080/api/checkout', {
        movieId: this.movieId,
        quantity: this.quantity,
      })
      .subscribe({
        next: (res) => {
          this.response = res;
        },
        error: (err) => {
          this.response = 'Error occurred ❌';
          console.error(err);
        },
      });
  }
}
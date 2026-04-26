import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Location } from '@angular/common';
import { ActivatedRoute, RouterLink, Router } from '@angular/router';
import { MovieService, MovieDetails } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

@Component({
  selector: 'app-single-movie',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './single-movie.html',
  styleUrl: './single-movie.scss',
})
export class SingleMovie implements OnInit {
  movie?: MovieDetails;
  error = '';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly api: MovieService,
    private readonly cdr: ChangeDetectorRef,
    private readonly cartService: CartService,
    private readonly location: Location,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.api.getMovieById(id).subscribe({
      next: (data) => {
        console.log('Movie data received:', data);
        this.movie = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('getMovieById error', err);
      },
    });
  }

  goBack() {
    if (window.history.length > 1) {
      this.location.back();
    } else {
      this.router.navigate(['/movies']);
    }
  }

  getGenreNames(): string {
    return (this.movie?.genres ?? []).map((g) => g.name).join(', ');
  }

  addToCart(movie: MovieDetails) {
    this.error = '';

    console.log('Trying to add movie to cart:', movie.id);

    this.cartService.addToCart(movie.id, 1).subscribe({
      next: (updatedCart) => {
        console.log('Cart updated:', updatedCart);
        alert(`${movie.title} has been added to your cart!`);
      },
      error: (err) => {
        console.error('Add to cart failed:', err);
        this.error =
          'Could not add to cart. Status: ' +
          (err?.status ?? 'unknown') +
          ' - ' +
          (err?.error?.message ?? err?.message ?? 'Unknown error');
      },
    });
  }
}
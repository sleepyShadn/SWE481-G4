import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MovieService, MovieDetails } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';
import { CommonModule, Location } from '@angular/common';

@Component({
  selector: 'app-single-movie',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './single-movie.html',
})
export class SingleMovie implements OnInit {
  movie?: MovieDetails;
  error = '';
  loading = false;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly api: MovieService,
    private readonly cdr: ChangeDetectorRef,
    private readonly cartService: CartService,
    private readonly location: Location,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.api.getMovieById(id).subscribe({
      next: (data) => {
        this.movie = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('getMovieById error', err);
      },
    });
  }

  getGenreNames(): string {
    return (this.movie?.genres ?? []).map((g) => g.name).join(', ');
  }

  addToCart(movie: MovieDetails): void {
    this.loading = true;
    this.error = '';

    this.cartService.addToCart(movie.id, 1).subscribe({
      next: () => {
        alert(`${movie.title} added to cart`);
        this.loading = false;
      },
      error: (error) => {
        console.error('Add to cart error:', error);
        this.error = error?.error?.message || error?.message || 'Failed to add movie to cart';
        alert(this.error);
        this.loading = false;
      },
    });
  }

  goBack(): void {
    this.location.back();
  }
}

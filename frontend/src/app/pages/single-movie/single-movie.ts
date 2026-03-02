import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MovieService, MovieDetails } from '../../services/movies.service';
import { CartService } from '../../services/cart.service'; // add

@Component({
  selector: 'app-single-movie',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './single-movie.html',
})
export class SingleMovie implements OnInit {
  movie?: MovieDetails;
  error = ''; // add

  constructor(
    private readonly route: ActivatedRoute,
    private readonly api: MovieService,
    private readonly cdr: ChangeDetectorRef,
    private readonly cartService: CartService, // add
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.api.getMovieById(id).subscribe({
      next: (data) => {
        console.log('Movie data received:', data);
        this.movie = data;
        console.log('Movie assigned to component');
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

  // Required: Add to Shopping Cart (same style as MovieListComponent)
  addToCart(movie: MovieDetails) {
    this.error = '';
    this.cartService.addToCart(movie.id, 1).subscribe({
      next: (updatedCart) => {
        console.log('Cart updated:', updatedCart);
        alert(`${movie.title} has been added to your cart!`);
      },
      error: (err) => {
        this.error = 'Could not add to cart: ' + (err?.message ?? err);
      },
    });
  }
}

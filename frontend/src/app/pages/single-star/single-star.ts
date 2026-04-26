import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule, Location } from '@angular/common';
import { ActivatedRoute, RouterModule, Router } from '@angular/router';
import { MovieService, StarDetails } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

@Component({
  selector: 'app-single-star',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './single-star.html',
  styleUrl: './single-star.scss',
})
export class SingleStar implements OnInit {
  star?: StarDetails;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private movieApi: MovieService,
    private cdr: ChangeDetectorRef,
    private cartService: CartService,
    private location: Location,
    private router: Router,
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.movieApi.getStarById(id).subscribe({
      next: (data) => {
        this.star = data;
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('Error fetching star:', err);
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

  addToCart(movieId: string, title?: string) {
    this.error = '';

    console.log('Trying to add movie to cart:', movieId);

    this.cartService.addToCart(movieId, 1).subscribe({
      next: (res) => {
        console.log('Added to cart successfully:', res);
        alert(`${title ?? 'Movie'} has been added to your cart!`);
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
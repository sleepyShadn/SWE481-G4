import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MovieService, StarDetails } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

@Component({
  selector: 'app-single-star',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './single-star.html',
})
export class SingleStar implements OnInit {
  star?: StarDetails;
  error = '';

  constructor(
    private route: ActivatedRoute,
    private movieApi: MovieService,
    private cdr: ChangeDetectorRef,
    private cartService: CartService,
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

  addToCart(movieId: string, title?: string) {
    this.error = '';
    this.cartService.addToCart(movieId, 1).subscribe({
      next: () => {
        alert(`${title ?? 'Movie'} has been added to your cart!`);
      },
      error: (err) => {
        this.error = 'Could not add to cart: ' + (err?.message ?? err);
      },
    });
  }
}

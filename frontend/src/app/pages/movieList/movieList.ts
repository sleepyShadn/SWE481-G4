import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import {
  MovieService,
  MovieResponse,
  GenreResponse,
  PagedResponse,
} from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

@Component({
  selector: 'app-movie-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './movieList.html',
  styleUrls: ['./movieList.scss'],
})
export class MovieListComponent implements OnInit {
  // Search filters
  searchTitle = '';
  searchYear: number | null = null;
  searchDirector = '';
  searchStar = '';

  // Sorting
  sortBy = 'title';
  sortDirection = 'asc';
  sortOptions = ['title', 'rating'];
  directionOptions = ['asc', 'desc'];

  // Pagination
  currentPage = 0;
  pageSize = 10;
  pageSizeOptions = [10, 25, 50, 100];
  totalPages = 0;
  totalElements = 0;

  // Results
  movies: MovieResponse[] = [];
  loading = false;
  error = '';

  // Browse
  genres: GenreResponse[] = [];
  titleCharacters: string[] = [];
  showBrowseGenres = false;
  showBrowseTitles = false;

  constructor(
    private movieService: MovieService,
    private cartService: CartService,
  ) {}

  ngOnInit() {
    this.loadGenres();
    this.search();
  }

  /**
   *  search+filters
   */
  search() {
    if (this.loading) return;
    this.loading = true;
    this.error = '';
    this.currentPage = 0;

    this.movieService
      .searchMovies(
        this.searchTitle || undefined,
        this.searchYear || undefined,
        this.searchDirector || undefined,
        this.searchStar || undefined,
        this.sortBy,
        this.sortDirection,
        this.currentPage,
        this.pageSize,
      )
      .subscribe({
        next: (response: PagedResponse<MovieResponse>) => {
          this.movies = response.content;
          this.totalElements = response.totalElements;
          this.totalPages = response.totalPages;
          this.loading = false;
        },
        error: () => {
          this.error = 'Failed to load movies';
          this.loading = false;
        },
      });
  }

  /**
   * Clear
   */
  clearSearch() {
    this.searchTitle = '';
    this.searchYear = null;
    this.searchDirector = '';
    this.searchStar = '';
    this.sortBy = 'title';
    this.sortDirection = 'asc';
    this.currentPage = 0;
    this.search();
  }

  /**
   * genre list
   */
  loadGenres() {
    this.movieService.getGenres().subscribe({
      next: (genres: GenreResponse[]) => {
        this.genres = genres;
      },
      error: () => {
        this.error = 'Failed to load genres';
      },
    });
  }

  /**
   * Browse by genre
   */
  browseByGenre(genreId: number) {
    //LATER CHANGE TO MOVIE NAME
    if (this.loading) return;
    this.loading = true;
    this.error = '';
    this.currentPage = 0;

    this.movieService.getMoviesByGenre(genreId, this.currentPage, this.pageSize).subscribe({
      next: (response: PagedResponse<MovieResponse>) => {
        this.movies = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.loading = false;
        this.showBrowseGenres = false;
      },
      error: () => {
        this.error = 'Failed to load movies by genre';
        this.loading = false;
      },
    });
  }

  /**
   * Browse by character
   */
  browseByTitleChar(char: string) {
    if (this.loading) return;
    this.loading = true;
    this.error = '';
    this.currentPage = 0;

    this.movieService.getMoviesByTitleChar(char, this.currentPage, this.pageSize).subscribe({
      next: (response: PagedResponse<MovieResponse>) => {
        this.movies = response.content;
        this.totalElements = response.totalElements;
        this.totalPages = response.totalPages;
        this.loading = false;
        this.showBrowseTitles = false;
      },
      error: () => {
        this.error = 'Failed to load movies by title character';
        this.loading = false;
      },
    });
  }

  /**
   * Handle sort change
   */
  onSortChange() {
    this.currentPage = 0;
    this.search();
  }

  /**
   * Handle page size change
   */
  onPageSizeChange() {
    this.currentPage = 0;
    this.search();
  }

  /**
   * Go to next page
   */
  nextPage() {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.search();
    }
  }

  /**
   * Go to previous page
   */
  prevPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.search();
    }
  }

  /**
   * Check next button disabled
   */
  isNextDisabled(): boolean {
    return this.loading || this.currentPage >= this.totalPages - 1;
  }

  /**
   * Check prev button disabled
   */
  isPrevDisabled(): boolean {
    return this.loading || this.currentPage <= 0;
  }

  /**
   *  genres list with links (code from main)
   */
  getGenreNames(genres: { id: number | string; name: string }[]): string {
    return (genres ?? []).map((g) => g.name).join(', ');
  }

  /**
   * Format stars as list
   */
  getStarNames(stars: { id: string; name: string }[]): string {
    return stars.map((s) => s.name).join(', ');
  }

  /** add to cart method */
  addToCart(movie: MovieResponse) {
    this.error = '';
    //add movie to cart with quantity=1
    this.cartService.addToCart(movie.id, 1).subscribe({
      next: (updatedCart) => {
        // Logic after successful add
        console.log('Cart updated:', updatedCart);
        alert(`${movie.title} has been added to your cart!`);
      },
      error: (err) => {
        this.error = 'Could not add to cart: ' + err.message;
      },
    });
  }

  /**
   * display info
   */
  getPageInfo(): string {
    if (this.movies.length === 0) {
      return 'No results';
    }
    const startItem = this.currentPage * this.pageSize + 1;
    const endItem = Math.min((this.currentPage + 1) * this.pageSize, this.totalElements);
    return `Showing ${startItem}-${endItem} of ${this.totalElements}`;
  }
}

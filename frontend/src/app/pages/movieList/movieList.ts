import { Component, OnInit, ChangeDetectorRef, NgZone } from '@angular/core';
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
    private readonly movieService: MovieService,
    private readonly cartService: CartService,
    private readonly cdr: ChangeDetectorRef,
    private readonly zone: NgZone,
  ) {}

  ngOnInit() {
    this.buildTitleCharacters();
    this.loadGenres();
  }

  /**
   * Search + filters
 
   */
  search(resetPage = true) {
    if (this.loading) return;

    this.loading = true;
    this.error = '';
    if (resetPage) this.currentPage = 0;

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
          this.zone.run(() => {
            this.movies = response?.content ?? [];
            this.totalElements = response?.totalElements ?? 0;
            this.totalPages = response?.totalPages ?? 0;
            this.loading = false;

            // force refresh
            this.cdr.detectChanges();
          });
        },
        error: () => {
          this.zone.run(() => {
            this.error = 'Failed to load movies';
            this.movies = [];
            this.totalElements = 0;
            this.totalPages = 0;
            this.loading = false;
            this.cdr.detectChanges();
          });
        },
      });
  }

  clearSearch() {
    this.searchTitle = '';
    this.searchYear = null;
    this.searchDirector = '';
    this.searchStar = '';
    this.sortBy = 'title';
    this.sortDirection = 'asc';
    this.currentPage = 0;

    this.search(true);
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
   * For toggles
   */

  toggleBrowseGenres() {
    this.showBrowseGenres = !this.showBrowseGenres;
    if (this.showBrowseGenres) this.showBrowseTitles = false;
  }

  toggleBrowseTitles() {
    this.showBrowseTitles = !this.showBrowseTitles;
    if (this.showBrowseTitles) this.showBrowseGenres = false;
  }

  /**
   *  show titles for Browse by Title Character
   */

  private buildTitleCharacters() {
    const digits = Array.from({ length: 10 }, (_, i) => String(i)); // "0".."9"
    const letters = Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i)); // "A".."Z"
    this.titleCharacters = [...digits, ...letters];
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

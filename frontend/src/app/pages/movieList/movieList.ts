import { Component, OnInit, ChangeDetectorRef, NgZone } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import {
  MovieService,
  MovieResponse,
  GenreResponse,
  PagedResponse,
} from '../../services/movies.service';
import { CartService } from '../../services/cart.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-movie-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './movieList.html',
  styleUrls: ['./movieList.scss'],
})
export class MovieListComponent implements OnInit {
  searchTitle = '';
  searchYear: number | null = null;
  searchDirector = '';
  searchStar = '';

  sortBy = 'title';
  sortDirection = 'asc';
  sortOptions = ['title', 'rating'];
  directionOptions = ['asc', 'desc'];

  currentPage = 0;
  pageSize = 10;
  pageSizeOptions = [10, 25, 50, 100];
  totalPages = 0;
  totalElements = 0;

  movies: MovieResponse[] = [];
  loading = false;
  error = '';

  genres: GenreResponse[] = [];
  titleCharacters: string[] = [];
  showBrowseGenres = false;
  showBrowseTitles = false;

  constructor(
    private readonly movieService: MovieService,
    private readonly cartService: CartService,
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef,
    private readonly zone: NgZone,
  ) {}

  ngOnInit() {
    this.buildTitleCharacters();
    this.loadGenres();
  }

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

  toggleBrowseGenres() {
    this.showBrowseGenres = !this.showBrowseGenres;
    if (this.showBrowseGenres) this.showBrowseTitles = false;
  }

  toggleBrowseTitles() {
    this.showBrowseTitles = !this.showBrowseTitles;
    if (this.showBrowseTitles) this.showBrowseGenres = false;
  }

  private buildTitleCharacters() {
    const digits = Array.from({ length: 10 }, (_, i) => String(i));
    const letters = Array.from({ length: 26 }, (_, i) => String.fromCharCode(65 + i));
    this.titleCharacters = [...digits, ...letters];
  }

  browseByGenre(genreId: number) {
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

  onSortChange() {
    this.currentPage = 0;
    this.search();
  }

  onPageSizeChange() {
    this.currentPage = 0;
    this.search();
  }

  nextPage() {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.search();
    }
  }

  prevPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.search();
    }
  }

  isNextDisabled(): boolean {
    return this.loading || this.currentPage >= this.totalPages - 1;
  }

  isPrevDisabled(): boolean {
    return this.loading || this.currentPage <= 0;
  }

  getGenreNames(genres: { id: number | string; name: string }[]): string {
    return (genres ?? []).map((g) => g.name).join(', ');
  }

  getStarNames(stars: { id: string; name: string }[]): string {
    return stars.map((s) => s.name).join(', ');
  }

  addToCart(movie: MovieResponse) {
    this.error = '';
    this.cartService.addToCart(movie.id, 1).subscribe({
      next: (updatedCart) => {
        console.log('Cart updated:', updatedCart);
        alert(`${movie.title} has been added to your cart!`);
      },
      error: (err) => {
        this.error = 'Could not add to cart: ' + err.message;
      },
    });
  }

  logout() {
    this.error = '';

    this.authService.logout().subscribe({
      next: () => {
        this.router.navigate(['/login']);
      },
      error: () => {
        this.error = 'Logout failed';
      },
    });
  }

  getPageInfo(): string {
    if (this.movies.length === 0) {
      return 'No results';
    }
    const startItem = this.currentPage * this.pageSize + 1;
    const endItem = Math.min((this.currentPage + 1) * this.pageSize, this.totalElements);
    return `Showing ${startItem}-${endItem} of ${this.totalElements}`;
  }
}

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
import { finalize } from 'rxjs';
import { MovieSearchStateService } from '../../services/movie-search-state.service';

@Component({
  selector: 'app-movie-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './movieList.html',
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
  addingToCart = false;
  hasRequestedResults = false;

  genres: GenreResponse[] = [];
  titleCharacters: string[] = [];

  showBrowseGenres = false;
  showBrowseTitles = false;

  currentMode: 'search' | 'genre' | 'title' = 'search';

  selectedGenreId: number | null = null;
  selectedTitleChar: string | null = null;
  selectedGenreName: string | null = null;

  constructor(
    private readonly movieService: MovieService,
    private readonly cartService: CartService,
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly cdr: ChangeDetectorRef,
    private readonly zone: NgZone,
    private readonly movieSearchStateService: MovieSearchStateService,
  ) {}

  ngOnInit(): void {
    this.buildTitleCharacters();
    this.loadGenres();

    const savedState = this.movieSearchStateService.getState();

    if (savedState) {
      this.searchTitle = savedState.title;
      this.searchYear = savedState.year;
      this.searchDirector = savedState.director;
      this.searchStar = savedState.star;

      this.sortBy = savedState.sortBy;
      this.sortDirection = savedState.sortDirection;
      this.currentPage = savedState.page;
      this.pageSize = savedState.pageSize;

      this.movies = savedState.movies;
      this.totalElements = savedState.totalElements;
      this.totalPages = savedState.totalPages;
      this.hasRequestedResults = savedState.hasRequestedResults;

      this.currentMode = savedState.mode;
      this.selectedGenreId = savedState.selectedGenreId;
      this.selectedGenreName = savedState.selectedGenreName;
      this.selectedTitleChar = savedState.selectedTitleChar;

      this.loading = false;
      this.error = '';

      this.cdr.detectChanges();

      // Automatically logout the user after session timeout
      setTimeout(() => {
        this.authService.logout().subscribe({
          next: () => {
            this.router.navigate(['/login']);
          },
          error: () => {
            alert('Your session has expired. Please login again.');
            this.router.navigate(['/login']);
          },
        });
      }, 3600000);

      return;
    }

    this.loadAllMovies();

    // Automatically logout the user after session timeout
    setTimeout(() => {
      this.authService.logout().subscribe({
        next: () => {
          this.router.navigate(['/login']);
        },
        error: () => {
          alert('Your session has expired. Please login again.');
          this.router.navigate(['/login']);
        },
      });
    }, 3600000);
  }

  loadAllMovies(resetPage = true): void {
    if (this.loading) return;

    this.currentMode = 'search';
    this.selectedGenreId = null;
    this.selectedGenreName = null;
    this.selectedTitleChar = null;
    this.hasRequestedResults = true;
    this.loading = true;
    this.error = '';

    if (resetPage) {
      this.currentPage = 0;
    }

    this.movieService
      .getAllMovies(this.sortBy, this.sortDirection, this.currentPage, this.pageSize)
      .subscribe({
        next: (response: PagedResponse<MovieResponse>) => {
          this.zone.run(() => {
            this.movies = response?.content ?? [];
            this.totalElements = response?.totalElements ?? 0;
            this.totalPages = response?.totalPages ?? 0;
            this.loading = false;
            this.saveCurrentSearchState();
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

  search(resetPage = true): void {
    if (this.loading) return;

    const hasSearchInput =
      this.searchTitle.trim() ||
      this.searchYear !== null ||
      this.searchDirector.trim() ||
      this.searchStar.trim();

    if (!hasSearchInput) {
      this.loadAllMovies(resetPage);
      return;
    }

    this.currentMode = 'search';
    this.selectedGenreId = null;
    this.selectedGenreName = null;
    this.selectedTitleChar = null;
    this.hasRequestedResults = true;
    this.loading = true;
    this.error = '';

    if (resetPage) {
      this.currentPage = 0;
    }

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
            this.saveCurrentSearchState();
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

  clearSearch(): void {
    this.searchTitle = '';
    this.searchYear = null;
    this.searchDirector = '';
    this.searchStar = '';
    this.sortBy = 'title';
    this.sortDirection = 'asc';
    this.currentPage = 0;

    this.currentMode = 'search';
    this.selectedGenreId = null;
    this.selectedGenreName = null;
    this.selectedTitleChar = null;
    this.showBrowseGenres = false;
    this.showBrowseTitles = false;

    this.error = '';
    this.saveCurrentSearchState();
    this.loadAllMovies();
  }

  loadGenres(): void {
    this.movieService.getGenres().subscribe({
      next: (genres: GenreResponse[]) => {
        this.zone.run(() => {
          this.genres = genres ?? [];
          this.error = '';
          this.cdr.detectChanges();
        });
      },
      error: () => {
        this.zone.run(() => {
          this.error = 'Failed to load genres';
          this.cdr.detectChanges();
        });
      },
    });
  }

  toggleBrowseGenres(): void {
    this.showBrowseGenres = !this.showBrowseGenres;

    if (this.showBrowseGenres) {
      this.showBrowseTitles = false;
    }
  }

  toggleBrowseTitles(): void {
    this.showBrowseTitles = !this.showBrowseTitles;

    if (this.showBrowseTitles) {
      this.showBrowseGenres = false;
    }
  }

  browseByGenre(genreId: number, resetPage = true): void {
    if (this.loading) return;

    this.currentMode = 'genre';
    this.selectedGenreId = genreId;
    this.selectedTitleChar = null;

    const matchedGenre = this.genres.find((genre) => Number(genre.id) === Number(genreId));
    this.selectedGenreName = matchedGenre?.name ?? null;

    this.hasRequestedResults = true;
    this.loading = true;
    this.error = '';

    if (resetPage) {
      this.currentPage = 0;
    }

    this.movieService
      .getMoviesByGenre(genreId, this.sortBy, this.sortDirection, this.currentPage, this.pageSize)
      .subscribe({
        next: (response: PagedResponse<MovieResponse>) => {
          this.zone.run(() => {
            this.movies = response?.content ?? [];
            this.totalElements = response?.totalElements ?? 0;
            this.totalPages = response?.totalPages ?? 0;
            this.loading = false;
            this.saveCurrentSearchState();
            this.showBrowseGenres = false;
            this.cdr.detectChanges();
          });
        },
        error: () => {
          this.zone.run(() => {
            this.error = 'Failed to load movies by genre';
            this.movies = [];
            this.totalElements = 0;
            this.totalPages = 0;
            this.loading = false;
            this.cdr.detectChanges();
          });
        },
      });
  }

  browseByTitleChar(char: string, resetPage = true): void {
    if (this.loading) return;

    this.currentMode = 'title';
    this.selectedTitleChar = char;
    this.selectedGenreId = null;

    this.hasRequestedResults = true;
    this.loading = true;
    this.error = '';

    if (resetPage) {
      this.currentPage = 0;
    }

    this.movieService
      .getMoviesByTitleChar(char, this.sortBy, this.sortDirection, this.currentPage, this.pageSize)
      .subscribe({
        next: (response: PagedResponse<MovieResponse>) => {
          this.zone.run(() => {
            this.movies = response?.content ?? [];
            this.totalElements = response?.totalElements ?? 0;
            this.totalPages = response?.totalPages ?? 0;
            this.loading = false;
            this.saveCurrentSearchState();
            this.showBrowseTitles = false;
            this.cdr.detectChanges();
          });
        },
        error: () => {
          this.zone.run(() => {
            this.error = 'Failed to load movies by title character';
            this.movies = [];
            this.totalElements = 0;
            this.totalPages = 0;
            this.loading = false;
            this.cdr.detectChanges();
          });
        },
      });
  }

  onSortChange(): void {
    this.currentPage = 0;
    this.reloadCurrentMode();
  }

  onPageSizeChange(): void {
    this.currentPage = 0;
    this.reloadCurrentMode();
  }

  nextPage(): void {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.reloadCurrentMode();
    }
  }

  prevPage(): void {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.reloadCurrentMode();
    }
  }

  isNextDisabled(): boolean {
    return this.loading || this.currentPage >= this.totalPages - 1;
  }

  isPrevDisabled(): boolean {
    return this.loading || this.currentPage <= 0;
  }

  getGenreNames(genres: { id: number | string; name: string }[]): string {
    return (genres ?? []).map((genre) => genre.name).join(', ');
  }

  getStarNames(stars: { id: string; name: string }[]): string {
    return (stars ?? []).map((star) => star.name).join(', ');
  }

  addToCart(movie: MovieResponse): void {
    if (this.addingToCart) return;

    this.addingToCart = true;
    this.error = '';

    this.cartService
      .addToCart(movie.id, 1)
      .pipe(
        finalize(() => {
          this.addingToCart = false;
          this.cdr.detectChanges();
        }),
      )
      .subscribe({
        next: () => {
          alert('Added to cart');
        },
        error: (error) => {
          console.error(error);
          this.error = error?.message ?? 'Failed to add to cart';
          alert(this.error);
        },
      });
  }

  logout(): void {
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

  getResultsHeading(): string {
    if (this.currentMode === 'genre') {
      return this.selectedGenreName
        ? `Browse Results for Genre: ${this.selectedGenreName}`
        : 'Browse Results by Genre';
    }

    if (this.currentMode === 'title') {
      return this.selectedTitleChar
        ? `Browse Results for Titles Starting With "${this.selectedTitleChar}"`
        : 'Browse Results by Title Character';
    }

    const hasSearchInput =
      this.searchTitle.trim() ||
      this.searchYear !== null ||
      this.searchDirector.trim() ||
      this.searchStar.trim();

    return hasSearchInput ? 'Search Results' : 'All Movies';
  }

  private reloadCurrentMode(): void {
    if (!this.hasRequestedResults) return;

    if (this.currentMode === 'genre' && this.selectedGenreId !== null) {
      this.browseByGenre(this.selectedGenreId, false);
      return;
    }

    if (this.currentMode === 'title' && this.selectedTitleChar) {
      this.browseByTitleChar(this.selectedTitleChar, false);
      return;
    }

    this.search(false);
  }

  private buildTitleCharacters(): void {
    const digits = Array.from({ length: 10 }, (_, index) => String(index));
    const letters = Array.from({ length: 26 }, (_, index) => String.fromCharCode(65 + index));

    this.titleCharacters = [...digits, ...letters];
  }
  private saveCurrentSearchState(): void {
    this.movieSearchStateService.saveState({
      title: this.searchTitle,
      year: this.searchYear,
      director: this.searchDirector,
      star: this.searchStar,

      sortBy: this.sortBy,
      sortDirection: this.sortDirection,
      page: this.currentPage,
      pageSize: this.pageSize,

      movies: this.movies,
      totalElements: this.totalElements,
      totalPages: this.totalPages,
      hasRequestedResults: this.hasRequestedResults,

      mode: this.currentMode,
      selectedGenreId: this.selectedGenreId,
      selectedGenreName: this.selectedGenreName,
      selectedTitleChar: this.selectedTitleChar,
    });
  }
}

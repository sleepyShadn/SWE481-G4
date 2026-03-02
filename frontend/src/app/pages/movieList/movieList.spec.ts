import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of, throwError } from 'rxjs';
import { provideRouter, Router } from '@angular/router';

import { MovieListComponent } from './movieList';
import { MovieService, PagedResponse, MovieResponse } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';
import { AuthService } from '../../services/auth.service';

describe('MovieListComponent (high coverage, aligned)', () => {
  let component: MovieListComponent;
  let fixture: ComponentFixture<MovieListComponent>;

  let movieServiceMock: {
    searchMovies: ReturnType<typeof vi.fn>;
    getGenres: ReturnType<typeof vi.fn>;
    getMoviesByGenre: ReturnType<typeof vi.fn>;
    getMoviesByTitleChar: ReturnType<typeof vi.fn>;
  };

  let cartServiceMock: {
    addToCart: ReturnType<typeof vi.fn>;
  };

  let authServiceMock: {
    logout: ReturnType<typeof vi.fn>;
  };

  const movie = (partial: Partial<MovieResponse> = {}): MovieResponse =>
    ({
      id: partial.id ?? 'm1',
      title: partial.title ?? 'Movie 1',
      year: partial.year ?? 2020,
      director: partial.director ?? 'Dir',
      rating: partial.rating ?? 7.5,
      genres: partial.genres ?? [],
      stars: partial.stars ?? [],
    }) as MovieResponse;

  const paged = (
    content: Partial<MovieResponse>[] = [],
    totalElements = content.length,
    totalPages = 1,
  ): PagedResponse<MovieResponse> =>
    ({
      content: content.map((m) => movie(m)),
      totalElements,
      totalPages,
    }) as PagedResponse<MovieResponse>;

  beforeEach(async () => {
    movieServiceMock = {
      searchMovies: vi.fn(),
      getGenres: vi.fn(),
      getMoviesByGenre: vi.fn(),
      getMoviesByTitleChar: vi.fn(),
    };

    cartServiceMock = {
      addToCart: vi.fn(),
    };

    authServiceMock = {
      logout: vi.fn(),
    };

    movieServiceMock.getGenres.mockReturnValue(of([]));

    await TestBed.configureTestingModule({
      imports: [MovieListComponent],
      providers: [
        provideRouter([]),
        { provide: MovieService, useValue: movieServiceMock },
        { provide: CartService, useValue: cartServiceMock },
        { provide: AuthService, useValue: authServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MovieListComponent);
    component = fixture.componentInstance;

    fixture.detectChanges();
  });

  // ---------- INIT ----------
  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should build titleCharacters as 0-9 then A-Z (component behavior)', () => {
    expect(component.titleCharacters.length).toBe(36);
    expect(component.titleCharacters[0]).toBe('0');
    expect(component.titleCharacters[9]).toBe('9');
    expect(component.titleCharacters[10]).toBe('A');
    expect(component.titleCharacters[35]).toBe('Z');
  });

  it('ngOnInit should load genres (but should NOT auto-search)', () => {
    expect(movieServiceMock.getGenres).toHaveBeenCalledTimes(1);
    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
  });

  // ---------- SEARCH ----------
  it('search() should call MovieService.searchMovies with mapped params (empty -> undefined)', () => {
    component.searchTitle = '';
    component.searchYear = null;
    component.searchDirector = '';
    component.searchStar = '';
    component.sortBy = 'title';
    component.sortDirection = 'asc';
    component.currentPage = 2;
    component.pageSize = 25;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));

    component.search(true);

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      undefined,
      undefined,
      undefined,
      'title',
      'asc',
      0,
      25,
    );
  });

  it('search() should use updated sort field and direction', () => {
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.pageSize = 10;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));

    component.search(true);

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      undefined,
      undefined,
      undefined,
      'rating',
      'desc',
      0,
      10,
    );
  });

  it('search() should use updated page size', () => {
    component.pageSize = 50;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));

    component.search(true);

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      undefined,
      undefined,
      undefined,
      'title',
      'asc',
      0,
      50,
    );
  });

  it('search() should NOT run if loading=true', () => {
    component.loading = true;
    component.search();
    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
  });

  it('search() success should update movies + totals and stop loading', () => {
    const res = paged([{ id: '1', title: 'M1' }], 1, 1);
    movieServiceMock.searchMovies.mockReturnValue(of(res));

    component.search(true);

    expect(component.loading).toBe(false);
    expect(component.error).toBe('');
    expect(component.movies.length).toBe(1);
    expect(component.movies[0].genres).toEqual([]);
    expect(component.movies[0].stars).toEqual([]);
    expect(component.totalElements).toBe(1);
    expect(component.totalPages).toBe(1);
  });

  it('search() error should set error message and reset results', () => {
    component.movies = [movie({ id: 'old', title: 'Old' })];
    component.totalElements = 99;
    component.totalPages = 9;

    movieServiceMock.searchMovies.mockReturnValue(throwError(() => new Error('boom')));

    component.search(true);

    expect(component.loading).toBe(false);
    expect(component.error).toBe('Failed to load movies');
    expect(component.movies).toEqual([]);
    expect(component.totalElements).toBe(0);
    expect(component.totalPages).toBe(0);
  });

  // ---------- CLEAR ----------
  it('clearSearch() should reset fields and trigger search(resetPage=true)', () => {
    component.searchTitle = 'x';
    component.searchYear = 2020;
    component.searchDirector = 'd';
    component.searchStar = 's';
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 3;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));
    movieServiceMock.searchMovies.mockClear();

    component.clearSearch();

    expect(component.searchTitle).toBe('');
    expect(component.searchYear).toBe(null);
    expect(component.searchDirector).toBe('');
    expect(component.searchStar).toBe('');
    expect(component.sortBy).toBe('title');
    expect(component.sortDirection).toBe('asc');
    expect(component.currentPage).toBe(0);

    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  // ---------- TOGGLES ----------
  it('toggleBrowseGenres() should toggle and close titles', () => {
    component.showBrowseTitles = true;
    component.showBrowseGenres = false;

    component.toggleBrowseGenres();

    expect(component.showBrowseGenres).toBe(true);
    expect(component.showBrowseTitles).toBe(false);
  });

  it('toggleBrowseTitles() should toggle and close genres', () => {
    component.showBrowseGenres = true;
    component.showBrowseTitles = false;

    component.toggleBrowseTitles();

    expect(component.showBrowseTitles).toBe(true);
    expect(component.showBrowseGenres).toBe(false);
  });

  // ---------- BROWSE GENRE ----------
  it('browseByGenre() success should update results, totals, stop loading, close panel', () => {
    component.showBrowseGenres = true;
    movieServiceMock.getMoviesByGenre.mockReturnValue(of(paged([{ id: '1', title: 'M1' }], 1, 1)));

    component.browseByGenre(5);

    expect(movieServiceMock.getMoviesByGenre).toHaveBeenCalledWith(5, 0, component.pageSize);
    expect(component.movies.length).toBe(1);
    expect(component.loading).toBe(false);
    expect(component.showBrowseGenres).toBe(false);
    expect(component.error).toBe('');
  });

  it('browseByGenre() error should set proper message and stop loading', () => {
    movieServiceMock.getMoviesByGenre.mockReturnValue(throwError(() => new Error('fail')));

    component.browseByGenre(7);

    expect(component.error).toBe('Failed to load movies by genre');
    expect(component.loading).toBe(false);
  });

  it('browseByGenre() should NOT run if loading=true', () => {
    component.loading = true;
    component.browseByGenre(1);
    expect(movieServiceMock.getMoviesByGenre).not.toHaveBeenCalled();
  });

  // ---------- BROWSE TITLE CHAR ----------
  it('browseByTitleChar() success should update results, totals, stop loading, close panel', () => {
    component.showBrowseTitles = true;
    movieServiceMock.getMoviesByTitleChar.mockReturnValue(
      of(paged([{ id: '2', title: 'A Movie' }], 1, 1)),
    );

    component.browseByTitleChar('A');

    expect(movieServiceMock.getMoviesByTitleChar).toHaveBeenCalledWith('A', 0, component.pageSize);
    expect(component.movies.length).toBe(1);
    expect(component.loading).toBe(false);
    expect(component.showBrowseTitles).toBe(false);
    expect(component.error).toBe('');
  });

  it('browseByTitleChar() error should set proper message and stop loading', () => {
    movieServiceMock.getMoviesByTitleChar.mockReturnValue(throwError(() => new Error('fail')));

    component.browseByTitleChar('B');

    expect(component.error).toBe('Failed to load movies by title character');
    expect(component.loading).toBe(false);
  });

  it('browseByTitleChar() should NOT run if loading=true', () => {
    component.loading = true;
    component.browseByTitleChar('C');
    expect(movieServiceMock.getMoviesByTitleChar).not.toHaveBeenCalled();
  });

  // ---------- SORT / PAGE SIZE ----------
  it('onSortChange() should reset to page 0 and trigger search()', () => {
    component.currentPage = 5;
    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));
    movieServiceMock.searchMovies.mockClear();

    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  it('onSortChange() should search using selected sort values', () => {
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 3;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));
    movieServiceMock.searchMovies.mockClear();

    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      undefined,
      undefined,
      undefined,
      'rating',
      'desc',
      0,
      10,
    );
  });

  it('onPageSizeChange() should reset to page 0 and trigger search()', () => {
    component.currentPage = 2;
    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));
    movieServiceMock.searchMovies.mockClear();

    component.onPageSizeChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  it('onPageSizeChange() should search using selected page size', () => {
    component.pageSize = 100;
    component.currentPage = 4;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 0)));
    movieServiceMock.searchMovies.mockClear();

    component.onPageSizeChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      undefined,
      undefined,
      undefined,
      'title',
      'asc',
      0,
      100,
    );
  });

  // ---------- PAGINATION ----------
  it('nextPage() should call search() but end with currentPage=0 (because search resets page by default)', () => {
    component.totalPages = 3;
    component.currentPage = 0;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 3)));
    movieServiceMock.searchMovies.mockClear();

    component.nextPage();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  it('prevPage() should call search() but end with currentPage=0 (because search resets page by default)', () => {
    component.totalPages = 3;
    component.currentPage = 2;

    movieServiceMock.searchMovies.mockReturnValue(of(paged([], 0, 3)));
    movieServiceMock.searchMovies.mockClear();

    component.prevPage();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  // ---------- HELPERS ----------
  it('getPageInfo() should return "No results" when movies empty', () => {
    component.movies = [];
    expect(component.getPageInfo()).toBe('No results');
  });

  it('getPageInfo() should return correct range text when results exist', () => {
    component.movies = [movie({ id: '1' })];
    component.currentPage = 0;
    component.pageSize = 10;
    component.totalElements = 17;

    expect(component.getPageInfo()).toBe('Showing 1-10 of 17');
  });

  it('isNextDisabled() should be true when loading', () => {
    component.loading = true;
    component.totalPages = 10;
    component.currentPage = 0;
    expect(component.isNextDisabled()).toBe(true);
  });

  it('isPrevDisabled() should be true when currentPage=0', () => {
    component.loading = false;
    component.currentPage = 0;
    expect(component.isPrevDisabled()).toBe(true);
  });

  // ---------- ADD TO CART ----------
  it('addToCart() success should call service and alert', () => {
    const alertSpy = vi.spyOn(window, 'alert').mockImplementation(() => undefined);
    cartServiceMock.addToCart.mockReturnValue(of([]));

    component.addToCart(movie({ id: '1', title: 'Test Movie' }));

    expect(cartServiceMock.addToCart).toHaveBeenCalledWith('1', 1);
    expect(alertSpy).toHaveBeenCalled();

    alertSpy.mockRestore();
  });

  it('addToCart() error should set error message', () => {
    cartServiceMock.addToCart.mockReturnValue(throwError(() => new Error('Network error')));

    component.addToCart(movie({ id: '1', title: 'Test Movie' }));

    expect(component.error).toContain('Could not add to cart:');
  });

  // ---------- LOGOUT ----------
  it('logout() success should call auth service and navigate to /login', async () => {
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    authServiceMock.logout.mockReturnValue(of(void 0));

    component.logout();

    expect(authServiceMock.logout).toHaveBeenCalledTimes(1);
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });

  it('logout() error should set error message', () => {
    authServiceMock.logout.mockReturnValue(throwError(() => new Error('logout failed')));

    component.logout();

    expect(authServiceMock.logout).toHaveBeenCalledTimes(1);
    expect(component.error).toBe('Logout failed');
  });
});

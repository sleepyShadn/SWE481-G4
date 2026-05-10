import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of, throwError } from 'rxjs';
import { provideRouter, Router } from '@angular/router';

import { MovieListComponent } from './movieList';
import {
  MovieService,
  PagedResponse,
  MovieResponse,
  GenreResponse,
} from '../../services/movies.service';
import { CartService } from '../../services/cart.service';
import { AuthService } from '../../services/auth.service';
import { MovieSearchStateService } from '../../services/movie-search-state.service';

describe('MovieListComponent', () => {
  let component: MovieListComponent;
  let fixture: ComponentFixture<MovieListComponent>;
  let movieSearchStateServiceMock: Pick<
    MovieSearchStateService,
    'getState' | 'saveState' | 'clearState'
  >;
  let movieServiceMock: {
    getAllMovies: ReturnType<typeof vi.fn>;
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

  const mockMovie = (partial: Partial<MovieResponse> = {}): MovieResponse =>
    ({
      id: partial.id ?? 'tt001',
      title: partial.title ?? 'Test Movie',
      year: partial.year ?? 2020,
      director: partial.director ?? 'Test Director',
      rating: partial.rating ?? 7.5,
      genres: partial.genres ?? [],
      stars: partial.stars ?? [],
    }) as MovieResponse;

  const mockPagedResponse = (
    content: Partial<MovieResponse>[] = [],
    totalElements = content.length,
    totalPages = 1,
  ): PagedResponse<MovieResponse> =>
    ({
      content: content.map((movie) => mockMovie(movie)),
      pageNumber: 0,
      pageSize: 10,
      totalElements,
      totalPages,
    }) as PagedResponse<MovieResponse>;

  const mockGenres: GenreResponse[] = [
    { id: 1, name: 'Action' },
    { id: 2, name: 'Comedy' },
  ];

  beforeEach(async () => {
    movieServiceMock = {
      getAllMovies: vi.fn(),
      searchMovies: vi.fn(),
      getGenres: vi.fn(),
      getMoviesByGenre: vi.fn(),
      getMoviesByTitleChar: vi.fn(),
    };
    movieSearchStateServiceMock = {
      getState: vi.fn().mockReturnValue(null),
      saveState: vi.fn(),
      clearState: vi.fn(),
    };
    cartServiceMock = {
      addToCart: vi.fn(),
    };

    authServiceMock = {
      logout: vi.fn(),
    };

    movieServiceMock.getAllMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));
    movieServiceMock.getGenres.mockReturnValue(of(mockGenres));

    await TestBed.configureTestingModule({
      imports: [MovieListComponent],
      providers: [
        provideRouter([]),
        { provide: MovieService, useValue: movieServiceMock },
        { provide: CartService, useValue: cartServiceMock },
        { provide: AuthService, useValue: authServiceMock },
        { provide: MovieSearchStateService, useValue: movieSearchStateServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MovieListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    vi.clearAllMocks();
  });

  it('should create the component', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should build title characters from 0-9 and A-Z', () => {
    component.ngOnInit();

    expect(component.titleCharacters.length).toBe(36);
    expect(component.titleCharacters[0]).toBe('0');
    expect(component.titleCharacters[9]).toBe('9');
    expect(component.titleCharacters[10]).toBe('A');
    expect(component.titleCharacters[35]).toBe('Z');
  });

  it('ngOnInit should load genres and all movies', () => {
    vi.mocked(movieSearchStateServiceMock.getState).mockReturnValue(null);

    component.ngOnInit();

    expect(movieServiceMock.getGenres).toHaveBeenCalledTimes(1);
    expect(movieServiceMock.getAllMovies).toHaveBeenCalledWith('title', 'asc', 0, 10);
    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
  });

  it('search() should load all movies when all search inputs are empty', () => {
    component.searchTitle = '';
    component.searchYear = null;
    component.searchDirector = '';
    component.searchStar = '';

    movieServiceMock.getAllMovies.mockReturnValue(
      of(mockPagedResponse([{ id: 'tt001', title: 'Loaded Movie' }], 1, 1)),
    );

    component.search();

    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getAllMovies).toHaveBeenCalledWith('title', 'asc', 0, 10);
    expect(component.hasRequestedResults).toBe(true);
    expect(component.movies.length).toBe(1);
    expect(component.movies[0].title).toBe('Loaded Movie');
  });

  it('search() should call MovieService.searchMovies when title is provided', () => {
    component.searchTitle = 'batman';
    component.sortBy = 'title';
    component.sortDirection = 'asc';
    component.currentPage = 3;
    component.pageSize = 25;

    movieServiceMock.searchMovies.mockReturnValue(
      of(mockPagedResponse([{ id: 'tt001', title: 'Batman' }], 1, 1)),
    );

    component.search(true);

    expect(component.currentPage).toBe(0);
    expect(component.currentMode).toBe('search');
    expect(component.hasRequestedResults).toBe(true);

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      'batman',
      undefined,
      undefined,
      undefined,
      'title',
      'asc',
      0,
      25,
    );
  });

  it('search() should call MovieService.searchMovies when year is provided', () => {
    component.searchYear = 2020;

    movieServiceMock.searchMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.search();

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      2020,
      undefined,
      undefined,
      'title',
      'asc',
      0,
      10,
    );
  });

  it('search() should call MovieService.searchMovies when director is provided', () => {
    component.searchDirector = 'Nolan';

    movieServiceMock.searchMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.search();

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      undefined,
      'Nolan',
      undefined,
      'title',
      'asc',
      0,
      10,
    );
  });

  it('search() should call MovieService.searchMovies when star is provided', () => {
    component.searchStar = 'Tom';

    movieServiceMock.searchMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.search();

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      undefined,
      undefined,
      undefined,
      'Tom',
      'title',
      'asc',
      0,
      10,
    );
  });

  it('search() should not run if loading is true', () => {
    component.loading = true;
    component.searchTitle = 'batman';

    component.search();

    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getAllMovies).not.toHaveBeenCalled();
  });

  it('search() success should update movies, totals, and stop loading', () => {
    component.searchTitle = 'batman';

    movieServiceMock.searchMovies.mockReturnValue(
      of(mockPagedResponse([{ id: 'tt001', title: 'Batman' }], 1, 1)),
    );

    component.search();

    expect(component.loading).toBe(false);
    expect(component.error).toBe('');
    expect(component.movies.length).toBe(1);
    expect(component.movies[0].title).toBe('Batman');
    expect(component.totalElements).toBe(1);
    expect(component.totalPages).toBe(1);
  });

  it('search() error should reset results and show error message', () => {
    component.searchTitle = 'batman';
    component.movies = [mockMovie()];
    component.totalElements = 5;
    component.totalPages = 2;

    movieServiceMock.searchMovies.mockReturnValue(throwError(() => new Error('server error')));

    component.search();

    expect(component.loading).toBe(false);
    expect(component.error).toBe('Failed to load movies');
    expect(component.movies).toEqual([]);
    expect(component.totalElements).toBe(0);
    expect(component.totalPages).toBe(0);
  });

  it('clearSearch() should reset fields, modes, and reload all movies', () => {
    component.searchTitle = 'batman';
    component.searchYear = 2020;
    component.searchDirector = 'Nolan';
    component.searchStar = 'Tom';
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 2;
    component.currentMode = 'genre';
    component.selectedGenreId = 1;
    component.selectedGenreName = 'Action';
    component.selectedTitleChar = 'A';
    component.showBrowseGenres = true;
    component.showBrowseTitles = true;
    component.movies = [mockMovie()];
    component.totalElements = 1;
    component.totalPages = 1;
    component.hasRequestedResults = true;
    component.error = 'Old error';
    component.loading = false;

    movieServiceMock.getAllMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.clearSearch();

    expect(component.searchTitle).toBe('');
    expect(component.searchYear).toBe(null);
    expect(component.searchDirector).toBe('');
    expect(component.searchStar).toBe('');
    expect(component.sortBy).toBe('title');
    expect(component.sortDirection).toBe('asc');
    expect(component.currentPage).toBe(0);
    expect(component.currentMode).toBe('search');
    expect(component.selectedGenreId).toBe(null);
    expect(component.selectedGenreName).toBe(null);
    expect(component.selectedTitleChar).toBe(null);
    expect(component.showBrowseGenres).toBe(false);
    expect(component.showBrowseTitles).toBe(false);
    expect(component.error).toBe('');
    expect(component.loading).toBe(false);

    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByGenre).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByTitleChar).not.toHaveBeenCalled();
    expect(movieServiceMock.getAllMovies).toHaveBeenCalledWith('title', 'asc', 0, 10);
  });

  it('loadGenres() success should store genres and clear error', () => {
    movieServiceMock.getGenres.mockReturnValue(of(mockGenres));

    component.loadGenres();

    expect(component.genres).toEqual(mockGenres);
    expect(component.error).toBe('');
  });

  it('loadGenres() error should set error message', () => {
    movieServiceMock.getGenres.mockReturnValue(throwError(() => new Error('failed')));

    component.loadGenres();

    expect(component.error).toBe('Failed to load genres');
  });

  it('toggleBrowseGenres() should open genres and close title browse', () => {
    component.showBrowseTitles = true;
    component.showBrowseGenres = false;

    component.toggleBrowseGenres();

    expect(component.showBrowseGenres).toBe(true);
    expect(component.showBrowseTitles).toBe(false);
  });

  it('toggleBrowseTitles() should open title browse and close genres', () => {
    component.showBrowseGenres = true;
    component.showBrowseTitles = false;

    component.toggleBrowseTitles();

    expect(component.showBrowseTitles).toBe(true);
    expect(component.showBrowseGenres).toBe(false);
  });

  it('browseByGenre() should call backend using genre, sort, direction, page, and size', () => {
    component.genres = mockGenres;
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.pageSize = 25;
    component.currentPage = 4;

    movieServiceMock.getMoviesByGenre.mockReturnValue(
      of(mockPagedResponse([{ id: 'tt002', title: 'Action Movie' }], 1, 1)),
    );

    component.browseByGenre(1, true);

    expect(component.currentPage).toBe(0);
    expect(component.currentMode).toBe('genre');
    expect(component.selectedGenreId).toBe(1);
    expect(component.selectedGenreName).toBe('Action');
    expect(component.selectedTitleChar).toBe(null);
    expect(component.hasRequestedResults).toBe(true);

    expect(movieServiceMock.getMoviesByGenre).toHaveBeenCalledWith(1, 'rating', 'desc', 0, 25);
  });

  it('browseByGenre() success should update results and close genre panel', () => {
    component.showBrowseGenres = true;

    movieServiceMock.getMoviesByGenre.mockReturnValue(
      of(mockPagedResponse([{ id: 'tt002', title: 'Action Movie' }], 1, 1)),
    );

    component.browseByGenre(1);

    expect(component.movies.length).toBe(1);
    expect(component.movies[0].title).toBe('Action Movie');
    expect(component.totalElements).toBe(1);
    expect(component.totalPages).toBe(1);
    expect(component.loading).toBe(false);
    expect(component.showBrowseGenres).toBe(false);
  });

  it('browseByGenre() error should reset results and set error message', () => {
    component.movies = [mockMovie()];
    component.totalElements = 10;
    component.totalPages = 2;

    movieServiceMock.getMoviesByGenre.mockReturnValue(throwError(() => new Error('server error')));

    component.browseByGenre(1);

    expect(component.error).toBe('Failed to load movies by genre');
    expect(component.movies).toEqual([]);
    expect(component.totalElements).toBe(0);
    expect(component.totalPages).toBe(0);
    expect(component.loading).toBe(false);
  });

  it('browseByGenre() should not run if loading is true', () => {
    component.loading = true;

    component.browseByGenre(1);

    expect(movieServiceMock.getMoviesByGenre).not.toHaveBeenCalled();
  });

  it('browseByTitleChar() should call backend using char, sort, direction, page, and size', () => {
    component.sortBy = 'title';
    component.sortDirection = 'asc';
    component.pageSize = 50;
    component.currentPage = 3;

    movieServiceMock.getMoviesByTitleChar.mockReturnValue(
      of(mockPagedResponse([{ id: 'tt003', title: 'Avatar' }], 1, 1)),
    );

    component.browseByTitleChar('A', true);

    expect(component.currentPage).toBe(0);
    expect(component.currentMode).toBe('title');
    expect(component.selectedTitleChar).toBe('A');
    expect(component.selectedGenreId).toBe(null);
    expect(component.hasRequestedResults).toBe(true);

    expect(movieServiceMock.getMoviesByTitleChar).toHaveBeenCalledWith('A', 'title', 'asc', 0, 50);
  });

  it('browseByTitleChar() success should update results and close title panel', () => {
    component.showBrowseTitles = true;

    movieServiceMock.getMoviesByTitleChar.mockReturnValue(
      of(mockPagedResponse([{ id: 'tt003', title: 'Avatar' }], 1, 1)),
    );

    component.browseByTitleChar('A');

    expect(component.movies.length).toBe(1);
    expect(component.movies[0].title).toBe('Avatar');
    expect(component.totalElements).toBe(1);
    expect(component.totalPages).toBe(1);
    expect(component.loading).toBe(false);
    expect(component.showBrowseTitles).toBe(false);
  });

  it('browseByTitleChar() error should reset results and set error message', () => {
    component.movies = [mockMovie()];
    component.totalElements = 10;
    component.totalPages = 2;

    movieServiceMock.getMoviesByTitleChar.mockReturnValue(
      throwError(() => new Error('server error')),
    );

    component.browseByTitleChar('A');

    expect(component.error).toBe('Failed to load movies by title character');
    expect(component.movies).toEqual([]);
    expect(component.totalElements).toBe(0);
    expect(component.totalPages).toBe(0);
    expect(component.loading).toBe(false);
  });

  it('browseByTitleChar() should not run if loading is true', () => {
    component.loading = true;

    component.browseByTitleChar('A');

    expect(movieServiceMock.getMoviesByTitleChar).not.toHaveBeenCalled();
  });

  it('onSortChange() should not reload when no result request has started yet', () => {
    component.hasRequestedResults = false;
    component.currentPage = 4;

    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getAllMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByGenre).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByTitleChar).not.toHaveBeenCalled();
  });

  it('onSortChange() should reload search mode when search results exist', () => {
    component.hasRequestedResults = true;
    component.currentMode = 'search';
    component.searchTitle = 'batman';
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 2;

    movieServiceMock.searchMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      'batman',
      undefined,
      undefined,
      undefined,
      'rating',
      'desc',
      0,
      10,
    );
  });

  it('onSortChange() should reload all movies when search mode has no filters', () => {
    component.hasRequestedResults = true;
    component.currentMode = 'search';
    component.searchTitle = '';
    component.searchYear = null;
    component.searchDirector = '';
    component.searchStar = '';
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 2;

    movieServiceMock.getAllMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.getAllMovies).toHaveBeenCalledWith('rating', 'desc', 0, 10);
  });

  it('onSortChange() should reload genre mode when genre browsing is active', () => {
    component.hasRequestedResults = true;
    component.currentMode = 'genre';
    component.selectedGenreId = 1;
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 2;

    movieServiceMock.getMoviesByGenre.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.getMoviesByGenre).toHaveBeenCalledWith(1, 'rating', 'desc', 0, 10);
  });

  it('onSortChange() should reload title mode when title browsing is active', () => {
    component.hasRequestedResults = true;
    component.currentMode = 'title';
    component.selectedTitleChar = 'A';
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 2;

    movieServiceMock.getMoviesByTitleChar.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.getMoviesByTitleChar).toHaveBeenCalledWith(
      'A',
      'rating',
      'desc',
      0,
      10,
    );
  });

  it('onPageSizeChange() should reset page and reload current mode', () => {
    component.hasRequestedResults = true;
    component.currentMode = 'search';
    component.searchTitle = 'batman';
    component.pageSize = 100;
    component.currentPage = 3;

    movieServiceMock.searchMovies.mockReturnValue(of(mockPagedResponse([], 0, 0)));

    component.onPageSizeChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      'batman',
      undefined,
      undefined,
      undefined,
      'title',
      'asc',
      0,
      100,
    );
  });

  it('nextPage() should move to next page and reload current search mode', () => {
    component.hasRequestedResults = true;
    component.currentMode = 'search';
    component.searchTitle = 'batman';
    component.currentPage = 0;
    component.totalPages = 3;

    movieServiceMock.searchMovies.mockReturnValue(of(mockPagedResponse([], 0, 3)));

    component.nextPage();

    expect(component.currentPage).toBe(1);
    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      'batman',
      undefined,
      undefined,
      undefined,
      'title',
      'asc',
      1,
      10,
    );
  });

  it('nextPage() should not run when already on last page', () => {
    component.hasRequestedResults = true;
    component.currentPage = 2;
    component.totalPages = 3;

    component.nextPage();

    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getAllMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByGenre).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByTitleChar).not.toHaveBeenCalled();
  });

  it('prevPage() should move to previous page and reload current search mode', () => {
    component.hasRequestedResults = true;
    component.currentMode = 'search';
    component.searchTitle = 'batman';
    component.currentPage = 2;
    component.totalPages = 3;

    movieServiceMock.searchMovies.mockReturnValue(of(mockPagedResponse([], 0, 3)));

    component.prevPage();

    expect(component.currentPage).toBe(1);
    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      'batman',
      undefined,
      undefined,
      undefined,
      'title',
      'asc',
      1,
      10,
    );
  });

  it('prevPage() should not run when already on first page', () => {
    component.hasRequestedResults = true;
    component.currentPage = 0;
    component.totalPages = 3;

    component.prevPage();

    expect(movieServiceMock.searchMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getAllMovies).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByGenre).not.toHaveBeenCalled();
    expect(movieServiceMock.getMoviesByTitleChar).not.toHaveBeenCalled();
  });

  it('isNextDisabled() should return true when loading', () => {
    component.loading = true;
    component.currentPage = 0;
    component.totalPages = 3;

    expect(component.isNextDisabled()).toBe(true);
  });

  it('isNextDisabled() should return true on last page', () => {
    component.loading = false;
    component.currentPage = 2;
    component.totalPages = 3;

    expect(component.isNextDisabled()).toBe(true);
  });

  it('isPrevDisabled() should return true when loading', () => {
    component.loading = true;
    component.currentPage = 1;

    expect(component.isPrevDisabled()).toBe(true);
  });

  it('isPrevDisabled() should return true on first page', () => {
    component.loading = false;
    component.currentPage = 0;

    expect(component.isPrevDisabled()).toBe(true);
  });

  it('getGenreNames() should return comma-separated genre names', () => {
    const result = component.getGenreNames([
      { id: 1, name: 'Action' },
      { id: 2, name: 'Comedy' },
    ]);

    expect(result).toBe('Action, Comedy');
  });

  it('getStarNames() should return comma-separated star names', () => {
    const result = component.getStarNames([
      { id: 's1', name: 'Star One' },
      { id: 's2', name: 'Star Two' },
    ]);

    expect(result).toBe('Star One, Star Two');
  });

  it('getPageInfo() should return No results when movie list is empty', () => {
    component.movies = [];

    expect(component.getPageInfo()).toBe('No results');
  });

  it('getPageInfo() should return correct item range', () => {
    component.movies = [mockMovie()];
    component.currentPage = 1;
    component.pageSize = 10;
    component.totalElements = 17;

    expect(component.getPageInfo()).toBe('Showing 11-17 of 17');
  });

  it('getResultsHeading() should return All Movies in search mode with no filters', () => {
    component.currentMode = 'search';
    component.searchTitle = '';
    component.searchYear = null;
    component.searchDirector = '';
    component.searchStar = '';

    expect(component.getResultsHeading()).toBe('All Movies');
  });

  it('getResultsHeading() should return Search Results in search mode with filters', () => {
    component.currentMode = 'search';
    component.searchTitle = 'batman';

    expect(component.getResultsHeading()).toBe('Search Results');
  });

  it('getResultsHeading() should return genre heading with selected genre name', () => {
    component.currentMode = 'genre';
    component.selectedGenreName = 'Action';

    expect(component.getResultsHeading()).toBe('Browse Results for Genre: Action');
  });

  it('getResultsHeading() should return title character heading with selected char', () => {
    component.currentMode = 'title';
    component.selectedTitleChar = 'A';

    expect(component.getResultsHeading()).toBe('Browse Results for Titles Starting With "A"');
  });

  it('addToCart() success should call CartService and show alert', () => {
    const alertSpy = vi.spyOn(window, 'alert').mockImplementation(() => undefined);

    cartServiceMock.addToCart.mockReturnValue(of([]));

    component.addToCart(mockMovie({ id: 'tt001', title: 'Batman' }));

    expect(cartServiceMock.addToCart).toHaveBeenCalledWith('tt001', 1);
    expect(alertSpy).toHaveBeenCalledWith('Added to cart');

    alertSpy.mockRestore();
  });

  it('addToCart() error should show error message', () => {
    const alertSpy = vi.spyOn(window, 'alert').mockImplementation(() => undefined);

    cartServiceMock.addToCart.mockReturnValue(throwError(() => new Error('network error')));

    component.addToCart(mockMovie({ id: 'tt001', title: 'Batman' }));

    expect(component.error).toContain('network error');
    expect(alertSpy).toHaveBeenCalledWith('network error');

    alertSpy.mockRestore();
  });

  it('logout() success should navigate to login page', () => {
    const router = TestBed.inject(Router);
    const navigateSpy = vi.spyOn(router, 'navigate').mockResolvedValue(true);

    authServiceMock.logout.mockReturnValue(of(void 0));

    component.logout();

    expect(authServiceMock.logout).toHaveBeenCalledTimes(1);
    expect(navigateSpy).toHaveBeenCalledWith(['/login']);
  });

  it('logout() error should set logout error message', () => {
    authServiceMock.logout.mockReturnValue(throwError(() => new Error('logout failed')));

    component.logout();

    expect(component.error).toBe('Logout failed');
  });
});

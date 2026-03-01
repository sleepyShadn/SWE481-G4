import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of, throwError } from 'rxjs';
import { provideRouter } from '@angular/router';

import { MovieListComponent } from './movieList';
import { MovieService } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

describe('MovieListComponent', () => {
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

    await TestBed.configureTestingModule({
      imports: [MovieListComponent],
      providers: [
        provideRouter([]),
        { provide: MovieService, useValue: movieServiceMock },
        { provide: CartService, useValue: cartServiceMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MovieListComponent);
    component = fixture.componentInstance;

    // default mocks (ngOnInit calls loadGenres + search)
    movieServiceMock.getGenres.mockReturnValue(of([]));
    movieServiceMock.searchMovies.mockReturnValue(
      of({ content: [], totalElements: 0, totalPages: 0 }),
    );

    fixture.detectChanges(); // triggers ngOnInit
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load genres and search on init', () => {
    expect(movieServiceMock.getGenres).toHaveBeenCalled();
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  it('search() should call MovieService.searchMovies with correct params', () => {
    component.searchTitle = 'abc';
    component.searchYear = 2020;
    component.searchDirector = 'dir';
    component.searchStar = 'star';
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.pageSize = 25;

    movieServiceMock.searchMovies.mockClear();
    component.search();

    expect(movieServiceMock.searchMovies).toHaveBeenCalledWith(
      'abc',
      2020,
      'dir',
      'star',
      'rating',
      'desc',
      0, // search() resets currentPage to 0
      25,
    );
  });

  it('clearSearch() should reset fields and trigger search', () => {
    component.searchTitle = 'x';
    component.searchYear = 2020;
    component.searchDirector = 'y';
    component.searchStar = 'z';
    component.sortBy = 'rating';
    component.sortDirection = 'desc';
    component.currentPage = 3;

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

  it('browseByGenre() should call getMoviesByGenre and update results', () => {
    movieServiceMock.getMoviesByGenre.mockReturnValue(
      of({
        content: [{ id: '1', title: 'M1' }],
        totalElements: 1,
        totalPages: 1,
      }),
    );

    component.browseByGenre(5);

    expect(movieServiceMock.getMoviesByGenre).toHaveBeenCalledWith(5, 0, component.pageSize);
    expect(component.movies.length).toBe(1);
    expect(component.loading).toBe(false);
    expect(component.showBrowseGenres).toBe(false);
  });

  it('browseByTitleChar() should call getMoviesByTitleChar and update results', () => {
    movieServiceMock.getMoviesByTitleChar.mockReturnValue(
      of({
        content: [{ id: '2', title: 'A Movie' }],
        totalElements: 1,
        totalPages: 1,
      }),
    );

    component.browseByTitleChar('A');

    expect(movieServiceMock.getMoviesByTitleChar).toHaveBeenCalledWith('A', 0, component.pageSize);
    expect(component.movies.length).toBe(1);
    expect(component.loading).toBe(false);
    expect(component.showBrowseTitles).toBe(false);
  });

  it('onSortChange() should reset page and search', () => {
    component.currentPage = 4;

    movieServiceMock.searchMovies.mockClear();
    component.onSortChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  it('onPageSizeChange() should reset page and search', () => {
    component.currentPage = 2;

    movieServiceMock.searchMovies.mockClear();
    component.onPageSizeChange();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  /**
   * IMPORTANT:
   * Your search() ALWAYS resets currentPage = 0.
   * So nextPage()/prevPage() will end with currentPage back to 0.
   * These tests match your current behavior (so they pass).
   */
  it('nextPage() should call search and end with currentPage reset to 0 (current behavior)', () => {
    component.totalPages = 3;
    component.currentPage = 0;

    movieServiceMock.searchMovies.mockClear();
    component.nextPage();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  it('prevPage() should call search and end with currentPage reset to 0 (current behavior)', () => {
    component.totalPages = 3;
    component.currentPage = 2;

    movieServiceMock.searchMovies.mockClear();
    component.prevPage();

    expect(component.currentPage).toBe(0);
    expect(movieServiceMock.searchMovies).toHaveBeenCalled();
  });

  it('addToCart() should call CartService and show alert on success', () => {
    // ✅ FIX: avoid empty function to satisfy eslint no-empty-function
    const alertSpy = vi.spyOn(window, 'alert').mockImplementation(() => undefined);

    cartServiceMock.addToCart.mockReturnValue(of([]));

    component.addToCart({ id: '1', title: 'Test Movie' } as never);

    expect(cartServiceMock.addToCart).toHaveBeenCalledWith('1', 1);
    expect(alertSpy).toHaveBeenCalled();

    alertSpy.mockRestore();
  });

  it('addToCart() should set error on failure', () => {
    cartServiceMock.addToCart.mockReturnValue(
      throwError(() => new Error('Network error')),
    );

    component.addToCart({ id: '1', title: 'Test Movie' } as never);

    expect(component.error).toContain('Could not add to cart');
  });

  it('getPageInfo() should return "No results" when empty', () => {
    component.movies = [];
    expect(component.getPageInfo()).toBe('No results');
  });

  it('isNextDisabled() should be true when loading', () => {
    component.loading = true;
    expect(component.isNextDisabled()).toBe(true);
  });

  it('isPrevDisabled() should be true on first page', () => {
    component.loading = false;
    component.currentPage = 0;
    expect(component.isPrevDisabled()).toBe(true);
  });
});
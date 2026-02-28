import { TestBed, ComponentFixture } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of } from 'rxjs';
import { provideRouter } from '@angular/router';

import { MovieListComponent } from './movieList';
import { MovieService } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

describe('MovieListComponent', () => {
  let component: MovieListComponent;
  let fixture: ComponentFixture<MovieListComponent>;

  let movieServiceSpy: {
    searchMovies: ReturnType<typeof vi.fn>;
    getGenres: ReturnType<typeof vi.fn>;
    getMoviesByGenre: ReturnType<typeof vi.fn>;
    getMoviesByTitleChar: ReturnType<typeof vi.fn>;
  };

  let cartServiceSpy: {
    addToCart: ReturnType<typeof vi.fn>;
  };

  beforeEach(async () => {
    movieServiceSpy = {
      searchMovies: vi.fn(),
      getGenres: vi.fn(),
      getMoviesByGenre: vi.fn(),
      getMoviesByTitleChar: vi.fn(),
    };

    cartServiceSpy = {
      addToCart: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [MovieListComponent],
      providers: [
        provideRouter([]),
        { provide: MovieService, useValue: movieServiceSpy },
        { provide: CartService, useValue: cartServiceSpy },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(MovieListComponent);
    component = fixture.componentInstance;

    // Mock responses BEFORE detectChanges
    movieServiceSpy.searchMovies.mockReturnValue(
      of({ content: [], totalElements: 0, totalPages: 0 }),
    );

    movieServiceSpy.getGenres.mockReturnValue(of([]));

    fixture.detectChanges(); // triggers ngOnInit
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should call search on init', () => {
    expect(movieServiceSpy.searchMovies).toHaveBeenCalled();
  });

  it('should add movie to cart', () => {
    const mockMovie: { id: string; title: string } = {
      id: '1',
      title: 'Test Movie',
    };

    cartServiceSpy.addToCart.mockReturnValue(of([]));

    component.addToCart(mockMovie as never); // safe workaround without "any"

    expect(cartServiceSpy.addToCart).toHaveBeenCalledWith('1', 1);
  });
});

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

  const movieServiceSpy = {
    searchMovies: vi.fn(),
    getGenres: vi.fn(),
    getMoviesByGenre: vi.fn(),
    getMoviesByTitleChar: vi.fn(),
  };

  const cartServiceSpy = {
    addToCart: vi.fn(),
  };

  beforeEach(async () => {
    vi.clearAllMocks();


    movieServiceSpy.getGenres.mockReturnValue(of([]));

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
    fixture.detectChanges(); 
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should build title characters A-Z + 0-9', () => {
    // Expect length 36 (26 letters + 10 digits)
    expect(component.titleCharacters.length).toBe(36);

    // sanity checks
    expect(component.titleCharacters[0]).toBe('A');
    expect(component.titleCharacters[25]).toBe('Z');
    expect(component.titleCharacters[26]).toBe('0');
    expect(component.titleCharacters[35]).toBe('9');
  });

  it('ngOnInit should load genres (call MovieService.getGenres)', () => {
    expect(movieServiceSpy.getGenres).toHaveBeenCalledTimes(1);
  });

  it('should add movie to cart', () => {
    const mockMovie = { id: '1', title: 'Test Movie' };
    cartServiceSpy.addToCart.mockReturnValue(of([]));

    component.addToCart(mockMovie as never);

    expect(cartServiceSpy.addToCart).toHaveBeenCalledWith('1', 1);
  });
});
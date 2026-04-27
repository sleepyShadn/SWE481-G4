import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest';
import { of, throwError } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { provideRouter } from '@angular/router';

import { SingleMovie } from './single-movie';
import { MovieService, MovieDetails } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

describe('SingleMovie', () => {
  let component: SingleMovie;
  let fixture: ComponentFixture<SingleMovie>;

  let movieServiceMock: {
    getMovieById: ReturnType<typeof vi.fn>;
  };

  let cartServiceMock: {
    addToCart: ReturnType<typeof vi.fn>;
  };

  let locationMock: {
    back: ReturnType<typeof vi.fn>;
  };

  const mockMovie: MovieDetails = {
    id: 'tt001',
    title: 'Batman',
    year: 2008,
    director: 'Christopher Nolan',
    rating: 9.0,
    genres: [
      { id: 1, name: 'Action' },
      { id: 2, name: 'Drama' },
    ],
    stars: [
      { id: 'nm001', name: 'Christian Bale' },
      { id: 'nm002', name: 'Heath Ledger' },
    ],
  };

  beforeEach(async () => {
    vi.stubGlobal('alert', vi.fn());

    movieServiceMock = {
      getMovieById: vi.fn().mockReturnValue(of(mockMovie)),
    };

    cartServiceMock = {
      addToCart: vi.fn().mockReturnValue(of({})),
    };

    locationMock = {
      back: vi.fn(),
    };

    await TestBed.configureTestingModule({
      imports: [SingleMovie],
      providers: [
        provideRouter([
          { path: 'cart', component: SingleMovie },
          { path: 'movies', component: SingleMovie },
          { path: 'stars/:id', component: SingleMovie },
        ]),
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              paramMap: {
                get: () => 'tt001',
              },
            },
          },
        },
        { provide: MovieService, useValue: movieServiceMock },
        { provide: CartService, useValue: cartServiceMock },
        { provide: Location, useValue: locationMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SingleMovie);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  afterEach(() => {
    vi.unstubAllGlobals();
    vi.restoreAllMocks();
  });

  it('should create the component', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should load movie by id', () => {
    expect(movieServiceMock.getMovieById).toHaveBeenCalledWith('tt001');
    expect(component.movie).toEqual(mockMovie);
  });

  it('getGenreNames() should return comma-separated genre names', () => {
    expect(component.getGenreNames()).toBe('Action, Drama');
  });

  it('addToCart() success should call CartService and show alert', () => {
    component.addToCart(mockMovie);

    expect(cartServiceMock.addToCart).toHaveBeenCalledWith('tt001', 1);
    expect(window.alert).toHaveBeenCalled();
    expect(component.error).toBe('');
  });

  it('addToCart() error should set error message', () => {
    cartServiceMock.addToCart.mockReturnValue(throwError(() => new Error('network error')));

    component.addToCart(mockMovie);

    expect(component.error).toContain('network error');
  });

  it('goBack() should go back when browser history exists', () => {
    component.goBack();

    expect(locationMock.back).toHaveBeenCalled();
  });
});

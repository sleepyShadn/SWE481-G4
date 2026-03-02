import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of } from 'rxjs';
import { ActivatedRoute } from '@angular/router';

import { SingleMovie } from './single-movie';
import { MovieService } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

describe('SingleMovie', () => {
  let component: SingleMovie;
  let fixture: ComponentFixture<SingleMovie>;

  const movieServiceMock = {
    getMovieById: vi.fn(),
  };

  const cartServiceMock = {
    addToCart: vi.fn(),
  };

  const activatedRouteMock = {
    snapshot: {
      paramMap: {
        get: () => '1',
      },
    },
  };

  beforeEach(async () => {
    vi.clearAllMocks();

    movieServiceMock.getMovieById.mockReturnValue(
      of({
        id: '1',
        title: 'Test Movie',
        year: 2020,
        director: 'Test Director',
        genres: [
          { id: 1, name: 'Action' },
          { id: 2, name: 'Drama' },
        ],
        rating: 8,
        stars: [{ id: 's1', name: 'Star 1' }],
      }),
    );

    cartServiceMock.addToCart.mockReturnValue(of({}));

    await TestBed.configureTestingModule({
      imports: [SingleMovie],
      providers: [
        { provide: MovieService, useValue: movieServiceMock },
        { provide: CartService, useValue: cartServiceMock },
        { provide: ActivatedRoute, useValue: activatedRouteMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SingleMovie);
    component = fixture.componentInstance;
    fixture.detectChanges(); // triggers ngOnInit
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load movie on init', () => {
    expect(movieServiceMock.getMovieById).toHaveBeenCalledWith('1');
    expect(component.movie?.id).toBe('1');
    expect(component.movie?.title).toBe('Test Movie');
  });

  it('should return genre names as a comma-separated string', () => {
    expect(component.getGenreNames()).toBe('Action, Drama');
  });
});

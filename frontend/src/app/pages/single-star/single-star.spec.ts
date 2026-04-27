import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of, throwError } from 'rxjs';
import { ActivatedRoute, provideRouter, Router } from '@angular/router';
import { Location } from '@angular/common';

import { SingleStar } from './single-star';
import { MovieService, StarDetails } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

describe('SingleStar', () => {
  let component: SingleStar;
  let fixture: ComponentFixture<SingleStar>;
  let router: Router;
  let location: Location;

  const movieServiceMock = {
    getStarById: vi.fn(),
  };

  const cartServiceMock = {
    addToCart: vi.fn(),
  };

  const activatedRouteMock = {
    snapshot: {
      paramMap: {
        get: vi.fn(() => 's1'),
      },
    },
  };

  const mockStar: StarDetails = {
    id: 's1',
    name: 'Test Star',
    birthYear: 1990,
    movies: [
      { id: '1', title: 'Movie 1', year: 2020 },
      { id: '2', title: 'Movie 2', year: 2021 },
    ],
  };

  beforeEach(async () => {
    vi.clearAllMocks();

    movieServiceMock.getStarById.mockReturnValue(of(mockStar));
    cartServiceMock.addToCart.mockReturnValue(of({}));

    await TestBed.configureTestingModule({
      imports: [SingleStar],
      providers: [
        provideRouter([]),
        { provide: MovieService, useValue: movieServiceMock },
        { provide: CartService, useValue: cartServiceMock },
        { provide: ActivatedRoute, useValue: activatedRouteMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SingleStar);
    component = fixture.componentInstance;
    router = TestBed.inject(Router);
    location = TestBed.inject(Location);

    fixture.detectChanges();
  });

  it('should create the component', () => {
    expect(component).toBeTruthy();
  });

  it('ngOnInit should load star using the id from route params', () => {
    expect(activatedRouteMock.snapshot.paramMap.get).toHaveBeenCalledWith('id');
    expect(movieServiceMock.getStarById).toHaveBeenCalledWith('s1');

    expect(component.star?.id).toBe('s1');
    expect(component.star?.name).toBe('Test Star');
    expect(component.star?.birthYear).toBe(1990);
  });

  it('ngOnInit should store star details including movies', () => {
    expect(component.star?.name).toBe('Test Star');
    expect(component.star?.movies.length).toBe(2);
    expect(component.star?.movies[0].title).toBe('Movie 1');
    expect(component.star?.movies[1].title).toBe('Movie 2');
  });

  it('ngOnInit should handle star loading error without setting star', () => {
    const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => undefined);

    movieServiceMock.getStarById.mockReturnValueOnce(throwError(() => new Error('Star not found')));

    fixture = TestBed.createComponent(SingleStar);
    component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.star).toBeUndefined();
    expect(consoleSpy).toHaveBeenCalled();

    consoleSpy.mockRestore();
  });

  it('goBack should call Location.back when browser history exists', () => {
    const backSpy = vi.spyOn(location, 'back');
    const navigateSpy = vi.spyOn(router, 'navigate');

    vi.spyOn(window.history, 'length', 'get').mockReturnValue(2);

    component.goBack();

    expect(backSpy).toHaveBeenCalledTimes(1);
    expect(navigateSpy).not.toHaveBeenCalled();
  });

  it('goBack should navigate to movies page when there is no browser history', () => {
    const backSpy = vi.spyOn(location, 'back');
    const navigateSpy = vi.spyOn(router, 'navigate');

    vi.spyOn(window.history, 'length', 'get').mockReturnValue(1);

    component.goBack();

    expect(backSpy).not.toHaveBeenCalled();
    expect(navigateSpy).toHaveBeenCalledWith(['/movies']);
  });
});

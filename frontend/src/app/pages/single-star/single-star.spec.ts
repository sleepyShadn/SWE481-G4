import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of } from 'rxjs';
import { ActivatedRoute, Router } from '@angular/router';
import { Location } from '@angular/common';

import { SingleStar } from './single-star';
import { MovieService } from '../../services/movies.service';
import { CartService } from '../../services/cart.service';

describe('SingleStar', () => {
  let component: SingleStar;
  let fixture: ComponentFixture<SingleStar>;

  const movieServiceMock = {
    getStarById: vi.fn(),
  };

  const cartServiceMock = {
    addToCart: vi.fn(),
  };

  const locationMock = {
    back: vi.fn(),
  };

  const routerMock = {
    navigate: vi.fn(),
  };

  const activatedRouteMock = {
    snapshot: {
      paramMap: {
        get: () => 's1',
      },
    },
  };

  beforeEach(async () => {
    vi.clearAllMocks();

    movieServiceMock.getStarById.mockReturnValue(
      of({
        id: 's1',
        name: 'Test Star',
        birthYear: 1990,
        movies: [
          { id: '1', title: 'Movie 1', year: 2020 },
          { id: '2', title: 'Movie 2', year: 2021 },
        ],
      }),
    );

    cartServiceMock.addToCart.mockReturnValue(of({}));

    await TestBed.configureTestingModule({
      imports: [SingleStar],
      providers: [
        { provide: MovieService, useValue: movieServiceMock },
        { provide: CartService, useValue: cartServiceMock },
        { provide: ActivatedRoute, useValue: activatedRouteMock },
        { provide: Location, useValue: locationMock },
        { provide: Router, useValue: routerMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SingleStar);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load star on init', () => {
    expect(movieServiceMock.getStarById).toHaveBeenCalledWith('s1');
    expect(component.star?.id).toBe('s1');
  });

  it('should store star details including movies', () => {
    expect(component.star?.name).toBe('Test Star');
    expect(component.star?.movies.length).toBe(2);
  });

  // back button
  it('should call location.back when goBack is triggered', () => {
    component.goBack();
    expect(locationMock.back).toHaveBeenCalled();
  });

  // add to cart + navigate
  it('should add movie to cart and navigate to cart page', () => {
    component.addToCart('1', 'Movie 1');

    expect(cartServiceMock.addToCart).toHaveBeenCalledWith('1', 1);
    expect(routerMock.navigate).toHaveBeenCalledWith(['/cart']);
  });
});
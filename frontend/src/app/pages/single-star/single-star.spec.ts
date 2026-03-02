import { ComponentFixture, TestBed } from '@angular/core/testing';
import { describe, it, expect, beforeEach, vi } from 'vitest';
import { of } from 'rxjs';
import { ActivatedRoute } from '@angular/router';

import { SingleStar } from './single-star';
import { MovieService } from '../../services/movies.service';

describe('SingleStar', () => {
  let component: SingleStar;
  let fixture: ComponentFixture<SingleStar>;

  const movieServiceMock = {
    getStarById: vi.fn(),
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

    await TestBed.configureTestingModule({
      imports: [SingleStar],
      providers: [
        { provide: MovieService, useValue: movieServiceMock },
        { provide: ActivatedRoute, useValue: activatedRouteMock },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(SingleStar);
    component = fixture.componentInstance;
    fixture.detectChanges(); // triggers ngOnInit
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
});

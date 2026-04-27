import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { describe, it, expect, beforeEach, afterEach } from 'vitest';

import { MovieService } from './movies.service';
import { environment } from '../../environments/environment';

describe('MovieService', () => {
  let service: MovieService;
  let httpMock: HttpTestingController;
  const apiUrl = environment.apiBaseUrl;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [MovieService],
    });

    service = TestBed.inject(MovieService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  // ========================= SINGLE MOVIE =========================

  it('should call getMovieById using the correct endpoint', () => {
    service.getMovieById('123').subscribe((res) => {
      expect(res.id).toBe('123');
      expect(res.title).toBe('Test Movie');
    });

    const req = httpMock.expectOne(`${apiUrl}/movies/movies/123`);

    expect(req.request.method).toBe('GET');

    req.flush({
      id: '123',
      title: 'Test Movie',
      year: 2020,
      director: 'Test Director',
      genres: [{ id: 1, name: 'Action' }],
      rating: 8.5,
      stars: [{ id: 's1', name: 'Star 1' }],
    });
  });

  it('should normalize movie details when getMovieById receives rating object and duplicate data', () => {
    service.getMovieById('123').subscribe((res) => {
      expect(res.rating).toBe(8.5);

      expect(res.genres).toEqual([{ id: '1', name: 'Action' }]);

      expect(res.stars).toEqual([{ id: 's1', name: 'Star 1' }]);
    });

    const req = httpMock.expectOne(`${apiUrl}/movies/movies/123`);

    expect(req.request.method).toBe('GET');

    req.flush({
      id: '123',
      title: 'Test Movie',
      year: 2020,
      director: 'Test Director',
      rating: { rating: 8.5 },
      genres: [
        { id: 1, name: 'Action' },
        { id: 1, name: 'Action' },
      ],
      stars: [
        { id: 's1', name: 'Star 1' },
        { id: 's1', name: 'Star 1' },
      ],
    });
  });

  // ========================= SINGLE STAR =========================

  it('should call getStarById using the correct endpoint', () => {
    service.getStarById('s1').subscribe((res) => {
      expect(res.id).toBe('s1');
      expect(res.name).toBe('Test Star');
      expect(res.movies.length).toBe(2);
    });

    const req = httpMock.expectOne(`${apiUrl}/movies/stars/s1`);

    expect(req.request.method).toBe('GET');

    req.flush({
      id: 's1',
      name: 'Test Star',
      birthYear: 1990,
      movies: [
        { id: '1', title: 'Movie 1', year: 2020 },
        { id: '2', title: 'Movie 2', year: 2021 },
      ],
    });
  });

  // ========================= SEARCH =========================

  it('should call searchMovies with title, year, and default paging/sorting params', () => {
    service.searchMovies('batman', 2020).subscribe((res) => {
      expect(res.content).toEqual([]);
      expect(res.pageNumber).toBe(0);
      expect(res.pageSize).toBe(10);
    });

    const req = httpMock.expectOne((r) => r.url === `${apiUrl}/movies/search`);

    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('title')).toBe('batman');
    expect(req.request.params.get('year')).toBe('2020');
    expect(req.request.params.get('director')).toBeNull();
    expect(req.request.params.get('star')).toBeNull();

    expect(req.request.params.get('sortBy')).toBe('title');
    expect(req.request.params.get('sortDirection')).toBe('asc');
    expect(req.request.params.get('page')).toBe('0');
    expect(req.request.params.get('pageSize')).toBe('10');

    req.flush({
      content: [],
      pageNumber: 0,
      pageSize: 10,
      totalElements: 0,
      totalPages: 0,
    });
  });

  it('should call searchMovies with all search, paging, and sorting params', () => {
    service
      .searchMovies('batman', 2020, 'Nolan', 'Christian Bale', 'rating', 'desc', 2, 25)
      .subscribe((res) => {
        expect(res.content.length).toBe(1);
        expect(res.content[0].title).toBe('Batman Movie');
        expect(res.content[0].rating).toBe(9);
      });

    const req = httpMock.expectOne((r) => r.url === `${apiUrl}/movies/search`);

    expect(req.request.method).toBe('GET');

    expect(req.request.params.get('title')).toBe('batman');
    expect(req.request.params.get('year')).toBe('2020');
    expect(req.request.params.get('director')).toBe('Nolan');
    expect(req.request.params.get('star')).toBe('Christian Bale');

    expect(req.request.params.get('sortBy')).toBe('rating');
    expect(req.request.params.get('sortDirection')).toBe('desc');
    expect(req.request.params.get('page')).toBe('2');
    expect(req.request.params.get('pageSize')).toBe('25');

    req.flush({
      content: [
        {
          id: '1',
          title: 'Batman Movie',
          year: 2020,
          director: 'Nolan',
          rating: { rating: 9 },
          genres: ['Action'],
          stars: ['Christian Bale'],
        },
      ],
      pageNumber: 2,
      pageSize: 25,
      totalElements: 1,
      totalPages: 1,
    });
  });

  // ========================= GENRES =========================

  it('should call getGenres using the correct endpoint', () => {
    service.getGenres().subscribe((res) => {
      expect(res.length).toBe(2);
      expect(res[0].name).toBe('Action');
    });

    const req = httpMock.expectOne(`${apiUrl}/movies/genres`);

    expect(req.request.method).toBe('GET');

    req.flush([
      { id: 1, name: 'Action' },
      { id: 2, name: 'Drama' },
    ]);
  });

  // ========================= BROWSE BY GENRE =========================

  it('should call getMoviesByGenre with default paging and sorting params', () => {
    service.getMoviesByGenre(1).subscribe((res) => {
      expect(res.content).toEqual([]);
      expect(res.pageNumber).toBe(0);
      expect(res.pageSize).toBe(10);
    });

    const req = httpMock.expectOne((r) => r.url === `${apiUrl}/movies/by-genre/1`);

    expect(req.request.method).toBe('GET');

    expect(req.request.params.get('sortBy')).toBe('title');
    expect(req.request.params.get('sortDirection')).toBe('asc');
    expect(req.request.params.get('page')).toBe('0');
    expect(req.request.params.get('pageSize')).toBe('10');

    req.flush({
      content: [],
      pageNumber: 0,
      pageSize: 10,
      totalElements: 0,
      totalPages: 0,
    });
  });

  // ========================= BROWSE BY TITLE CHAR =========================

  it('should call getMoviesByTitleChar with default paging and sorting params', () => {
    service.getMoviesByTitleChar('A').subscribe((res) => {
      expect(res.content).toEqual([]);
      expect(res.pageNumber).toBe(0);
      expect(res.pageSize).toBe(10);
    });

    const req = httpMock.expectOne((r) => r.url === `${apiUrl}/movies/by-title-char/A`);

    expect(req.request.method).toBe('GET');

    expect(req.request.params.get('sortBy')).toBe('title');
    expect(req.request.params.get('sortDirection')).toBe('asc');
    expect(req.request.params.get('page')).toBe('0');
    expect(req.request.params.get('pageSize')).toBe('10');

    req.flush({
      content: [],
      pageNumber: 0,
      pageSize: 10,
      totalElements: 0,
      totalPages: 0,
    });
  });
});

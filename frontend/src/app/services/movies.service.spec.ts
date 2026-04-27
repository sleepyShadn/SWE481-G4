import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { describe, it, expect, beforeEach } from 'vitest';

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

  it('should call getMovieById', () => {
    service.getMovieById('123').subscribe();

    const req = httpMock.expectOne(`${apiUrl}/movies/movies/123`);
    expect(req.request.method).toBe('GET');
  });

  it('should call searchMovies with params', () => {
    service.searchMovies('batman', 2020).subscribe();

    const req = httpMock.expectOne((r) => r.url.includes('/movies/search'));

    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('title')).toBe('batman');
    expect(req.request.params.get('year')).toBe('2020');
  });

  it('should call getGenres', () => {
    service.getGenres().subscribe();

    const req = httpMock.expectOne(`${apiUrl}/movies/genres`);
    expect(req.request.method).toBe('GET');
  });

  it('should call getMoviesByGenre', () => {
    const mockResponse = {
      content: [],
      pageNumber: 0,
      pageSize: 10,
      totalElements: 0,
      totalPages: 0,
    };

    //make it take a string (genre name) instead of id FOR NOW ITS AN ID BUT LATER CHANGE TO NAME
    service.getMoviesByGenre(1).subscribe((res) => {
      expect(res.content).toEqual([]);
    });

    const req = httpMock.expectOne(
      `${apiUrl}/movies/by-genre/1?sortBy=title&sortDirection=asc&page=0&pageSize=10`,
    );

    expect(req.request.method).toBe('GET');

    req.flush(mockResponse);
  });

  it('should call getMoviesByTitleChar', () => {
    const mockResponse = {
      content: [],
      pageNumber: 0,
      pageSize: 10,
      totalElements: 0,
      totalPages: 0,
    };

    service.getMoviesByTitleChar('A').subscribe((res) => {
      expect(res.content).toEqual([]);
    });

    const req = httpMock.expectOne(
      `${apiUrl}/movies/by-title-char/A?sortBy=title&sortDirection=asc&page=0&pageSize=10`,
    );

    expect(req.request.method).toBe('GET');

    req.flush(mockResponse);
  });
});

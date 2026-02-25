import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export interface MovieDetails {
  id: string;
  title: string;
  year: number;
  director: string;
  genres: { id: string; name: string }[];
  rating: number;
  stars: { id: string; name: string }[];
}

export interface StarDetails {
  id: string;
  name: string;
  birthYear: number;
  movies: { id: string; title: string; year: number }[];
}

export interface GenreResponse {
  id: number;
  name: string;
}

export interface StarResponse {
  id: string;
  name: string;
}

export interface MovieResponse {
  id: string;
  title: string;
  year: number;
  director: string;
  rating?: number | null;
  genres: { id: string; name: string }[];
  stars: { id: string; name: string }[];
}

export interface PagedResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
}

@Injectable({ providedIn: 'root' })
export class MovieService {
  private readonly apiUrl = environment.apiBaseUrl;

  constructor(private readonly http: HttpClient) {}

  getMovieById(id: string): Observable<MovieDetails> {
    return this.http.get<MovieDetails>(`${this.apiUrl}/movies/movies/${id}`);
  }

  getStarById(id: string): Observable<StarDetails> {
    return this.http.get<StarDetails>(`${this.apiUrl}/movies/stars/${id}`);
  }

  searchMovies(
    title?: string,
    year?: number,
    director?: string,
    star?: string,
    sortBy = 'title',
    sortDirection = 'asc',
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();

    if (title) params = params.set('title', title);
    if (director) params = params.set('director', director);
    if (star) params = params.set('star', star);

    if (year !== undefined && year !== null) {
      params = params.set('year', year.toString());
    }

    params = params.set('sortBy', sortBy);
    params = params.set('sortDirection', sortDirection);
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http
      .get<PagedResponse<MovieResponse>>(`${this.apiUrl}/movies/search`, { params })
      .pipe(
        map((res) => ({
          ...res,
          content: res.content.map((m) => ({
            ...m,
            genres: m.genres ?? [],
            stars: m.stars ?? [],
            rating: m.rating ?? null,
          })),
        })),
      );
  }

  getGenres(): Observable<GenreResponse[]> {
    return this.http.get<GenreResponse[]>(`${this.apiUrl}/movies/genres`);
  }

  getMoviesByGenre(
    genreId: number,
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http
      .get<PagedResponse<MovieResponse>>(`${this.apiUrl}/movies/by-genre/${genreId}`, { params })
      .pipe(
        map((res) => ({
          ...res,
          content: res.content.map((m) => ({
            ...m,
            genres: m.genres ?? [],
            stars: m.stars ?? [],
            rating: m.rating ?? null,
          })),
        })),
      );
  }

  getMoviesByTitleChar(
    firstChar: string,
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http
      .get<
        PagedResponse<MovieResponse>
      >(`${this.apiUrl}/movies/by-title-char/${firstChar}`, { params })
      .pipe(
        map((res) => ({
          ...res,
          content: res.content.map((m) => ({
            ...m,
            genres: m.genres ?? [],
            stars: m.stars ?? [],
            rating: m.rating ?? null,
          })),
        })),
      );
  }
}

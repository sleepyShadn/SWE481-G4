import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { tap } from 'rxjs/operators';
import { HttpClient, HttpParams } from '@angular/common/http';
import { map } from 'rxjs/operators';
import { environment } from '../../environments/environment';

export interface MovieDetails {
  id: string;
  title: string;
  year: number;
  director: string;
  genres: { id: number | string; name: string }[];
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
  genres: { id: number | string; name: string }[];
  stars: { id: string; name: string }[];
}

export interface PagedResponse<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
}

interface GenreLike {
  id?: number | string;
  _id?: number | string;
  name?: string;
}

interface StarLike {
  id?: string;
  _id?: string;
  name?: string;
}

interface RatingLike {
  rating?: number;
}

interface MovieApiShape {
  genres?: unknown;
  stars?: unknown;
  rating?: unknown;
}

@Injectable({ providedIn: 'root' })
export class MovieService {
  private readonly apiUrl = environment.apiBaseUrl;
  private genresCache: GenreResponse[] | null = null;

  constructor(private readonly http: HttpClient) {}

  getMovieById(id: string): Observable<MovieDetails> {
    return this.http.get<MovieDetails & MovieApiShape>(`${this.apiUrl}/movies/movies/${id}`).pipe(
      map((m) => ({
        ...m,
        genres: this.normalizeGenres(m.genres),
        stars: this.normalizeStars(m.stars),
        rating: this.extractRatingNumber(m.rating) ?? 0,
      })),
    );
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
      .get<PagedResponse<MovieResponse & MovieApiShape>>(`${this.apiUrl}/movies/search`, { params })
      .pipe(
        map((res) => ({
          ...res,
          content: (res.content ?? []).map((m) => ({
            ...m,
            genres: this.normalizeGenres(m.genres),
            stars: this.normalizeStars(m.stars),
            rating: this.extractRatingNumber(m.rating),
          })),
        })),
      );
  }

  getGenres(): Observable<GenreResponse[]> {
    if (this.genresCache) {
      return of(this.genresCache);
    }

    return this.http
      .get<GenreResponse[]>(`${this.apiUrl}/movies/genres`, {
        withCredentials: true,
      })
      .pipe(
        tap((genres) => {
          this.genresCache = genres;
        }),
      );
  }

  getMoviesByGenre(
    genreId: number,
    sortBy = 'title',
    sortDirection = 'asc',
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('sortBy', sortBy);
    params = params.set('sortDirection', sortDirection);
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http
      .get<
        PagedResponse<MovieResponse & MovieApiShape>
      >(`${this.apiUrl}/movies/by-genre/${genreId}`, { params })
      .pipe(
        map((res) => ({
          ...res,
          content: (res.content ?? []).map((m) => ({
            ...m,
            genres: this.normalizeGenres(m.genres),
            stars: this.normalizeStars(m.stars),
            rating: this.extractRatingNumber(m.rating),
          })),
        })),
      );
  }

  getMoviesByTitleChar(
    firstChar: string,
    sortBy = 'title',
    sortDirection = 'asc',
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('sortBy', sortBy);
    params = params.set('sortDirection', sortDirection);
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http
      .get<
        PagedResponse<MovieResponse & MovieApiShape>
      >(`${this.apiUrl}/movies/by-title-char/${firstChar}`, { params })
      .pipe(
        map((res) => ({
          ...res,
          content: (res.content ?? []).map((m) => ({
            ...m,
            genres: this.normalizeGenres(m.genres),
            stars: this.normalizeStars(m.stars),
            rating: this.extractRatingNumber(m.rating),
          })),
        })),
      );
  }

  getAllMovies(
    sortBy = 'title',
    sortDirection = 'asc',
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    return this.searchMovies(
      undefined,
      undefined,
      undefined,
      undefined,
      sortBy,
      sortDirection,
      page,
      pageSize,
    );
  }

  private extractRatingNumber(r: unknown): number | null {
    if (typeof r === 'number') {
      return r;
    }

    if (this.isRatingLike(r) && typeof r.rating === 'number') {
      return r.rating;
    }

    return null;
  }

  private normalizeGenres(input: unknown): { id: number | string; name: string }[] {
    if (!Array.isArray(input)) {
      return [];
    }

    const normalized =
      input.length > 0 && typeof input[0] === 'string'
        ? input
            .filter((x): x is string => typeof x === 'string')
            .map((name) => ({
              id: name.trim(),
              name: name.trim(),
            }))
        : input
            .filter((g): g is GenreLike => this.isRecord(g))
            .map((g) => ({
              id: String(g.id ?? g._id ?? g.name ?? 'unknown').trim(),
              name: String(g.name ?? '').trim(),
            }));

    return normalized
      .filter((g) => g.name.length > 0)
      .filter(
        (g, index, arr) =>
          arr.findIndex(
            (x) => String(x.id) === String(g.id) && x.name.toLowerCase() === g.name.toLowerCase(),
          ) === index,
      );
  }

  private normalizeStars(input: unknown): { id: string; name: string }[] {
    if (!Array.isArray(input)) {
      return [];
    }

    const normalized =
      input.length > 0 && typeof input[0] === 'string'
        ? input
            .filter((x): x is string => typeof x === 'string')
            .map((name) => ({
              id: name.trim(),
              name: name.trim(),
            }))
        : input
            .filter((s): s is StarLike => this.isRecord(s))
            .map((s) => ({
              id: String(s.id ?? s._id ?? s.name ?? 'unknown').trim(),
              name: String(s.name ?? '').trim(),
            }));

    return normalized
      .filter((s) => s.name.length > 0)
      .filter(
        (s, index, arr) =>
          arr.findIndex(
            (x) => String(x.id) === String(s.id) && x.name.toLowerCase() === s.name.toLowerCase(),
          ) === index,
      );
  }

  private isRatingLike(value: unknown): value is RatingLike {
    return this.isRecord(value);
  }

  private isRecord(value: unknown): value is Record<string, unknown> {
    return typeof value === 'object' && value !== null;
  }
}

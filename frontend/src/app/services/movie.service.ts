import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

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
  genres: GenreResponse[];
  stars: StarResponse[];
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

  constructor(private http: HttpClient) {}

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

    return this.http.get<PagedResponse<MovieResponse>>(`${this.apiUrl}/api/movies/search`, {
      params,
    });
  }

  getGenres(): Observable<GenreResponse[]> {
    return this.http.get<GenreResponse[]>(`${this.apiUrl}/api/movies/genres`);
  }

  getMoviesByGenre(
    genreId: number,
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http.get<PagedResponse<MovieResponse>>(
      `${this.apiUrl}/api/movies/by-genre/${genreId}`,
      {
        params,
      },
    );
  }

  getTitleCharacters(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}/api/movies/title-characters`);
  }

  getMoviesByTitleChar(
    firstChar: string,
    page = 0,
    pageSize = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http.get<PagedResponse<MovieResponse>>(
      `${this.apiUrl}/api/movies/by-title-char/${firstChar}`,
      { params },
    );
  }

  getMovieById(id: string): Observable<MovieResponse> {
    return this.http.get<MovieResponse>(`${this.apiUrl}/api/movies/${id}`);
  }
}

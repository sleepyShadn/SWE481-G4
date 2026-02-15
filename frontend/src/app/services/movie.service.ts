import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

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

export interface MovieSearchRequest {
  title?: string;
  year?: number;
  director?: string;
  star?: string;
  sortBy?: string;
  sortDirection?: string;
  page?: number;
  pageSize?: number;
}

@Injectable({ providedIn: 'root' })
export class MovieService {
  constructor(private http: HttpClient) {}

  searchMovies(
    title?: string,
    year?: number,
    director?: string,
    star?: string,
    sortBy: string = 'title',
    sortDirection: string = 'asc',
    page: number = 0,
    pageSize: number = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();

    if (title) params = params.set('title', title);
    if (year) params = params.set('year', year.toString());
    if (director) params = params.set('director', director);
    if (star) params = params.set('star', star);
    params = params.set('sortBy', sortBy);
    params = params.set('sortDirection', sortDirection);
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http.get<PagedResponse<MovieResponse>>('/api/movies/search', { params });
  }

  getGenres(): Observable<GenreResponse[]> {
    return this.http.get<GenreResponse[]>('/api/movies/genres');
  }

  getMoviesByGenre(
    genreId: number,
    page: number = 0,
    pageSize: number = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http.get<PagedResponse<MovieResponse>>(`/api/movies/by-genre/${genreId}`, {
      params,
    });
  }

  getTitleCharacters(): Observable<string[]> {
    return this.http.get<string[]>('/api/movies/title-characters');
  }

  getMoviesByTitleChar(
    firstChar: string,
    page: number = 0,
    pageSize: number = 10,
  ): Observable<PagedResponse<MovieResponse>> {
    let params = new HttpParams();
    params = params.set('page', page.toString());
    params = params.set('pageSize', pageSize.toString());

    return this.http.get<PagedResponse<MovieResponse>>(`/api/movies/by-title-char/${firstChar}`, {
      params,
    });
  }

  getMovieById(id: string): Observable<MovieResponse> {
    return this.http.get<MovieResponse>(`/api/movies/${id}`);
  }
}

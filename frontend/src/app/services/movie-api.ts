import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
export interface StarSummary {
  id: string;
  name: string;
}

export interface MovieSummary {
  id: string;
  title: string;
  year: number;
}

export interface MovieDetails {
  id: string;
  title: string;
  year: number;
  director: string;
  genres: string[];
  rating: number;
  stars: StarSummary[];
}

export interface StarDetails {
  id: string;
  name: string;
  birthYear: number;
  movies: MovieSummary[];
}

@Injectable({
  providedIn: 'root',
})
export class MovieApiService {
  private baseUrl = environment.apiBaseUrl;

  constructor(private http: HttpClient) {}

  getMovieById(id: string): Observable<MovieDetails> {
    return this.http.get<MovieDetails>(`${this.baseUrl}/api/movies/${id}`);
  }

  getStarById(id: string): Observable<StarDetails> {
    return this.http.get<StarDetails>(`${this.baseUrl}/api/stars/${id}`);
  }
}

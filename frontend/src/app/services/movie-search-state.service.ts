import { Injectable } from '@angular/core';
import { MovieResponse } from './movies.service';

export interface MovieSearchState {
  title: string;
  year: number | null;
  director: string;
  star: string;

  sortBy: string;
  sortDirection: string;
  page: number;
  pageSize: number;

  movies: MovieResponse[];
  totalElements: number;
  totalPages: number;
  hasRequestedResults: boolean;

  mode: 'search' | 'genre' | 'title';
  selectedGenreId: number | null;
  selectedGenreName: string | null;
  selectedTitleChar: string | null;
}

@Injectable({
  providedIn: 'root',
})
export class MovieSearchStateService {
  private state: MovieSearchState | null = null;

  saveState(state: MovieSearchState): void {
    this.state = state;
  }

  getState(): MovieSearchState | null {
    return this.state;
  }

  clearState(): void {
    this.state = null;
  }
}

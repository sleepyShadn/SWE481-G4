import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { MovieService, MovieDetails } from '../../services/movies.service';

@Component({
  selector: 'app-single-movie',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './single-movie.html',
})
export class SingleMovie implements OnInit {
  movie?: MovieDetails;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly api: MovieService,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.api.getMovieById(id).subscribe({
      next: (data) => {
        console.log('Movie data received:', data);
        this.movie = data;
        console.log('Movie assigned to component');
        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error('getMovieById error', err);
      },
    });
  }
  getGenreNames(): string {
    return (this.movie?.genres ?? []).map((g) => g.name).join(', ');
  }
}

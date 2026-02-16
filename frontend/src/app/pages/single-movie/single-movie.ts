import { Component, OnInit, ChangeDetectorRef } from '@angular/core'; // <--- IMPORT CHANGE DETECTOR
import { ActivatedRoute, RouterLink } from '@angular/router';
import { NgFor, NgIf } from '@angular/common';
import { MovieApiService, MovieDetails } from '../../services/movie-api';

@Component({
  selector: 'app-single-movie',
  standalone: true,
  imports: [NgIf, NgFor, RouterLink],
  templateUrl: './single-movie.html',
})
export class SingleMovie implements OnInit {
  movie?: MovieDetails;

  constructor(
    private route: ActivatedRoute,
    private api: MovieApiService,
    private cdr: ChangeDetectorRef, // <--- حقن الخدمة هنا
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id')!;

    this.api.getMovieById(id).subscribe({
      next: (data) => {
        console.log('✅ Movie data received:', data);
        this.movie = data;
        console.log('✅ Movie assigned to component');
        this.cdr.detectChanges(); // <--- إجبار Angular على إعادة رسم الصفحة
      },
      error: (err) => {
        console.error('❌ getMovieById error', err);
      },
    });
  }
}

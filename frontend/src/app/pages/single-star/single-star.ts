import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { MovieApiService, StarDetails } from '../../services/movie-api';

@Component({
  selector: 'app-single-star',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './single-star.html'
})
export class SingleStar implements OnInit {
  star?: StarDetails;

  constructor(
    private route: ActivatedRoute,
    private movieApi: MovieApiService,
    private cdr: ChangeDetectorRef  // <--- أضفنا هذا
  ) {}

  ngOnInit() {
    const id = this.route.snapshot.paramMap.get('id')!;
    
    this.movieApi.getStarById(id).subscribe({
      next: (data) => {
        console.log('✅ Star data received:', data);
        this.star = data;
        console.log('✅ Star assigned to component');
        this.cdr.detectChanges();  // <--- أضفنا هذا (السحر)
      },
      error: (err) => {
        console.error('❌ Error fetching star:', err);
      }
    });
  }
}
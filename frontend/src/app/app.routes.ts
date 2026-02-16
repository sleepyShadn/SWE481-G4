import { Routes } from '@angular/router';
import { SingleMovie } from './pages/single-movie/single-movie';
import { SingleStar } from './pages/single-star/single-star';

export const routes: Routes = [
  { path: 'movies/:id', component: SingleMovie },
  { path: 'stars/:id', component: SingleStar },

  
  { path: '', redirectTo: 'movies/tt0111161', pathMatch: 'full' },

  
  { path: '**', redirectTo: 'movies/tt0111161' }
];

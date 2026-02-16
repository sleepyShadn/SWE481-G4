import { Routes } from '@angular/router';
import { authGuard } from './services/auth.guard';
import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { SingleMovie } from './pages/single-movie/single-movie';
import { SingleStar } from './pages/single-star/single-star';
import { MovieListComponent } from './pages/movieList/movieList';
import { Checkout } from './pages/checkout/checkout';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'home', component: HomeComponent, canActivate: [authGuard] },
  { path: '', redirectTo: 'home', pathMatch: 'full' },
   { path: 'movies/:id', component: SingleMovie },
  { path: 'stars/:id', component: SingleStar },
    { path: 'movies', component: MovieListComponent}, // Movie list page requires authentication
  { path: '', redirectTo: 'home', pathMatch: 'full' }, // Default route redirects to home
  { path: '**', redirectTo: 'movies/tt0111161' },
    { path: 'checkout', component: Checkout },
];

import { Routes } from '@angular/router';
import { authGuard } from './services/auth.guard';
import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { MovieListComponent } from './pages/movieList/movieList';

// for easier testing, comment out authGuard in the routes below to allow access without authentication. Remember to uncomment it before deployment!
export const routes: Routes = [
  { path: 'login', component: LoginComponent }, // Login page is accessible without authenticatio
  { path: 'home', component: HomeComponent, canActivate: [authGuard] }, // Home page requires authentication
  { path: 'movies', component: MovieListComponent, canActivate: [authGuard] }, // Movie list page requires authentication
  { path: '', redirectTo: 'home', pathMatch: 'full' }, // Default route redirects to home
];

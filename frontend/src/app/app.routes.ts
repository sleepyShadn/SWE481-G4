import { Routes } from '@angular/router';
import { authGuard } from './services/auth.guard';
import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { MovieListComponent } from './pages/movieList/movieList';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'home', component: HomeComponent, canActivate: [authGuard] },
  { path: 'movies', component: MovieListComponent, canActivate: [authGuard] },
  { path: '', redirectTo: 'home', pathMatch: 'full' },
];

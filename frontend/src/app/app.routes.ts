import { Routes } from '@angular/router';

import { LoginComponent } from './pages/login/login';
import { RegisterComponent } from './pages/register/register';
import { SingleMovie } from './pages/single-movie/single-movie';
import { SingleStar } from './pages/single-star/single-star';
import { MovieListComponent } from './pages/movieList/movieList';
import { CartPage } from './pages/cart/cart';
import { CheckoutPage } from './pages/checkout/checkout';
import { authGuard } from './services/auth.guard';

// PHASE 6: make all pages require authentication except for login and register pages.

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  { path: 'movies', component: MovieListComponent, canActivate: [authGuard] },
  { path: 'movies/:id', component: SingleMovie, canActivate: [authGuard] },
  { path: 'stars/:id', component: SingleStar, canActivate: [authGuard] },

  { path: 'cart', component: CartPage, canActivate: [authGuard] },
  { path: 'checkout', component: CheckoutPage, canActivate: [authGuard] },

  { path: '', pathMatch: 'full', redirectTo: 'movies' },
  { path: '**', redirectTo: 'movies' },
];

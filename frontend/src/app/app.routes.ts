import { Routes } from '@angular/router';

import { LoginComponent } from './pages/login/login';
import { SingleMovie } from './pages/single-movie/single-movie';
import { SingleStar } from './pages/single-star/single-star';
import { MovieListComponent } from './pages/movieList/movieList';
import { CartPage } from './pages/cart/cart';
import { CheckoutPage } from './pages/checkout/checkout';
import { authGuard } from './services/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },

  { path: 'movies', component: MovieListComponent },
  { path: 'movies/:id', component: SingleMovie },
  { path: 'stars/:id', component: SingleStar },

  { path: 'cart', component: CartPage, canActivate: [authGuard] },
  { path: 'checkout', component: CheckoutPage, canActivate: [authGuard] },

  { path: '', pathMatch: 'full', redirectTo: 'movies' },
  { path: '**', redirectTo: 'movies' },
];

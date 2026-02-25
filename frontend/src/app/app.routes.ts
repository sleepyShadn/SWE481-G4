import { Routes } from '@angular/router';
import { authGuard } from './services/auth.guard';

import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { SingleMovie } from './pages/single-movie/single-movie';
import { SingleStar } from './pages/single-star/single-star';
import { MovieListComponent } from './pages/movieList/movieList';

import { CartPage } from './pages/cart/cart';
import { CheckoutPage } from './pages/checkout/checkout';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },

  // keep your auth
  { path: 'home', component: HomeComponent, canActivate: [authGuard] },

  { path: 'movies', component: MovieListComponent },
  { path: 'movies/movies/:id', component: SingleMovie },
  { path: 'movies/stars/:id', component: SingleStar },

  // cart routes
  { path: 'cart', component: CartPage },
  { path: 'checkout', component: CheckoutPage },


];
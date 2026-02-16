import { Routes } from '@angular/router';
import { authGuard } from './services/auth.guard';
import { HomeComponent } from './pages/home/home';
import { LoginComponent } from './pages/login/login';
import { Checkout } from './pages/checkout/checkout';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'home', component: HomeComponent, canActivate: [authGuard] },
  { path: 'checkout', component: Checkout },
  { path: '', redirectTo: 'home', pathMatch: 'full' },
];

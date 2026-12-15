import { Routes } from '@angular/router';
import { authGuard } from '@core/guards/auth-guard';
import { Login } from './components/login/login';
import { Register } from './components/register/register';
import { unauthGuard } from '@core/guards/unauth-guard';

export const authRoutes: Routes = [
  {
    path: 'login',
    canActivate: [unauthGuard],
    component: Login,
  },
  {
    path: 'register',
    canActivate: [unauthGuard],
    component: Register,
  },
];

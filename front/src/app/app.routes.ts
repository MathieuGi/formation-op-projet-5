import { Routes } from '@angular/router';
import { Register } from './feature/auth/components/register/register';
import { Login } from '@feature/auth/components/login/login';
import { Landing } from './pages/landing/landing';

export const routes: Routes = [
  {
    path: '',
    component: Landing,
  },
  {
    path: 'register',
    component: Register,
  },
  {
    path: 'login',
    component: Login,
  },
];

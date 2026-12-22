import { Routes } from '@angular/router';

export const authRoutes: Routes = [
  {
    path: 'login',
    loadComponent: () =>
      import('@feature/auth/components/login/login').then((module) => module.Login),
  },
  {
    path: 'register',
    loadComponent: () =>
      import('@feature/auth/components/register/register').then((module) => module.Register),
  },
];

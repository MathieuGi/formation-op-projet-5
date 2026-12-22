import { Routes } from '@angular/router';
import { authGuard } from '@core/guards/auth-guard';
import { unauthGuard } from '@core/guards/unauth-guard';

export const routes: Routes = [
  {
    path: '',
    canActivate: [unauthGuard],
    loadComponent: () => import('./pages/landing/landing').then((module) => module.Landing),
  },
  {
    path: 'auth',
    canActivate: [unauthGuard],
    loadComponent: () =>
      import('@feature/auth/components/auth-layout/auth-layout').then(
        (module) => module.AuthLayout,
      ),
    loadChildren: () => import('@feature/auth/auth.routes').then((module) => module.authRoutes),
  },
  {
    path: 'posts',
    canActivate: [authGuard],
    loadChildren: () => import('@feature/post/post.routes').then((module) => module.postRoutes),
  },
  {
    path: 'topics',
    canActivate: [authGuard],
    loadComponent: () =>
      import('@feature/topic/components/topic-list/topic-list').then((module) => module.TopicList),
  },
  {
    path: 'profile',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/profile/profile').then((module) => module.Profile),
  },
  {
    path: '**',
    redirectTo: '',
  },
];

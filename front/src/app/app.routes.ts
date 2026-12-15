import { Routes } from '@angular/router';
import { Register } from './feature/auth/components/register/register';
import { Login } from '@feature/auth/components/login/login';
import { Landing } from './pages/landing/landing';
import { Post } from './pages/post/post';
import { unauthGuard } from '@core/guards/unauth-guard';
import { authGuard } from '@core/guards/auth-guard';
import { postRoutes } from '@feature/post/post.routes';

export const routes: Routes = [
  {
    path: '',
    canActivate: [unauthGuard],
    component: Landing,
  },
  {
    path: 'register',
    canActivate: [unauthGuard],
    component: Register,
  },
  {
    path: 'login',
    canActivate: [unauthGuard],
    component: Login,
  },
  {
    path: 'posts',
    canActivate: [authGuard],
    children: postRoutes,
  },
  {
    path: '**',
    redirectTo: '',
  },
];

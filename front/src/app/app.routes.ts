import { Routes } from '@angular/router';
import { Landing } from './pages/landing/landing';
import { unauthGuard } from '@core/guards/unauth-guard';
import { authGuard } from '@core/guards/auth-guard';
import { postRoutes } from '@feature/post/post.routes';
import { AuthLayout } from '@feature/auth/components/auth-layout/auth-layout';
import { authRoutes } from '@feature/auth/auth.routes';
import { TopicList } from '@feature/topic/components/topic-list/topic-list';
import { Profile } from './pages/profile/profile';

export const routes: Routes = [
  {
    path: '',
    canActivate: [unauthGuard],
    component: Landing,
  },
  {
    path: 'auth',
    canActivate: [unauthGuard],
    component: AuthLayout,
    children: authRoutes,
  },
  {
    path: 'posts',
    canActivate: [authGuard],
    children: postRoutes,
  },
  {
    path: 'topics',
    canActivate: [authGuard],
    component: TopicList,
  },
  {
    path: 'profile',
    canActivate: [authGuard],
    component: Profile,
  },
  {
    path: '**',
    redirectTo: '',
  },
];

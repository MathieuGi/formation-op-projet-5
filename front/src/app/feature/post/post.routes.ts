import { Routes } from '@angular/router';
import { List } from './components/list/list';
import { authGuard } from '@core/guards/auth-guard';
import { Details } from './components/details/details';

export const postRoutes: Routes = [
  {
    path: '',
    canActivate: [authGuard],
    component: List,
  },
  {
    path: 'details',
    canActivate: [authGuard],
    component: Details,
  },
  {
    path: '**',
    redirectTo: '',
  },
];

import { Routes } from '@angular/router';
import { Create } from './components/create/create';
import { Details } from './components/details/details';
import { List } from './components/list/list';

export const postRoutes: Routes = [
  {
    path: '',
    component: List,
  },
  {
    path: ':id/details',
    component: Details,
  },
  {
    path: 'create',
    component: Create,
  },
  {
    path: '**',
    redirectTo: '',
  },
];

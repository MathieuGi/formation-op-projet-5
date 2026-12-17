import { Routes } from '@angular/router';
import { List } from './components/list/list';
import { Details } from './components/details/details';
import { Create } from './components/create/create';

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

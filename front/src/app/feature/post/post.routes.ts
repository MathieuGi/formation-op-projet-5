import { Routes } from '@angular/router';
import { PostCreate } from './components/post-create/post-create';
import { PostDetails } from './components/post-details/post-details';
import { PostList } from './components/post-list/post-list';

export const postRoutes: Routes = [
  {
    path: '',
    component: PostList,
  },
  {
    path: ':id/details',
    component: PostDetails,
  },
  {
    path: 'create',
    component: PostCreate,
  },
  {
    path: '**',
    redirectTo: '',
  },
];

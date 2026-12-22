import { Routes } from '@angular/router';

export const postRoutes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('@feature/post/components/post-list/post-list').then((module) => module.PostList),
  },
  {
    path: ':id/details',
    loadComponent: () =>
      import('@feature/post/components/post-details/post-details').then(
        (module) => module.PostDetails,
      ),
  },
  {
    path: 'create',
    loadComponent: () =>
      import('@feature/post/components/post-create/post-create').then(
        (module) => module.PostCreate,
      ),
  },
  {
    path: '**',
    redirectTo: '',
  },
];

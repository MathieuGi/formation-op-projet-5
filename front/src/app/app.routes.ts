import { Routes } from '@angular/router';
import { Register } from './feature/auth/components/register/register';
import { Home } from './feature/home/components/home/home';

export const routes: Routes = [
    {
        path: '',
        component: Home
    },
    {
        path: 'register',
        component: Register
    }
];

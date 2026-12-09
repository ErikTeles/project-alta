import { Routes } from '@angular/router';
import { SignIn } from './features/user/sign-in/sign-in';

export const routes: Routes = [
  {
    path: '',
    component: SignIn,
    pathMatch: 'full',
  },
];

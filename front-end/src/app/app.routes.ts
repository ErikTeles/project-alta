import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth-guard';
import { PanelLayout } from './features/panel/components/panel-layout/panel-layout';
import { Dashboard } from './features/panel/pages/dashboard/dashboard';
import { SignIn } from './features/auth/sign-in/sign-in';

export const routes: Routes = [
  {
    path: '',
    component: SignIn,
    pathMatch: 'full',
  },
  {
    path: 'painel',
    component: PanelLayout,
    canActivate: [authGuard],
    children: [
      {
        path: 'dashboard',
        component: Dashboard,
      },
      {
        path: '**',
        redirectTo: 'dashboard',
      },
    ],
  },
];

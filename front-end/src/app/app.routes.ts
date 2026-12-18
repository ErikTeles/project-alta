import { Routes } from '@angular/router';
import { SignIn } from './features/user/sign-in/sign-in';
import { PanelLayout } from './features/panel/components/panel-layout/panel-layout';
import { Dashboard } from './features/panel/pages/dashboard/dashboard';
import { Colaboradores } from './features/panel/pages/colaboradores/colaboradores';

export const routes: Routes = [
  {
    path: '',
    component: SignIn,
    pathMatch: 'full',
  },
  {
    path: 'painel',
    component: PanelLayout,
    children: [
      {
        path: 'dashboard',
        component: Dashboard,
      },
      {
        path: 'colaboradores',
        component: Colaboradores,
      },
      {
        path: '**',
        redirectTo: 'dashboard',
      },
    ],
  },
];

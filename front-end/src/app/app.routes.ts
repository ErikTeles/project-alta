import { Routes } from '@angular/router';
import { SignIn } from './features/user/sign-in/sign-in';
import { PanelLayout } from './features/panel/components/panel-layout/panel-layout';
import { Dashboard } from './features/panel/pages/dashboard/dashboard';
import { TrainingMatrix } from './features/panel/pages/training-matrix/training-matrix';
import { Landing } from './pages/landing/landing';

export const routes: Routes = [
  {
    path: '',
    component: Landing,
    pathMatch: 'full',
  },
  {
    path: 'entrar',
    component: SignIn,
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
        path: 'matriz-treinamentos',
        component: TrainingMatrix,
      },
      {
        path: '**',
        redirectTo: 'dashboard',
      },
    ],
  },
];

import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth-guard';
import { guestGuard } from './core/auth/guest-guard';
import { PanelLayout } from './features/panel/components/panel-layout/panel-layout';
import { Dashboard } from './features/panel/pages/dashboard/dashboard';
import { Landing } from './pages/landing/landing';
import { SignIn } from './features/auth/sign-in/sign-in';
import { Employees } from './features/panel/pages/employees/employees';
import { Instructors } from './features/panel/pages/instructors/instructors';
import { Agenda } from './features/panel/pages/agenda/agenda';
import { Attendance } from './features/panel/pages/attendance/attendance';
import { Trainings } from './features/panel/pages/trainings/trainings';
import { Vencimentos } from './features/panel/pages/vencimentos/vencimentos';

export const routes: Routes = [
  {
    path: '',
    component: Landing,
    pathMatch: 'full',
  },
  {
    path: 'entrar',
    redirectTo: 'login',
    pathMatch: 'full',
  },
  {
    path: 'login',
    component: SignIn,
    canActivate: [guestGuard],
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
        path: 'agenda',
        component: Agenda,
      },
      {
        path: 'vencimentos',
        component: Vencimentos,
      },
      {
        path: 'presenca',
        component: Attendance,
      },
      {
        path: 'colaboradores',
        component: Employees,
      },
      {
        path: 'escalas',
        loadComponent: () =>
          import('./features/panel/pages/escalas/escalas').then((module) => module.Escalas),
      },
      {
        path: 'instrutores',
        component: Instructors,
      },
      {
        path: 'treinamentos',
        component: Trainings,
      },
      {
        path: 'cargos',
        loadComponent: () =>
          import('./features/panel/pages/job-positions/job-positions').then(
            (module) => module.JobPositions,
          ),
      },
      {
        path: 'departamentos',
        loadComponent: () =>
          import('./features/panel/pages/departments/departments').then(
            (module) => module.Departments,
          ),
      },
      {
        path: '**',
        redirectTo: 'dashboard',
      },
    ],
  },
];

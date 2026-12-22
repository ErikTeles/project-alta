import { Routes } from '@angular/router';
import { authGuard } from './core/auth/auth-guard';
import { guestGuard } from './core/auth/guest-guard';
import { PanelLayout } from './features/panel/components/panel-layout/panel-layout';
import { Dashboard } from './features/panel/pages/dashboard/dashboard';
import { TrainingMatrix } from './features/panel/pages/training-matrix/training-matrix';
import { Landing } from './pages/landing/landing';
import { SignIn } from './features/auth/sign-in/sign-in';
import { Employees } from './features/panel/pages/employees/employees';
import { Instructors } from './features/panel/pages/instructors/instructors';
import { Agenda } from './features/panel/pages/agenda/agenda';
import { Attendance } from './features/panel/pages/attendance/attendance';
import { Trainings } from './features/panel/pages/trainings/trainings';

export const routes: Routes = [
  {
    path: '',
    component: Landing,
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
        path: 'matriz-treinamentos',
        component: TrainingMatrix,
        path: 'agenda',
        component: Agenda,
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
        path: 'instrutores',
        component: Instructors,
      },
      {
        path: 'treinamentos',
        component: Trainings,
      },
      {
        path: '**',
        redirectTo: 'dashboard',
      },
    ],
  },
];

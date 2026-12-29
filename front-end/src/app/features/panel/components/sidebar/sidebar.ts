import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

interface NavItem {
  link: string;
  icon: string;
  label: string;
}

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-sidebar',
  styleUrl: './sidebar.css',
  templateUrl: './sidebar.html',
})
export class Sidebar {
  readonly managementItems: NavItem[] = [
    { link: 'dashboard', icon: 'ti-layout-grid', label: 'Dashboard' },
    { link: 'agenda', icon: 'ti-calendar', label: 'Agenda' },
    { link: 'vencimentos', icon: 'ti-clock', label: 'Vencimentos' },
    { link: 'presenca', icon: 'ti-user-check', label: 'Presença' },
  ];

  readonly registrationItems: NavItem[] = [
    { link: 'colaboradores', icon: 'ti-users', label: 'Colaboradores' },
    { link: 'escalas', icon: 'ti-calendar-week', label: 'Escalas' },
    { link: 'instrutores', icon: 'ti-school', label: 'Instrutores' },
    { link: 'treinamentos', icon: 'ti-certificate', label: 'Treinamentos' },
    { link: 'cargos', icon: 'ti-briefcase', label: 'Cargos' },
    { link: 'departamentos', icon: 'ti-building', label: 'Departamentos' },
  ];
}

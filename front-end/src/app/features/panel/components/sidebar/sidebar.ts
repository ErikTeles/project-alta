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
    { link: 'matriz-treinamentos', icon: '', label: 'Matriz de Treinamentos' },
    { link: 'agenda', icon: 'ti-calendar', label: 'Agenda' },
    { link: 'presenca', icon: 'ti-user-check', label: 'Presença' },
    { link: 'agenda', icon: '', label: 'Agenda' },
  ];

  readonly registrationItems: NavItem[] = [
    { link: 'colaboradores', icon: 'ti-users', label: 'Colaboradores' },
    { link: 'instrutores', icon: 'ti-school', label: 'Instrutores' },
    { link: 'treinamentos', icon: 'ti-certificate', label: 'Treinamentos' },
  ];
}

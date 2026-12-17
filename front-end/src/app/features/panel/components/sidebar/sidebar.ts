import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';

@Component({
  imports: [RouterLink, RouterLinkActive],
  selector: 'app-sidebar',
  styleUrl: './sidebar.css',
  templateUrl: './sidebar.html',
})
export class Sidebar {
  managementItems = [
    { link: 'dashboard', icon: '', label: 'Dashboard' },
    { link: 'matriz-treinamentos', icon: '', label: 'Matriz de Treinamentos' },
    { link: 'agenda', icon: '', label: 'Agenda' },
  ];

  registrationItems = [
    { link: 'colaboradores', icon: '', label: 'Colaboradores' },
    { link: 'instrutores', icon: '', label: 'Instrutores' },
  ];
}

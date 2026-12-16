import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Button } from '../../shared/ui/button/button';

interface NavLink {
  label: string;
  href: string;
}

@Component({
  selector: 'app-navbar',
  imports: [Button],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Navbar {
  private readonly router = inject(Router);

  readonly links: NavLink[] = [
    { label: 'Recursos', href: '#recursos' },
    { label: 'Como funciona', href: '#como-funciona' },
    { label: 'Planos', href: '#planos' },
    { label: 'Equipe', href: '#equipe' },
  ];

  scrollToContact(): void {
    document.getElementById('contato')?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  openSignIn(): void {
    void this.router.navigate(['/entrar']);
  }
}

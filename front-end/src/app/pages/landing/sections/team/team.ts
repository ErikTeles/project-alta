import { ChangeDetectionStrategy, Component } from '@angular/core';

interface TeamMember {
  name: string;
  role: string;
  initials: string;
}

@Component({
  selector: 'app-team',
  templateUrl: './team.html',
  styleUrl: './team.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Team {
  readonly members: TeamMember[] = [
    {
      name: 'Allan Santiago',
      role: 'Desenvolvedor Full Stack',
      initials: 'AS',
    },
    {
      name: 'Ashley Silva',
      role: 'Desenvolvedora Full Stack',
      initials: 'AS',
    },
    {
      name: 'Erik Santos',
      role: 'Desenvolvedor Full Stack',
      initials: 'ES',
    },
    {
      name: 'João Alexandre',
      role: 'Desenvolvedor Full Stack',
      initials: 'JA',
    },
  ];
}

import { ChangeDetectionStrategy, Component } from '@angular/core';

interface FeatureCard {
  icon: 'bell' | 'calendar' | 'check';
  title: string;
  description: string;
}

@Component({
  selector: 'app-features',
  templateUrl: './features.html',
  styleUrl: './features.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Features {
  readonly cards: FeatureCard[] = [
    {
      icon: 'bell',
      title: 'Alertas por WhatsApp e e-mail',
      description:
        'Envie avisos automáticos com data, horário, sala e treinamento. O colaborador confirma a presença ou solicita reagendamento pela própria mensagem.',
    },
    {
      icon: 'calendar',
      title: 'Agenda por turno e sala',
      description:
        'Monte a agenda considerando turnos, instrutores e salas disponíveis. Evite conflitos e mantenha cada treinamento no horário certo.',
    },
    {
      icon: 'check',
      title: 'Presença e NRs em dia',
      description:
        'Acompanhe confirmações, faltas e vencimentos de NRs em uma visão única. Saiba quem precisa de treinamento antes do prazo expirar.',
    },
  ];
}

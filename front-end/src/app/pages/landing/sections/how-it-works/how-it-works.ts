import { ChangeDetectionStrategy, Component } from '@angular/core';

interface StepCard {
  label: string;
  title: string;
  description: string;
  preview: 'schedule' | 'status';
}

@Component({
  selector: 'app-how-it-works',
  templateUrl: './how-it-works.html',
  styleUrl: './how-it-works.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HowItWorks {
  readonly steps: StepCard[] = [
    {
      label: 'Passo 1',
      title: 'Agende por turno, sala e instrutor',
      description:
        'Cadastre o treinamento, escolha o turno e vincule instrutor e sala. A agenda mostra os horários ocupados para evitar choque de turmas.',
      preview: 'schedule',
    },
    {
      label: 'Passo 2',
      title: 'Acompanhe presença e pendências',
      description:
        'Veja quem confirmou, quem pediu reagendamento e quais NRs estão perto do vencimento. Tudo em uma visão clara para o time agir rápido.',
      preview: 'status',
    },
  ];
}

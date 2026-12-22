import {
  afterNextRender,
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  ElementRef,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { Button } from '../../../../shared/ui/button/button';

interface CleanCard {
  title: string;
  meta: string;
}

@Component({
  selector: 'app-problem-solution',
  imports: [Button],
  templateUrl: './problem-solution.html',
  styleUrl: './problem-solution.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ProblemSolution {
  private readonly panel = viewChild<ElementRef<HTMLElement>>('panel');
  private readonly destroyRef = inject(DestroyRef);

  readonly organized = signal(false);

  readonly problems: string[] = [
    'Menos faltas e remarcações',
    'Turno e treinamento na mesma agenda',
    'Instrutor, sala e turma sem conflito',
    'Vencimentos das NRs sempre visíveis',
    'Confirmação de presença pelo WhatsApp',
  ];

  readonly messyItems: string[] = [
    'Planilha desatualizada',
    'Turma sem instrutor',
    'Conflito com o turno da noite',
    'NR vencida há 30 dias',
    'Quem confirmou presença?',
  ];

  readonly organizedCards: CleanCard[] = [
    { title: 'NR-35', meta: 'Quinta, 8h' },
    { title: '40 operadores confirmados', meta: 'Presença pelo WhatsApp' },
    { title: 'Instrutor e sala reservados', meta: 'Sala 2 · Carlos' },
    { title: 'Turno da noite respeitado', meta: 'Sem conflito de agenda' },
    { title: 'Próximos vencimentos sob controle', meta: 'NRs monitoradas' },
  ];

  readonly chips: string[] = ['Turno', 'Capacitação', 'Instrutor', 'Sala', 'NRs', 'WhatsApp'];

  constructor() {
    afterNextRender(() => {
      const element = this.panel()?.nativeElement;
      if (!element) {
        return;
      }

      const reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
      if (reduceMotion || !('IntersectionObserver' in window)) {
        this.organized.set(true);
        return;
      }

      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (entry.isIntersecting) {
              this.organized.set(true);
              observer.disconnect();
            }
          }
        },
        { threshold: 0.35 },
      );

      observer.observe(element);
      this.destroyRef.onDestroy(() => observer.disconnect());
    });
  }
}

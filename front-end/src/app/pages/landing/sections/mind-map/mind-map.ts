import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  ElementRef,
  effect,
  inject,
  input,
  output,
  signal,
  viewChild,
} from '@angular/core';

type MindMapNodeId =
  'problema' | 'solucao' | 'existentes' | 'diferencial' | 'custos' | 'telas' | 'tecnologias';

type MindMapIcon = 'alert' | 'solution' | 'compare' | 'spark' | 'cost' | 'screen' | 'stack';

interface MindMapNode {
  id: MindMapNodeId;
  title: string;
  icon: MindMapIcon;
  items: string[];
}

@Component({
  selector: 'app-mind-map',
  templateUrl: './mind-map.html',
  styleUrl: './mind-map.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class MindMap {
  private readonly dialog = viewChild.required<ElementRef<HTMLDialogElement>>('dialog');
  private readonly destroyRef = inject(DestroyRef);

  readonly open = input(false);
  readonly closed = output<void>();

  readonly selected = signal<MindMapNodeId>('problema');

  readonly nodes: MindMapNode[] = [
    {
      id: 'problema',
      title: 'Problema identificado',
      icon: 'alert',
      items: [
        'Conflitos de agenda',
        'Faltas e falhas de comunicação',
        'Choque com os turnos de produção',
        'Certificações vencidas',
      ],
    },
    {
      id: 'solucao',
      title: 'Solução',
      icon: 'solution',
      items: [
        'Agendamento inteligente com dados centralizados',
        'Alertas por WhatsApp e e-mail',
        'Reagendamento dinâmico',
      ],
    },
    {
      id: 'existentes',
      title: 'Soluções existentes',
      icon: 'compare',
      items: ['Administrate', 'Qualiex', 'Vector Solutions', 'Visual Cargo'],
    },
    {
      id: 'diferencial',
      title: 'Diferencial',
      icon: 'spark',
      items: [
        'Treinamento e turno na mesma tela',
        'WhatsApp como canal principal',
        'Painel de vencimentos das NRs',
      ],
    },
    {
      id: 'custos',
      title: 'Custos do projeto',
      icon: 'cost',
      items: [
        'MVP: cerca de R$ 38 mil',
        'Hospedagem: aproximadamente R$ 80 por mês',
        'WhatsApp: R$ 0,035 por mensagem',
        'Assinatura: de R$ 490 a R$ 990 por mês',
      ],
    },
    {
      id: 'telas',
      title: 'Principais telas',
      icon: 'screen',
      items: [
        'Login',
        'Cadastros e turnos',
        'Agenda com conflitos',
        'Presença por QR Code',
        'Painel de vencimentos',
      ],
    },
    {
      id: 'tecnologias',
      title: 'Tecnologias',
      icon: 'stack',
      items: [
        'Front-end: Angular',
        'Back-end: Java Spring Boot',
        'Banco de dados: PostgreSQL',
        'API oficial do WhatsApp',
      ],
    },
  ];

  private previousBodyOverflow = '';

  constructor() {
    effect(() => {
      const shouldOpen = this.open();
      const dialog = this.dialog().nativeElement;

      if (shouldOpen && !dialog.open) {
        if (typeof dialog.showModal === 'function') {
          this.lockScroll();
          dialog.showModal();
        }
      } else if (!shouldOpen && dialog.open) {
        dialog.close();
      }
    });

    this.destroyRef.onDestroy(() => this.unlockScroll());
  }

  close(): void {
    const dialog = this.dialog().nativeElement;
    if (dialog.open) {
      dialog.close();
    }
  }

  onDialogClose(): void {
    this.unlockScroll();
    if (this.open()) {
      this.closed.emit();
    }
  }

  onBackdropClick(event: MouseEvent): void {
    if (event.target === this.dialog().nativeElement) {
      this.close();
    }
  }

  select(id: MindMapNodeId): void {
    this.selected.set(id);
  }

  private lockScroll(): void {
    if (typeof document === 'undefined') {
      return;
    }
    this.previousBodyOverflow = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
  }

  private unlockScroll(): void {
    if (typeof document === 'undefined') {
      return;
    }
    document.body.style.overflow = this.previousBodyOverflow;
  }
}

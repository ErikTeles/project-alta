import { ChangeDetectionStrategy, Component, output } from '@angular/core';

interface FooterColumn {
  title: string;
  items: { label: string; href?: string; action?: 'mind-map' }[];
}

@Component({
  selector: 'app-footer',
  templateUrl: './footer.html',
  styleUrl: './footer.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Footer {
  readonly openMindMap = output<void>();

  readonly year = 2026;
  readonly columns: FooterColumn[] = [
    {
      title: 'Solução',
      items: [
        { label: 'Recursos', href: '#recursos' },
        { label: 'Como funciona', href: '#como-funciona' },
        { label: 'Planos', href: '#planos' },
        { label: 'Avisos no WhatsApp', href: '#whatsapp' },
      ],
    },
    {
      title: 'Produto',
      items: [
        { label: 'Agenda de treinamentos' },
        { label: 'Notificações e presença' },
        { label: 'Vencimentos de NRs' },
      ],
    },
    {
      title: 'Projeto',
      items: [
        { label: 'ALTA' },
        { label: 'Curso Full Stack — SENAI' },
        { label: 'Equipe de 4 integrantes' },
        { label: 'Mapa mental', action: 'mind-map' },
      ],
    },
    {
      title: 'Contato',
      items: [
        { label: 'Falar com a equipe', href: '#contato' },
        { label: 'Acessar o sistema', href: '/entrar' },
      ],
    },
  ];
}

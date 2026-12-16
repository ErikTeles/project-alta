import { ChangeDetectionStrategy, Component, signal } from '@angular/core';
import { Button } from '../../../../shared/ui/button/button';

type BillingPeriod = 'monthly' | 'annual';
type PlanVariant = 'accent' | 'dark' | 'light';
type PlanIcon = 'chat' | 'arrow-right';

interface Plan {
  name: string;
  description: string;
  priceMonthly: number | null;
  priceAnnual: number | null;
  priceLabel?: string;
  limit: string;
  features: string[];
  cta: string;
  href: string;
  icon: PlanIcon;
  variant: PlanVariant;
  highlighted?: boolean;
  badge?: string;
}

interface FaqItem {
  question: string;
  answer: string;
}

@Component({
  selector: 'app-pricing',
  imports: [Button],
  templateUrl: './pricing.html',
  styleUrl: './pricing.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Pricing {
  private readonly priceFormat = new Intl.NumberFormat('pt-BR');

  readonly billing = signal<BillingPeriod>('monthly');

  readonly plans: Plan[] = [
    {
      name: 'Essencial',
      description: 'Para equipes de SST que estão saindo da planilha.',
      priceMonthly: 149,
      priceAnnual: 124,
      limit: 'Até 50 colaboradores ativos',
      features: [
        'Agenda de turmas e salas',
        'Cadastro de colaboradores e instrutores',
        'Avisos por e-mail',
        'Controle de presença',
        'Vencimentos de NRs',
        'Suporte por e-mail',
      ],
      cta: 'Começar agora',
      href: '/entrar',
      icon: 'arrow-right',
      variant: 'light',
    },
    {
      name: 'Profissional',
      description: 'Para operações que precisam avisar, confirmar e comprovar.',
      priceMonthly: 349,
      priceAnnual: 291,
      limit: 'Até 300 colaboradores ativos',
      features: [
        'Tudo do Essencial',
        'Avisos por WhatsApp',
        'Confirmação e reagendamento automáticos',
        'Painel de indicadores',
        'Relatórios de presença e NRs',
        'Usuários ilimitados',
        'Suporte prioritário',
      ],
      cta: 'Falar com a equipe',
      href: '#contato',
      icon: 'chat',
      variant: 'accent',
      highlighted: true,
      badge: 'Mais escolhido',
    },
    {
      name: 'Corporativo',
      description: 'Para grupos com várias unidades e regras próprias.',
      priceMonthly: null,
      priceAnnual: null,
      priceLabel: 'Sob consulta',
      limit: 'Múltiplas filiais e centros de custo',
      features: [
        'Tudo do Profissional',
        'Múltiplas filiais e centros de custo',
        'Integração com RH e ERP',
        'Permissões por perfil',
        'Relatórios customizados',
        'SLA e suporte dedicado',
      ],
      cta: 'Falar com vendas',
      href: '#contato',
      icon: 'chat',
      variant: 'dark',
    },
  ];

  readonly faqs: FaqItem[] = [
    {
      question: 'O que conta como colaborador ativo?',
      answer:
        'Quem tem treinamento agendado ou pendente no mês. Colaboradores sem movimentação não entram na contagem.',
    },
    {
      question: 'Preciso contratar um pacote de WhatsApp?',
      answer:
        'Não. Os avisos saem pela conta oficial do ALTA, já inclusos no plano Profissional.',
    },
    {
      question: 'Posso trocar de plano depois?',
      answer: 'Sim. A mudança vale no próximo ciclo e o valor é ajustado proporcionalmente.',
    },
    {
      question: 'Vocês emitem nota fiscal?',
      answer: 'Sim, nota fiscal mensal em nome da empresa contratante.',
    },
    {
      question: 'Tem período de teste?',
      answer: 'Sim, 14 dias para testar com os seus dados antes de contratar.',
    },
    {
      question: 'Como os dados são protegidos?',
      answer:
        'Acesso por perfil, criptografia em trânsito e armazenamento conforme a LGPD.',
    },
  ];

  setBilling(period: BillingPeriod): void {
    this.billing.set(period);
  }

  priceFor(plan: Plan): string {
    const value = this.billing() === 'annual' ? plan.priceAnnual : plan.priceMonthly;
    return value === null ? '' : this.priceFormat.format(value);
  }
}

import { isPlatformBrowser } from '@angular/common';
import {
  ChangeDetectionStrategy,
  Component,
  OnInit,
  PLATFORM_ID,
  computed,
  inject,
  signal,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import {
  DepartmentSummary,
  JobPositionSummary,
  MandatoryTraining,
  MandatoryTrainingPayload,
  TrainingMatrixAlert,
  TrainingMatrixDashboard,
  TrainingMatrixEntry,
  TrainingMatrixFilters,
  TrainingMatrixStatus,
  TrainingSummary,
} from '../../models/training-matrix.models';
import { TrainingMatrixService } from '../../services/training-matrix.service';

interface FilterForm {
  unit: string;
  area: string;
  departmentId: string;
  jobPositionId: string;
  expirationFrom: string;
  expirationTo: string;
}

interface RuleForm {
  trainingId: string;
  objective: string;
  audience: string;
  unit: string;
  area: string;
  departmentId: string;
  jobPositionId: string;
  appliesToAll: boolean;
  validityMonths: number | null;
  recyclingMonths: number | null;
  minWorkloadHours: number | null;
  alertDaysBefore: number;
  active: boolean;
}

@Component({
  selector: 'app-training-matrix',
  imports: [FormsModule],
  templateUrl: './training-matrix.html',
  styleUrl: './training-matrix.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TrainingMatrix implements OnInit {
  private readonly service = inject(TrainingMatrixService);
  private readonly platformId = inject(PLATFORM_ID);

  readonly dashboard = signal<TrainingMatrixDashboard | null>(null);
  readonly entries = signal<TrainingMatrixEntry[]>([]);
  readonly alerts = signal<TrainingMatrixAlert[]>([]);
  readonly rules = signal<MandatoryTraining[]>([]);
  readonly trainings = signal<TrainingSummary[]>([]);
  readonly departments = signal<DepartmentSummary[]>([]);
  readonly jobPositions = signal<JobPositionSummary[]>([]);

  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly error = signal<string | null>(null);
  readonly success = signal<string | null>(null);

  readonly tab = signal<'matriz' | 'regras'>('matriz');
  readonly formOpen = signal(false);
  readonly statusFilter = signal<TrainingMatrixStatus | 'TODOS'>('TODOS');

  readonly filters = signal<TrainingMatrixFilters>({});

  readonly statusOptions: { value: TrainingMatrixStatus | 'TODOS'; label: string }[] = [
    { value: 'TODOS', label: 'Todas as situações' },
    { value: 'VENCIDO', label: 'Vencido' },
    { value: 'PROXIMO_VENCIMENTO', label: 'Próximo do vencimento' },
    { value: 'PENDENTE', label: 'Pendente' },
    { value: 'EM_DIA', label: 'Em dia' },
    { value: 'NAO_APLICAVEL', label: 'Não aplicável' },
  ];

  readonly statusMeta: Record<TrainingMatrixStatus, { label: string; tone: string }> = {
    EM_DIA: { label: 'Em dia', tone: 'ok' },
    PENDENTE: { label: 'Pendente', tone: 'neutral' },
    VENCIDO: { label: 'Vencido', tone: 'danger' },
    PROXIMO_VENCIMENTO: { label: 'A vencer', tone: 'warn' },
    NAO_APLICAVEL: { label: 'Não aplicável', tone: 'muted' },
  };

  readonly filteredEntries = computed(() => {
    const status = this.statusFilter();
    const entries = this.entries();
    return status === 'TODOS' ? entries : entries.filter((entry) => entry.status === status);
  });

  readonly kpis = computed(() => {
    const dashboard = this.dashboard();
    if (!dashboard) {
      return [];
    }
    return [
      {
        label: 'Obrigatoriedades ativas',
        value: String(dashboard.totalMandatoryTrainings),
        hint: 'regras ativas no momento',
        tone: 'plain',
      },
      {
        label: 'Colaboradores com pendência',
        value: String(dashboard.employeesWithPending),
        hint: 'sem conclusão válida',
        tone: 'warn',
      },
      {
        label: 'Treinamentos vencidos',
        value: String(dashboard.expiredTrainings),
        hint: 'precisam de reciclagem',
        tone: 'danger',
      },
      {
        label: 'A vencer',
        value: String(dashboard.expiringSoonTrainings),
        hint: 'dentro da antecedência',
        tone: 'warn',
      },
      {
        label: 'Conformidade',
        value: `${dashboard.compliancePercentage}%`,
        hint: `${dashboard.compliantEmployees} de ${dashboard.employeesWithRequirements} colaboradores`,
        tone: 'accent',
      },
    ];
  });

  filterModel: FilterForm = {
    unit: '',
    area: '',
    departmentId: '',
    jobPositionId: '',
    expirationFrom: '',
    expirationTo: '',
  };

  form: RuleForm = this.emptyForm();

  ngOnInit(): void {
    if (isPlatformBrowser(this.platformId)) {
      this.loadAll();
    }
  }

  loadAll(): void {
    this.loadMatrix();
    this.loadSupportData();
  }

  loadMatrix(): void {
    this.loading.set(true);
    this.error.set(null);

    forkJoin({
      dashboard: this.service.getDashboard(this.filters()),
      entries: this.service.getMatrix(this.filters()),
      alerts: this.service.getAlerts(this.filters()),
    }).subscribe({
      next: ({ dashboard, entries, alerts }) => {
        this.dashboard.set(dashboard);
        this.entries.set(entries);
        this.alerts.set(alerts);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set(
          'Não foi possível carregar a matriz. Verifique se a API está no ar e se a sessão está autenticada.',
        );
      },
    });
  }

  loadSupportData(): void {
    forkJoin({
      rules: this.service.getMandatoryTrainings(),
      trainings: this.service.getTrainings(),
      departments: this.service.getDepartments(),
      jobPositions: this.service.getJobPositions(),
    }).subscribe({
      next: ({ rules, trainings, departments, jobPositions }) => {
        this.rules.set(rules);
        this.trainings.set(trainings);
        this.departments.set(departments);
        this.jobPositions.set(jobPositions);
      },
      error: () => {
        this.error.set(
          'Não foi possível carregar os cadastros de apoio (treinamentos, departamentos e cargos).',
        );
      },
    });
  }

  applyFilters(): void {
    const model = this.filterModel;
    this.filters.set({
      unit: model.unit || undefined,
      area: model.area || undefined,
      departmentId: model.departmentId || undefined,
      jobPositionId: model.jobPositionId || undefined,
      expirationFrom: model.expirationFrom || undefined,
      expirationTo: model.expirationTo || undefined,
    });
    this.loadMatrix();
  }

  clearFilters(): void {
    this.filterModel = {
      unit: '',
      area: '',
      departmentId: '',
      jobPositionId: '',
      expirationFrom: '',
      expirationTo: '',
    };
    this.filters.set({});
    this.statusFilter.set('TODOS');
    this.loadMatrix();
  }

  setStatusFilter(value: TrainingMatrixStatus | 'TODOS'): void {
    this.statusFilter.set(value);
  }

  toggleForm(): void {
    this.formOpen.update((open) => !open);
    if (!this.formOpen()) {
      this.form = this.emptyForm();
    }
  }

  saveRule(): void {
    this.success.set(null);

    if (!this.form.trainingId) {
      this.error.set('Selecione o treinamento da obrigatoriedade.');
      return;
    }

    const payload: MandatoryTrainingPayload = {
      trainingId: this.form.trainingId,
      objective: this.form.objective || null,
      audience: this.form.audience || null,
      unit: this.form.unit || null,
      area: this.form.area || null,
      departmentId: this.form.departmentId || null,
      jobPositionId: this.form.jobPositionId || null,
      appliesToAll: this.form.appliesToAll,
      validityMonths: this.form.validityMonths || null,
      recyclingMonths: this.form.recyclingMonths || null,
      minWorkloadHours: this.form.minWorkloadHours,
      responsibleUserId: null,
      alertDaysBefore: this.form.alertDaysBefore ?? 30,
      active: this.form.active,
    };

    this.saving.set(true);
    this.error.set(null);

    this.service.createMandatoryTraining(payload).subscribe({
      next: () => {
        this.saving.set(false);
        this.success.set('Obrigatoriedade cadastrada com sucesso.');
        this.formOpen.set(false);
        this.form = this.emptyForm();
        this.loadAll();
      },
      error: () => {
        this.saving.set(false);
        this.error.set(
          'Não foi possível salvar a obrigatoriedade. Verifique os dados e as permissões da conta.',
        );
      },
    });
  }

  formatDate(value: string | null): string {
    if (!value) {
      return '—';
    }
    const [year, month, day] = value.split('-');
    return `${day}/${month}/${year}`;
  }

  initials(name: string): string {
    const parts = name.trim().split(/\s+/);
    if (parts.length === 1) {
      return parts[0].slice(0, 2).toUpperCase();
    }
    return `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase();
  }

  audienceLabel(rule: MandatoryTraining): string {
    if (rule.appliesToAll) {
      return 'Todos os colaboradores';
    }
    const parts = [rule.departmentName, rule.jobPositionName].filter(
      (value): value is string => Boolean(value),
    );
    return parts.length ? parts.join(' · ') : 'Público não definido';
  }

  private emptyForm(): RuleForm {
    return {
      trainingId: '',
      objective: '',
      audience: '',
      unit: '',
      area: '',
      departmentId: '',
      jobPositionId: '',
      appliesToAll: true,
      validityMonths: null,
      recyclingMonths: null,
      minWorkloadHours: null,
      alertDaysBefore: 30,
      active: true,
    };
  }
}

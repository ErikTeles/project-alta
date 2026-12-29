import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  Subject,
  catchError,
  debounceTime,
  distinctUntilChanged,
  merge,
  of,
  switchMap,
  tap,
} from 'rxjs';
import { ExpirationsService } from '../../services/expirations-service';
import {
  ExpirationFilter,
  ExpirationItem,
  ExpirationResponse,
  ExpirationStatus,
  ExpirationType,
} from '../../types/expiration';

interface ExpirationTab {
  type: ExpirationType;
  label: string;
  itemTitle: string;
  cardTitle: string;
}

const EMPTY_SUMMARY = {
  expired: 0,
  noRecord: 0,
  due30: 0,
  due60: 0,
  ok: 0,
};

@Component({
  selector: 'app-vencimentos',
  styleUrl: './vencimentos.css',
  templateUrl: './vencimentos.html',
})
export class Vencimentos {
  private readonly expirationsService = inject(ExpirationsService);

  private readonly search$ = new Subject<string>();
  private readonly reload$ = new Subject<void>();

  protected readonly pageSize = 20;
  protected readonly skeletonRows = [1, 2, 3, 4, 5];

  protected readonly tabs: ExpirationTab[] = [
    {
      type: 'TRAINING',
      label: 'Treinamentos',
      itemTitle: 'Treinamento',
      cardTitle: 'Equipe em dia por treinamento',
    },
    {
      type: 'EXAM',
      label: 'Exames',
      itemTitle: 'Exame',
      cardTitle: 'Equipe em dia por exame',
    },
    {
      type: 'ASO',
      label: 'ASOs',
      itemTitle: 'ASO',
      cardTitle: 'Equipe em dia por ASO',
    },
  ];

  protected readonly type = signal<ExpirationType>('TRAINING');
  protected readonly search = signal('');
  protected readonly status = signal<ExpirationFilter>('ALL');
  protected readonly page = signal(0);

  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly result = signal<ExpirationResponse | null>(null);

  protected readonly currentTab = computed(() => {
    const currentType = this.type();
    return this.tabs.find((tab) => tab.type === currentType) ?? this.tabs[0]!;
  });
  protected readonly summary = computed(() => this.result()?.summary ?? EMPTY_SUMMARY);
  protected readonly totalEmployees = computed(() => this.result()?.totalEmployees ?? 0);
  protected readonly items = computed<ExpirationItem[]>(() => this.result()?.content ?? []);
  protected readonly adherence = computed(() => this.result()?.adherence ?? []);
  protected readonly totalElements = computed(() => this.result()?.page.totalElements ?? 0);
  protected readonly totalPages = computed(() => this.result()?.page.totalPages ?? 0);

  protected readonly compliancePercentage = computed(() => {
    const total = this.totalEmployees();
    if (total === 0) {
      return 0;
    }
    return Math.round((this.summary().ok * 1000) / total) / 10;
  });

  protected readonly updatedAtLabel = computed(() => {
    const generatedAt = this.result()?.generatedAt;
    if (!generatedAt || !generatedAt.includes('T')) {
      return '';
    }
    return generatedAt.slice(11, 16);
  });

  protected readonly subtitle = computed(() => {
    const total = this.totalEmployees();
    const people = total === 1 ? 'colaborador' : 'colaboradores';
    const updated = this.updatedAtLabel();
    const updatedLabel = updated ? ` · atualizado às ${updated}` : '';
    return `${this.currentTab().label} de ${total} ${people}${updatedLabel}`;
  });

  protected readonly rangeStart = computed(() =>
    this.totalElements() === 0 ? 0 : this.page() * this.pageSize + 1,
  );
  protected readonly rangeEnd = computed(() =>
    Math.min((this.page() + 1) * this.pageSize, this.totalElements()),
  );

  protected readonly pageItems = computed<(number | null)[]>(() => {
    const total = this.totalPages();
    if (total <= 7) {
      return Array.from({ length: total }, (_, index) => index);
    }

    const current = this.page();
    const start = Math.max(1, Math.min(current - 1, total - 4));
    const end = Math.min(total - 2, Math.max(current + 1, 3));
    const items: (number | null)[] = [0];

    if (start > 1) {
      items.push(null);
    }
    for (let index = start; index <= end; index++) {
      items.push(index);
    }
    if (end < total - 2) {
      items.push(null);
    }

    items.push(total - 1);
    return items;
  });

  constructor() {
    merge(this.search$.pipe(debounceTime(300), distinctUntilChanged()), this.reload$)
      .pipe(switchMap(() => this.fetch()), takeUntilDestroyed())
      .subscribe();

    this.reload$.next();
  }

  protected selectType(type: ExpirationType): void {
    if (this.type() === type) {
      return;
    }

    this.type.set(type);
    this.status.set('ALL');
    this.page.set(0);
    this.reload$.next();
  }

  protected onSearch(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.search.set(value);
    this.page.set(0);
    this.search$.next(value.trim());
  }

  protected onStatusChange(event: Event): void {
    this.status.set((event.target as HTMLSelectElement).value as ExpirationFilter);
    this.page.set(0);
    this.reload$.next();
  }

  protected goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages() || page === this.page()) {
      return;
    }

    this.page.set(page);
    this.reload$.next();
  }

  protected selectPage(item: number | null): void {
    if (item !== null) {
      this.goToPage(item);
    }
  }

  protected pageItemLabel(item: number | null): string {
    return item === null ? '…' : String(item + 1);
  }

  protected pageItemAriaLabel(item: number | null): string | null {
    return item === null ? null : `Página ${item + 1}`;
  }

  protected retry(): void {
    this.reload$.next();
  }

  protected rowKey(item: ExpirationItem): string {
    return `${item.employeeId}:${item.requirementId}`;
  }

  protected initials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .map((part) => part[0])
      .join('')
      .slice(0, 2)
      .toUpperCase();
  }

  protected dueLabel(item: ExpirationItem): string {
    if (item.status === 'NO_RECORD') {
      return '—';
    }
    if (!item.expirationDate) {
      return 'Não expira';
    }

    const parts = item.expirationDate.split('-');
    if (parts.length !== 3) {
      return item.expirationDate;
    }
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }

  protected statusLabel(status: ExpirationStatus): string {
    const labels: Record<ExpirationStatus, string> = {
      EXPIRED: 'vencido',
      NO_RECORD: 'sem registro',
      DUE_30: 'em 30 dias',
      DUE_60: 'em 60 dias',
      OK: 'em dia',
    };
    return labels[status];
  }

  protected statusClass(status: ExpirationStatus): string {
    const classes: Record<ExpirationStatus, string> = {
      EXPIRED: 'b-danger',
      NO_RECORD: 'b-neutral',
      DUE_30: 'b-warn',
      DUE_60: 'b-warn-soft',
      OK: 'b-ok',
    };
    return classes[status];
  }

  private fetch() {
    const filter = this.status();

    this.loading.set(true);
    this.error.set(false);

    return this.expirationsService
      .list({
        type: this.type(),
        q: this.search().trim() || undefined,
        status: filter === 'ALL' ? undefined : filter,
        page: this.page(),
        size: this.pageSize,
      })
      .pipe(
        tap({
          next: (response) => {
            this.result.set(response);
            this.loading.set(false);
          },
          error: () => {
            this.error.set(true);
            this.loading.set(false);
          },
        }),
        catchError(() => of(null)),
      );
  }
}

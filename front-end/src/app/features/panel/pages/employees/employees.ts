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
import { EmployeesService } from '../../services/employees-service';
import { DepartmentOption } from '../../types/department-option';
import { EmployeeListSummary, EmployeePageResponse } from '../../types/employee-list';
import { EmployeeSituation, SituationFilter } from '../../types/employee-situation';
import { EmployeeSummary } from '../../types/employee-summary';
import { EmployeeCreateModal } from './components/employee-create-modal/employee-create-modal';

@Component({
  imports: [EmployeeCreateModal],
  selector: 'app-employees',
  styleUrl: './employees.css',
  templateUrl: './employees.html',
})
export class Employees {
  private readonly employeesService = inject(EmployeesService);

  private readonly search$ = new Subject<string>();
  private readonly reload$ = new Subject<void>();

  protected readonly pageSize = 20;
  protected readonly skeletonRows = [1, 2, 3, 4, 5];

  protected readonly search = signal('');
  protected readonly sectorId = signal('all');
  protected readonly situation = signal<SituationFilter>('ALL');
  protected readonly page = signal(0);

  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly result = signal<EmployeePageResponse | null>(null);
  protected readonly sectors = signal<DepartmentOption[]>([]);
  protected readonly createModalOpen = signal(false);
  protected readonly summary = signal<EmployeeListSummary>({ totalEmployees: 0, totalDepartments: 0 });

  protected readonly employees = computed<EmployeeSummary[]>(() => this.result()?.content ?? []);
  protected readonly totalElements = computed(() => this.result()?.page.totalElements ?? 0);
  protected readonly totalPages = computed(() => this.result()?.page.totalPages ?? 0);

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

    this.employeesService
      .departments()
      .pipe(takeUntilDestroyed())
      .subscribe({
        next: (departments) => this.sectors.set(departments.filter((item) => item.active)),
        error: () => this.sectors.set([]),
      });

    this.loadSummary();
    this.reload$.next();
  }

  protected openCreateModal(): void {
    this.createModalOpen.set(true);
  }

  protected closeCreateModal(): void {
    this.createModalOpen.set(false);
  }

  protected onEmployeeCreated(): void {
    this.createModalOpen.set(false);
    this.loadSummary();
    this.reload$.next();
  }

  protected onSearch(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.search.set(value);
    this.page.set(0);
    this.search$.next(value.trim());
  }

  protected onSectorChange(event: Event): void {
    this.sectorId.set((event.target as HTMLSelectElement).value);
    this.page.set(0);
    this.reload$.next();
  }

  protected onSituationChange(event: Event): void {
    this.situation.set((event.target as HTMLSelectElement).value as SituationFilter);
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
    this.loadSummary();
    this.reload$.next();
  }

  protected initials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .map((part) => part[0])
      .join('')
      .slice(0, 3);
  }

  protected situationLabel(situation: EmployeeSituation): string {
    const labels: Record<EmployeeSituation, string> = {
      OK: 'em dia',
      WARN: 'a vencer',
      DANGER: 'vencido',
      NONE: 'sem treinamento',
    };
    return labels[situation];
  }

  protected nextDueLabel(person: EmployeeSummary): string {
    if (!person.nextDueDate) {
      return '—';
    }

    const parts = person.nextDueDate.split('-');
    if (parts.length !== 3) {
      return person.nextDueDate;
    }

    const formatted = `${parts[2]}/${parts[1]}/${parts[0]}`;
    return person.nextDueTrainingName
      ? `${person.nextDueTrainingName} · ${formatted}`
      : formatted;
  }

  private fetch() {
    const situation = this.situation();

    this.loading.set(true);
    this.error.set(false);

    return this.employeesService
      .list({
        q: this.search().trim() || undefined,
        departmentId: this.sectorId() === 'all' ? undefined : this.sectorId(),
        situation: situation === 'ALL' ? undefined : situation,
        page: this.page(),
        size: this.pageSize,
        sort: 'name,asc',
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

  private loadSummary(): void {
    this.employeesService.summary().subscribe({
      next: (summary) => this.summary.set(summary),
      error: () => undefined,
    });
  }
}

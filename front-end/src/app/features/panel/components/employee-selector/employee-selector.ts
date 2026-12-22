import { Component, DestroyRef, computed, inject, input, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EmployeesService } from '../../services/employees-service';
import { EmployeeSelection } from '../../types/employee-selection';
import { EmployeeSummary } from '../../types/employee-summary';

@Component({
  imports: [],
  selector: 'app-employee-selector',
  styleUrl: './employee-selector.css',
  templateUrl: './employee-selector.html',
})
export class EmployeeSelector {
  private readonly employeesService = inject(EmployeesService);
  private readonly destroyRef = inject(DestroyRef);
  private searchTimer: ReturnType<typeof setTimeout> | null = null;
  private requestSequence = 0;

  readonly selected = input<EmployeeSelection[]>([]);
  readonly capacity = input<number | null>(null);
  readonly selectedChange = output<EmployeeSelection[]>();

  protected readonly employees = signal<EmployeeSelection[]>([]);
  protected readonly loading = signal(false);
  protected readonly error = signal(false);
  protected readonly search = signal('');

  protected readonly capacityReached = computed(() => {
    const capacity = this.capacity();
    return capacity !== null && this.selected().length >= capacity;
  });

  constructor() {
    this.loadEmployees('');
    this.destroyRef.onDestroy(() => {
      if (this.searchTimer) {
        clearTimeout(this.searchTimer);
      }
    });
  }

  protected onSearchInput(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.search.set(value);

    if (this.searchTimer) {
      clearTimeout(this.searchTimer);
    }
    this.searchTimer = setTimeout(() => this.loadEmployees(value.trim()), 300);
  }

  protected retry(): void {
    this.loadEmployees(this.search().trim());
  }

  protected isSelected(employeeId: string): boolean {
    return this.selected().some((item) => item.id === employeeId);
  }

  protected toggle(employee: EmployeeSelection): void {
    const current = this.selected();

    if (this.isSelected(employee.id)) {
      this.selectedChange.emit(current.filter((item) => item.id !== employee.id));
      return;
    }

    if (this.capacityReached()) {
      return;
    }

    this.selectedChange.emit([...current, { ...employee, active: true }]);
  }

  protected remove(employeeId: string): void {
    this.selectedChange.emit(this.selected().filter((item) => item.id !== employeeId));
  }

  private loadEmployees(query: string): void {
    const requestId = ++this.requestSequence;
    this.loading.set(true);
    this.error.set(false);

    this.employeesService
      .list({
        q: query || undefined,
        active: true,
        page: 0,
        size: 50,
        sort: 'name,asc',
      })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (page) => {
          if (requestId !== this.requestSequence) return;
          this.employees.set(page.content.map((employee) => this.toSelection(employee)));
          this.loading.set(false);
        },
        error: () => {
          if (requestId !== this.requestSequence) return;
          this.error.set(true);
          this.loading.set(false);
        },
      });
  }

  private toSelection(employee: EmployeeSummary): EmployeeSelection {
    return {
      id: employee.id,
      name: employee.name,
      active: true,
      detail: employee.department.name,
    };
  }
}

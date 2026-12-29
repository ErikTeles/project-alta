import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../../core/auth/auth-service';
import { EmployeesService } from '../../services/employees-service';
import { ScheduleEntriesService } from '../../services/schedule-entries-service';
import { ShiftsService } from '../../services/shifts-service';
import { EmployeeSelection } from '../../types/employee-selection';
import {
  ScheduleEntryResponse,
  ScheduleEntryType,
} from '../../types/schedule-entry';
import { ShiftResponse } from '../../types/shift';
import { ScheduleEntryModal } from './components/schedule-entry-modal/schedule-entry-modal';
import { ShiftManagementModal } from './components/shift-management-modal/shift-management-modal';

interface ScheduleDay {
  date: string;
  weekday: string;
  dayLabel: string;
  entries: ScheduleEntryResponse[];
}

const WEEKDAYS = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb', 'Dom'];

function formatDateValue(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
}

function parseDateValue(value: string): Date {
  const [year, month, day] = value.split('-').map(Number);
  return new Date(year ?? 1970, (month ?? 1) - 1, day ?? 1);
}

function startOfWeek(date: Date): Date {
  const copy = new Date(date.getFullYear(), date.getMonth(), date.getDate());
  const day = copy.getDay();
  const diff = day === 0 ? -6 : 1 - day;
  copy.setDate(copy.getDate() + diff);
  return copy;
}

function addDays(date: Date, days: number): Date {
  const copy = new Date(date.getFullYear(), date.getMonth(), date.getDate());
  copy.setDate(copy.getDate() + days);
  return copy;
}

@Component({
  imports: [ScheduleEntryModal, ShiftManagementModal],
  selector: 'app-escalas',
  styleUrl: './escalas.css',
  templateUrl: './escalas.html',
})
export class Escalas {
  private readonly employeesService = inject(EmployeesService);
  private readonly scheduleEntriesService = inject(ScheduleEntriesService);
  private readonly shiftsService = inject(ShiftsService);
  private readonly authService = inject(AuthService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly today = formatDateValue(new Date());

  protected readonly weekStart = signal(formatDateValue(startOfWeek(new Date())));
  protected readonly selectedEmployeeId = signal('');

  protected readonly employees = signal<EmployeeSelection[]>([]);
  protected readonly employeesLoading = signal(true);
  protected readonly employeesError = signal(false);

  protected readonly entries = signal<ScheduleEntryResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly actionError = signal('');

  protected readonly shifts = signal<ShiftResponse[]>([]);

  protected readonly entryModalOpen = signal(false);
  protected readonly editingEntry = signal<ScheduleEntryResponse | null>(null);
  protected readonly entryPresetDate = signal('');
  protected readonly shiftsModalOpen = signal(false);

  protected readonly selectedEmployee = computed(
    () => this.employees().find((employee) => employee.id === this.selectedEmployeeId()) ?? null,
  );

  protected readonly weekDays = computed<ScheduleDay[]>(() => {
    const start = parseDateValue(this.weekStart());
    const entriesByDate = new Map<string, ScheduleEntryResponse[]>();

    for (const entry of this.entries()) {
      const list = entriesByDate.get(entry.workDate) ?? [];
      list.push(entry);
      entriesByDate.set(entry.workDate, list);
    }

    return Array.from({ length: 7 }, (_, index) => {
      const date = addDays(start, index);
      const value = formatDateValue(date);
      const day = String(date.getDate()).padStart(2, '0');
      const month = String(date.getMonth() + 1).padStart(2, '0');
      return {
        date: value,
        weekday: WEEKDAYS[index] ?? '',
        dayLabel: `${day}/${month}`,
        entries: entriesByDate.get(value) ?? [],
      };
    });
  });

  protected readonly weekLabel = computed(() => {
    const start = parseDateValue(this.weekStart());
    const end = addDays(start, 6);
    const startLabel = `${String(start.getDate()).padStart(2, '0')}/${String(start.getMonth() + 1).padStart(2, '0')}`;
    const endLabel = `${String(end.getDate()).padStart(2, '0')}/${String(end.getMonth() + 1).padStart(2, '0')}/${end.getFullYear()}`;
    return `${startLabel} – ${endLabel}`;
  });

  protected readonly activeShiftOptions = computed(() => {
    const active = this.shifts().filter((shift) => shift.active);
    const editingShiftId = this.editingEntry()?.shiftId;
    const editingShift = editingShiftId
      ? this.shifts().find((shift) => shift.id === editingShiftId && !shift.active)
      : undefined;
    return editingShift ? [...active, editingShift] : active;
  });

  protected readonly canEdit = computed(() => {
    const role = this.authService.authenticatedUser()?.role;
    return role === 'ADMIN' || role === 'HR';
  });

  protected readonly canDelete = computed(
    () => this.authService.authenticatedUser()?.role === 'ADMIN',
  );

  constructor() {
    this.loadEmployees();
    this.loadShifts();
  }

  protected onEmployeeChange(event: Event): void {
    this.selectedEmployeeId.set((event.target as HTMLSelectElement).value);
    this.loadEntries();
  }

  protected previousWeek(): void {
    this.shiftWeek(-7);
  }

  protected nextWeek(): void {
    this.shiftWeek(7);
  }

  protected currentWeek(): void {
    const value = formatDateValue(startOfWeek(new Date()));
    if (this.weekStart() === value) {
      return;
    }
    this.weekStart.set(value);
    this.loadEntries();
  }

  protected openCreate(date?: string): void {
    if (!this.selectedEmployee() || !this.canEdit()) {
      return;
    }
    this.editingEntry.set(null);
    this.entryPresetDate.set(date ?? this.today);
    this.entryModalOpen.set(true);
  }

  protected openEdit(entry: ScheduleEntryResponse): void {
    this.editingEntry.set(entry);
    this.entryPresetDate.set(entry.workDate);
    this.entryModalOpen.set(true);
  }

  protected closeEntryModal(): void {
    this.entryModalOpen.set(false);
    this.editingEntry.set(null);
  }

  protected onEntrySaved(): void {
    this.closeEntryModal();
    this.loadEntries();
  }

  protected openShiftsModal(): void {
    this.shiftsModalOpen.set(true);
  }

  protected closeShiftsModal(): void {
    this.shiftsModalOpen.set(false);
  }

  protected onShiftsChanged(): void {
    this.loadShifts();
  }

  protected publish(entry: ScheduleEntryResponse): void {
    this.actionError.set('');
    this.scheduleEntriesService
      .publish(entry.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => this.loadEntries(),
        error: (error: HttpErrorResponse) => this.actionError.set(this.messageFor(error)),
      });
  }

  protected remove(entry: ScheduleEntryResponse): void {
    const label = `${entry.employeeName} em ${entry.workDate}`;
    if (!window.confirm(`Excluir o lançamento de ${label}?`)) {
      return;
    }

    this.actionError.set('');
    this.scheduleEntriesService
      .delete(entry.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => this.loadEntries(),
        error: (error: HttpErrorResponse) => this.actionError.set(this.messageFor(error)),
      });
  }

  protected typeLabel(type: ScheduleEntryType): string {
    const labels: Record<ScheduleEntryType, string> = {
      WORK: 'Trabalho',
      DAY_OFF: 'Folga',
      VACATION: 'Férias',
      LEAVE: 'Afastamento',
    };
    return labels[type];
  }

  protected typeClass(type: ScheduleEntryType): string {
    const classes: Record<ScheduleEntryType, string> = {
      WORK: 'b-work',
      DAY_OFF: 'b-off',
      VACATION: 'b-vacation',
      LEAVE: 'b-leave',
    };
    return classes[type];
  }

  protected shiftLabel(entry: ScheduleEntryResponse): string {
    if (entry.entryType !== 'WORK') {
      return '';
    }
    const shift = this.shifts().find((item) => item.id === entry.shiftId);
    if (!shift) {
      return entry.shiftName ?? '';
    }
    return `${shift.name} · ${shift.startTime.slice(0, 5)}–${shift.endTime.slice(0, 5)}`;
  }

  protected dismissActionError(): void {
    this.actionError.set('');
  }

  private shiftWeek(days: number): void {
    const next = addDays(parseDateValue(this.weekStart()), days);
    this.weekStart.set(formatDateValue(next));
    this.loadEntries();
  }

  private loadEmployees(): void {
    this.employeesLoading.set(true);
    this.employeesError.set(false);

    this.employeesService
      .list({ active: true, page: 0, size: 100, sort: 'name,asc' })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (page) => {
          const list: EmployeeSelection[] = page.content.map((employee) => ({
            id: employee.id,
            name: employee.name,
            active: true,
            detail: employee.department.name,
          }));
          this.employees.set(list);
          this.employeesLoading.set(false);

          if (!this.selectedEmployeeId() && list.length > 0) {
            this.selectedEmployeeId.set(list[0]!.id);
          }
          this.loadEntries();
        },
        error: () => {
          this.employeesError.set(true);
          this.employeesLoading.set(false);
          this.loading.set(false);
        },
      });
  }

  private loadShifts(): void {
    this.shiftsService
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (items) => this.shifts.set(items),
        error: () => this.shifts.set([]),
      });
  }

  private loadEntries(): void {
    const employeeId = this.selectedEmployeeId();
    if (!employeeId) {
      this.entries.set([]);
      this.loading.set(false);
      return;
    }

    this.loading.set(true);
    this.error.set(false);

    this.scheduleEntriesService
      .list({ weekStart: this.weekStart(), employeeId })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (items) => {
          this.entries.set(items);
          this.loading.set(false);
        },
        error: () => {
          this.error.set(true);
          this.loading.set(false);
        },
      });
  }

  private messageFor(error: HttpErrorResponse): string {
    const backendMessage = this.backendMessage(error);

    if (error.status === 400 || error.status === 409 || error.status === 422) {
      return backendMessage ?? 'Não foi possível concluir a operação com os dados informados.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Lançamento não encontrado.';
    }

    if (error.status === 403) {
      return backendMessage ?? 'Você não tem permissão para realizar esta ação.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível concluir a operação agora. Tente novamente.';
  }

  private backendMessage(error: HttpErrorResponse): string | null {
    const body = error.error;
    if (typeof body === 'string' && body.trim()) {
      return body;
    }
    if (body && typeof body === 'object') {
      if ('detail' in body) {
        const detail = (body as { detail?: unknown }).detail;
        if (typeof detail === 'string' && detail.trim()) {
          return detail;
        }
      }
      if ('message' in body) {
        const message = (body as { message?: unknown }).message;
        if (typeof message === 'string' && message.trim()) {
          return message;
        }
      }
      if ('errors' in body && Array.isArray(body.errors) && body.errors.length > 0) {
        const first = body.errors[0] as { message?: unknown } | null;
        if (typeof first?.message === 'string' && first.message.trim()) {
          return first.message;
        }
      }
    }
    return null;
  }
}

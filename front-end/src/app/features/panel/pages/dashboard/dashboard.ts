import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../../../core/auth/auth-service';
import { AttendanceService } from '../../services/attendance-service';
import { EmployeesService } from '../../services/employees-service';
import { TrainingSessionsService } from '../../services/training-sessions-service';
import { AttendanceSummary } from '../../types/attendance-summary';
import { EmployeeSituation } from '../../types/employee-situation';
import { EmployeeSummary } from '../../types/employee-summary';
import { TrainingSessionSummary } from '../../types/training-session';

interface WeekDaySummary {
  date: string;
  label: string;
  isToday: boolean;
  sessions: TrainingSessionSummary[];
}

@Component({
  imports: [RouterLink],
  selector: 'app-dashboard',
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css',
})
export class Dashboard {
  private readonly authService = inject(AuthService);
  private readonly trainingSessionsService = inject(TrainingSessionsService);
  private readonly employeesService = inject(EmployeesService);
  private readonly attendanceService = inject(AttendanceService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly today = new Date();
  private readonly weekdays = ['Seg', 'Ter', 'Qua', 'Qui', 'Sex'];
  private readonly months = [
    'janeiro',
    'fevereiro',
    'março',
    'abril',
    'maio',
    'junho',
    'julho',
    'agosto',
    'setembro',
    'outubro',
    'novembro',
    'dezembro',
  ];

  protected readonly weekSessions = signal<TrainingSessionSummary[]>([]);
  protected readonly sessionsLoading = signal(true);
  protected readonly sessionsError = signal(false);

  protected readonly attendance = signal<AttendanceSummary | null>(null);
  protected readonly attendanceLoading = signal(true);
  protected readonly attendanceError = signal(false);

  protected readonly warnCount = signal(0);
  protected readonly dangerCount = signal(0);
  protected readonly dueEmployees = signal<EmployeeSummary[]>([]);
  protected readonly dueLoading = signal(true);
  protected readonly dueError = signal(false);

  protected readonly greeting = computed(() => {
    const hour = new Date().getHours();
    if (hour < 12) return 'Bom dia';
    if (hour < 18) return 'Boa tarde';
    return 'Boa noite';
  });

  protected readonly userName = computed(() => {
    const name = this.authService.authenticatedUser()?.name?.trim() ?? '';
    return name.split(/\s+/)[0] || 'Gestor';
  });

  protected readonly weekRangeLabel = computed(() => this.formatDateRange());
  protected readonly weekLabel = computed(
    () => `Semana ${this.isoWeekNumber(this.today)} · ${this.weekRangeLabel()}`,
  );

  protected readonly weekDays = computed<WeekDaySummary[]>(() => {
    const monday = this.startOfWeek(this.today);
    const todayString = this.toDateString(this.today);

    return this.weekdays.map((weekday, index) => {
      const date = this.addDays(monday, index);
      const dateString = this.toDateString(date);

      return {
        date: dateString,
        label: `${weekday} ${String(date.getDate()).padStart(2, '0')}`,
        isToday: dateString === todayString,
        sessions: this.weekSessions()
          .filter((session) => session.date === dateString)
          .sort((a, b) => a.startTime.localeCompare(b.startTime)),
      };
    });
  });

  protected readonly attendanceDelta = computed(() => {
    const current = this.attendance()?.rate;
    const previous = this.attendance()?.previousRate;
    if (current === null || current === undefined || previous === null || previous === undefined) {
      return null;
    }
    return current - previous;
  });

  protected readonly attendanceDeltaAbsolute = computed(() =>
    Math.abs(this.attendanceDelta() ?? 0),
  );

  constructor() {
    this.loadWeekSessions();
    this.loadAttendance();
    this.loadDue();
  }

  protected retrySessions(): void {
    this.loadWeekSessions();
  }

  protected retryAttendance(): void {
    this.loadAttendance();
  }

  protected retryDue(): void {
    this.loadDue();
  }

  protected formatTime(time: string | null): string {
    return time?.slice(0, 5) ?? '';
  }

  protected sessionMeta(session: TrainingSessionSummary): string {
    const location = session.location || 'Local não definido';
    const count = session.participants.length;
    return `${location} · ${session.workload} h · ${count} ${count === 1 ? 'pessoa' : 'pessoas'}`;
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

  protected dueSubtitle(person: EmployeeSummary): string {
    return `${person.nextDueTrainingName ?? 'Treinamento'} · ${person.department.name}`;
  }

  protected situationLabel(person: EmployeeSummary): string {
    if (person.situation === 'DANGER') {
      return 'vencido';
    }
    if (person.situation === 'WARN') {
      const days = this.daysUntil(person.nextDueDate);
      if (days === null) return 'a vencer';
      if (days <= 0) return days === 0 ? 'hoje' : 'vencido';
      return `${days} ${days === 1 ? 'dia' : 'dias'}`;
    }
    if (person.situation === 'OK') {
      return 'em dia';
    }
    return '—';
  }

  protected situationClass(situation: EmployeeSituation): string {
    const classes: Record<EmployeeSituation, string> = {
      DANGER: 'b-danger',
      WARN: 'b-warn',
      OK: 'b-ok',
      NONE: 'b-neutral',
    };
    return classes[situation];
  }

  private loadWeekSessions(): void {
    const monday = this.startOfWeek(this.today);
    const friday = this.addDays(monday, 4);

    this.sessionsLoading.set(true);
    this.sessionsError.set(false);

    this.trainingSessionsService
      .listByPeriod(this.toDateString(monday), this.toDateString(friday))
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (sessions) => {
          this.weekSessions.set(
            sessions.filter((session) => session.status !== 'CANCELLED'),
          );
          this.sessionsLoading.set(false);
        },
        error: () => {
          this.sessionsError.set(true);
          this.sessionsLoading.set(false);
        },
      });
  }

  private loadAttendance(): void {
    const from = this.addDays(this.today, -29);

    this.attendanceLoading.set(true);
    this.attendanceError.set(false);

    this.attendanceService
      .summary(this.toDateString(from), this.toDateString(this.today))
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (summary) => {
          this.attendance.set(summary);
          this.attendanceLoading.set(false);
        },
        error: () => {
          this.attendanceError.set(true);
          this.attendanceLoading.set(false);
        },
      });
  }

  private loadDue(): void {
    this.dueLoading.set(true);
    this.dueError.set(false);

    forkJoin({
      warn: this.employeesService.list({
        situation: 'WARN',
        page: 0,
        size: 1,
        sort: 'nextDue,asc',
      }),
      danger: this.employeesService.list({
        situation: 'DANGER',
        page: 0,
        size: 1,
        sort: 'nextDue,asc',
      }),
      due: this.employeesService.list({
        page: 0,
        size: 4,
        sort: 'nextDue,asc',
      }),
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ warn, danger, due }) => {
          this.warnCount.set(warn.page.totalElements);
          this.dangerCount.set(danger.page.totalElements);
          this.dueEmployees.set(
            due.content.filter((person) => person.situation !== 'NONE' && person.nextDueDate),
          );
          this.dueLoading.set(false);
        },
        error: () => {
          this.dueError.set(true);
          this.dueLoading.set(false);
        },
      });
  }

  private formatDateRange(): string {
    const monday = this.startOfWeek(this.today);
    const friday = this.addDays(monday, 4);
    const startDay = String(monday.getDate()).padStart(2, '0');
    const endDay = String(friday.getDate()).padStart(2, '0');
    const startMonth = this.months[monday.getMonth()];
    const endMonth = this.months[friday.getMonth()];

    if (monday.getMonth() === friday.getMonth() && monday.getFullYear() === friday.getFullYear()) {
      return `${startDay} a ${endDay} de ${startMonth}`;
    }
    return `${startDay} de ${startMonth} a ${endDay} de ${endMonth}`;
  }

  private isoWeekNumber(date: Date): number {
    const utc = new Date(Date.UTC(date.getFullYear(), date.getMonth(), date.getDate()));
    const dayNumber = utc.getUTCDay() || 7;
    utc.setUTCDate(utc.getUTCDate() + 4 - dayNumber);
    const yearStart = new Date(Date.UTC(utc.getUTCFullYear(), 0, 1));
    return Math.ceil(((utc.getTime() - yearStart.getTime()) / 86400000 + 1) / 7);
  }

  private daysUntil(date: string | null): number | null {
    if (!date) {
      return null;
    }
    const parts = date.split('-');
    if (parts.length !== 3) {
      return null;
    }
    const due = Date.UTC(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
    const today = Date.UTC(
      this.today.getFullYear(),
      this.today.getMonth(),
      this.today.getDate(),
    );
    return Math.round((due - today) / 86400000);
  }

  private startOfWeek(date: Date): Date {
    const result = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    const day = result.getDay();
    const diff = day === 0 ? -6 : 1 - day;
    result.setDate(result.getDate() + diff);
    return result;
  }

  private addDays(date: Date, days: number): Date {
    const result = new Date(date);
    result.setDate(result.getDate() + days);
    return result;
  }

  private toDateString(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }
}

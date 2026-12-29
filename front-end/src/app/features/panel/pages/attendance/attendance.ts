import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AttendanceService } from '../../services/attendance-service';
import { TrainingSessionsService } from '../../services/training-sessions-service';
import { AttendanceSummary } from '../../types/attendance-summary';
import {
  EmployeeTrainingStatus,
  ParticipantRef,
  TrainingSessionSummary,
  TrainingStatus,
} from '../../types/training-session';

type PresenceFilter = 'all' | 'missing';

@Component({
  selector: 'app-attendance',
  templateUrl: './attendance.html',
  styleUrl: './attendance.css',
})
export class Attendance {
  private readonly trainingSessionsService = inject(TrainingSessionsService);
  private readonly attendanceService = inject(AttendanceService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly sessions = signal<TrainingSessionSummary[]>([]);
  protected readonly selectedSessionId = signal<string | null>(null);
  protected readonly sessionsLoading = signal(true);
  protected readonly sessionsError = signal(false);

  protected readonly summary = signal<AttendanceSummary | null>(null);
  protected readonly summaryLoading = signal(true);
  protected readonly summaryError = signal(false);

  protected readonly filter = signal<PresenceFilter>('all');
  protected readonly updatingEmployeeId = signal<string | null>(null);
  protected readonly closing = signal(false);
  protected readonly actionError = signal('');

  protected readonly selectedSession = computed(
    () => this.sessions().find((session) => session.id === this.selectedSessionId()) ?? null,
  );
  protected readonly participants = computed(() => this.selectedSession()?.participants ?? []);
  protected readonly totalCount = computed(() => this.participants().length);
  protected readonly presentCount = computed(
    () => this.participants().filter((participant) => participant.status === 'COMPLETED').length,
  );
  protected readonly progress = computed(() => {
    const total = this.totalCount();
    return total === 0 ? 0 : Math.round((this.presentCount() / total) * 100);
  });
  protected readonly filteredParticipants = computed(() => {
    if (this.filter() === 'all') {
      return this.participants();
    }
    return this.participants().filter((participant) => participant.status !== 'COMPLETED');
  });
  protected readonly sessionClosed = computed(
    () => this.selectedSession()?.status === 'EXECUTED',
  );

  constructor() {
    this.loadSessions();
    this.loadSummary();
  }

  protected retrySessions(): void {
    this.loadSessions();
  }

  protected retrySummary(): void {
    this.loadSummary();
  }

  protected onSessionChange(event: Event): void {
    this.selectedSessionId.set((event.target as HTMLSelectElement).value);
    this.filter.set('all');
    this.actionError.set('');
  }

  protected toggleAttendance(participant: ParticipantRef): void {
    const session = this.selectedSession();
    if (!session || this.sessionClosed() || this.updatingEmployeeId() !== null) {
      return;
    }

    const present = participant.status !== 'COMPLETED';
    this.updatingEmployeeId.set(participant.employeeId);
    this.actionError.set('');

    this.trainingSessionsService
      .updateAttendance(session.id, participant.employeeId, present)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updated) => {
          this.replaceSession(updated);
          this.updatingEmployeeId.set(null);
        },
        error: () => {
          this.actionError.set('Não foi possível atualizar a presença. Tente novamente.');
          this.updatingEmployeeId.set(null);
        },
      });
  }

  protected closeSession(): void {
    const session = this.selectedSession();
    if (!session || this.sessionClosed() || this.closing()) {
      return;
    }

    this.closing.set(true);
    this.actionError.set('');

    this.trainingSessionsService
      .close(session.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (updated) => {
          this.replaceSession(updated);
          this.closing.set(false);
          this.loadSummary();
        },
        error: () => {
          this.actionError.set('Não foi possível encerrar a turma. Tente novamente.');
          this.closing.set(false);
        },
      });
  }

  protected formatTime(time: string | null): string {
    return time?.slice(0, 5) ?? '';
  }

  protected sessionDateLabel(session: TrainingSessionSummary): string {
    const parts = session.date.split('-');
    if (parts.length !== 3) {
      return session.date;
    }

    const date = new Date(Number(parts[0]), Number(parts[1]) - 1, Number(parts[2]));
    const weekdays = ['Dom', 'Seg', 'Ter', 'Qua', 'Qui', 'Sex', 'Sáb'];
    const months = [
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

    return `${weekdays[date.getDay()]}, ${parts[2]} de ${months[date.getMonth()]}`;
  }

  protected sessionMeta(session: TrainingSessionSummary): string {
    const location = session.location || 'Local não definido';
    const instructors = session.instructors.map((instructor) => instructor.name).join(', ');
    return instructors
      ? `${location} · ${session.workload} h · ${instructors}`
      : `${location} · ${session.workload} h`;
  }

  protected sessionOptionLabel(session: TrainingSessionSummary): string {
    const parts = session.date.split('-');
    const dateLabel = parts.length === 3 ? `${parts[2]}/${parts[1]}` : session.date;
    const location = session.location ? ` · ${session.location}` : '';
    return `${session.training.name} · ${dateLabel} ${this.formatTime(session.startTime)} · ${session.workload} h${location}`;
  }

  protected statusLabel(status: TrainingStatus): string {
    const labels: Record<TrainingStatus, string> = {
      SCHEDULED: 'em andamento',
      PENDING: 'pendente',
      EXECUTED: 'encerrada',
      CANCELLED: 'cancelada',
    };
    return labels[status];
  }

  protected statusClass(status: TrainingStatus): string {
    const classes: Record<TrainingStatus, string> = {
      SCHEDULED: 'b-ok',
      PENDING: 'b-warn',
      EXECUTED: 'b-neutral',
      CANCELLED: 'b-danger',
    };
    return classes[status];
  }

  protected participantLabel(participant: ParticipantRef): string {
    const labels: Record<EmployeeTrainingStatus, string> = {
      COMPLETED: this.attendanceTime(participant.attendanceAt) || 'presente',
      FAILED: 'ausente',
      SCHEDULED: 'pendente',
      CANCELLED: 'cancelado',
    };
    return labels[participant.status];
  }

  protected participantClass(participant: ParticipantRef): string {
    const classes: Record<EmployeeTrainingStatus, string> = {
      COMPLETED: 'b-ok',
      FAILED: 'b-danger',
      SCHEDULED: 'b-neutral',
      CANCELLED: 'b-neutral',
    };
    return classes[participant.status];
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

  private loadSessions(): void {
    const today = new Date();
    const start = this.addDays(today, -7);

    this.sessionsLoading.set(true);
    this.sessionsError.set(false);

    this.trainingSessionsService
      .listByPeriod(this.toDateString(start), this.toDateString(today))
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (sessions) => {
          const available = sessions
            .filter((session) => session.status !== 'CANCELLED')
            .sort(
              (a, b) =>
                b.date.localeCompare(a.date) || a.startTime.localeCompare(b.startTime),
            );
          this.sessions.set(available);

          const currentId = this.selectedSessionId();
          if (!currentId || !available.some((session) => session.id === currentId)) {
            this.selectedSessionId.set(available[0]?.id ?? null);
          }

          this.sessionsLoading.set(false);
        },
        error: () => {
          this.sessionsError.set(true);
          this.sessionsLoading.set(false);
        },
      });
  }

  private loadSummary(): void {
    const today = new Date();
    const from = this.addDays(today, -29);

    this.summaryLoading.set(true);
    this.summaryError.set(false);

    this.attendanceService
      .summary(this.toDateString(from), this.toDateString(today))
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (summary) => {
          this.summary.set(summary);
          this.summaryLoading.set(false);
        },
        error: () => {
          this.summaryError.set(true);
          this.summaryLoading.set(false);
        },
      });
  }

  private replaceSession(updated: TrainingSessionSummary): void {
    this.sessions.update((sessions) =>
      sessions.map((session) => (session.id === updated.id ? updated : session)),
    );
  }

  private attendanceTime(value: string | null): string {
    if (!value || !value.includes('T')) {
      return '';
    }
    return value.slice(11, 16);
  }

  private toDateString(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private addDays(date: Date, days: number): Date {
    const result = new Date(date);
    result.setDate(result.getDate() + days);
    return result;
  }
}

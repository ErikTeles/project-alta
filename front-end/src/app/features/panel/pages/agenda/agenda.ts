import { Component, ViewChild, inject, signal } from '@angular/core';
import {
  CalendarOptions,
  DatesSetInfo,
  EventClickInfo,
  EventInput,
  FullCalendarComponent,
  FullCalendarModule,
} from '@fullcalendar/angular';
import interactionPlugin from '@fullcalendar/angular/interaction';
import ptBrLocale from '@fullcalendar/angular/locales/pt-br';
import themePlugin from '@fullcalendar/angular/themes/monarch';
import timeGridPlugin from '@fullcalendar/angular/timegrid';
import { TrainingSessionsService } from '../../services/training-sessions-service';
import { TrainingSessionSummary } from '../../types/training-session';
import { TrainingSessionCreateModal } from './components/training-session-create-modal/training-session-create-modal';
import { TrainingSessionParticipantsModal } from './components/training-session-participants-modal/training-session-participants-modal';

@Component({
  imports: [FullCalendarModule, TrainingSessionCreateModal, TrainingSessionParticipantsModal],
  selector: 'app-agenda',
  styleUrl: './agenda.css',
  templateUrl: './agenda.html',
})
export class Agenda {
  private readonly trainingSessionsService = inject(TrainingSessionsService);

  @ViewChild('calendar') calendarComponent?: FullCalendarComponent;

  protected readonly events = signal<EventInput[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly createModalOpen = signal(false);
  protected readonly participantsModalOpen = signal(false);
  protected readonly participantsSession = signal<TrainingSessionSummary | null>(null);
  protected readonly selectedSession = signal<TrainingSessionSummary | null>(null);

  protected readonly createInitialDate = signal<string>('');
  protected readonly createInitialStartTime = signal<string>('');
  protected readonly createInitialEndTime = signal<string>('');

  private currentRange: { start: string; end: string } | null = null;

  protected readonly calendarOptions: CalendarOptions = {
    plugins: [themePlugin, timeGridPlugin, interactionPlugin],
    initialView: 'timeGridWeek',
    headerToolbar: {
      left: 'prev,next today',
      center: 'title',
      right: 'timeGridWeek,timeGridDay',
    },
    locale: ptBrLocale,
    timeZone: 'local',
    allDaySlot: false,
    weekends: false,
    slotMinTime: '06:00:00',
    slotMaxTime: '22:00:00',
    nowIndicator: true,
    selectable: true,
    selectMirror: true,
    datesSet: (arg) => this.onDatesSet(arg),
    eventClick: (arg) => this.onEventClick(arg),
    select: (arg) => this.onSelect(arg),
  };

  protected openCreateModal(): void {
    this.createInitialDate.set('');
    this.createInitialStartTime.set('');
    this.createInitialEndTime.set('');
    this.createModalOpen.set(true);
  }

  protected closeCreateModal(): void {
    this.createModalOpen.set(false);
    this.calendarComponent?.getApi().unselect();
  }

  protected onSessionCreated(): void {
    this.createModalOpen.set(false);
    this.calendarComponent?.getApi().unselect();
    this.reload();
  }

  protected openParticipantsModal(): void {
    const session = this.selectedSession();
    if (!session) return;
    this.participantsSession.set(session);
    this.participantsModalOpen.set(true);
  }

  protected closeParticipantsModal(): void {
    this.participantsModalOpen.set(false);
    this.participantsSession.set(null);
  }

  protected onParticipantsUpdated(updated: TrainingSessionSummary): void {
    this.participantsModalOpen.set(false);
    this.participantsSession.set(null);
    this.selectedSession.set(updated);
    this.reload();
  }

  protected closeDetail(): void {
    this.selectedSession.set(null);
  }

  protected retry(): void {
    this.reload();
  }

  protected statusLabel(status: string): string {
    const labels: Record<string, string> = {
      SCHEDULED: 'Agendado',
      PENDING: 'Pendente',
      EXECUTED: 'Realizado',
      CANCELLED: 'Cancelado',
    };
    return labels[status] ?? status;
  }

  protected statusClass(status: string): string {
    const classes: Record<string, string> = {
      SCHEDULED: 'b-accent',
      PENDING: 'b-warn',
      EXECUTED: 'b-ok',
      CANCELLED: 'b-danger',
    };
    return classes[status] ?? 'b-neutral';
  }

  protected formatDate(date: string): string {
    const parts = date.split('-');
    if (parts.length !== 3) return date;
    return `${parts[2]}/${parts[1]}/${parts[0]}`;
  }

  protected formatTime(time: string): string {
    return time?.slice(0, 5) ?? '';
  }

  private onDatesSet(arg: DatesSetInfo): void {
    this.currentRange = {
      start: this.toDateString(arg.start),
      end: this.toDateString(this.addDays(arg.end, -1)),
    };
    this.reload();
  }

  private onEventClick(arg: EventClickInfo): void {
    const session = arg.event.extendedProps['session'] as TrainingSessionSummary | undefined;
    if (session) {
      this.selectedSession.set(session);
    }
  }

  private onSelect(arg: { start: Date; end: Date; startStr: string; endStr: string }): void {
    this.createInitialDate.set(this.toDateString(arg.start));
    this.createInitialStartTime.set(this.toTimeString(arg.start));
    this.createInitialEndTime.set(this.toTimeString(arg.end));
    this.createModalOpen.set(true);
  }

  private reload(): void {
    if (!this.currentRange) return;

    this.loading.set(true);
    this.error.set(false);

    this.trainingSessionsService.listByPeriod(this.currentRange.start, this.currentRange.end).subscribe({
      next: (sessions) => {
        this.events.set(sessions.map((session) => this.toEvent(session)));
        this.syncSelectedSession(sessions);
        this.loading.set(false);
      },
      error: () => {
        this.error.set(true);
        this.loading.set(false);
      },
    });
  }

  private syncSelectedSession(sessions: TrainingSessionSummary[]): void {
    const selected = this.selectedSession();
    if (!selected) return;
    const updated = sessions.find((item) => item.id === selected.id) ?? null;
    this.selectedSession.set(updated);
  }

  private toEvent(session: TrainingSessionSummary): EventInput {
    return {
      id: session.id,
      title: session.training.name,
      start: `${session.date}T${session.startTime}`,
      end: `${session.date}T${session.endTime}`,
      extendedProps: { session },
    };
  }

  private toDateString(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private toTimeString(date: Date): string {
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${hours}:${minutes}`;
  }

  private addDays(date: Date, days: number): Date {
    const result = new Date(date);
    result.setDate(result.getDate() + days);
    return result;
  }
}

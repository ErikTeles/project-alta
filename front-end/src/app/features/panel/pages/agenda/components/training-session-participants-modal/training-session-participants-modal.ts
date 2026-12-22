import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import { EmployeeSelector } from '../../../../components/employee-selector/employee-selector';
import { Modal } from '../../../../components/modal/modal';
import { TrainingSessionsService } from '../../../../services/training-sessions-service';
import { EmployeeSelection } from '../../../../types/employee-selection';
import { TrainingSessionSummary } from '../../../../types/training-session';

@Component({
  imports: [Modal, EmployeeSelector, FormsModule],
  selector: 'app-training-session-participants-modal',
  styleUrl: './training-session-participants-modal.css',
  templateUrl: './training-session-participants-modal.html',
})
export class TrainingSessionParticipantsModal {
  private readonly trainingSessionsService = inject(TrainingSessionsService);

  readonly open = input(false);
  readonly session = input<TrainingSessionSummary | null>(null);

  readonly closed = output<void>();
  readonly updated = output<TrainingSessionSummary>();

  protected readonly selectedEmployees = signal<EmployeeSelection[]>([]);
  protected readonly saving = signal(false);
  protected readonly submitError = signal('');

  constructor() {
    effect(() => {
      if (this.open()) {
        const session = this.session();
        untracked(() => {
          this.selectedEmployees.set(
            (session?.participants ?? []).map((participant) => ({
              id: participant.employeeId,
              name: participant.name,
              active: participant.active,
            })),
          );
          this.submitError.set('');
        });
      }
    });
  }

  protected requestClose(): void {
    if (this.saving()) {
      return;
    }
    this.close();
  }

  protected submit(): void {
    const session = this.session();
    if (!session) {
      return;
    }

    const capacity = session.capacity;
    if (capacity !== null && this.selectedEmployees().length > capacity) {
      this.submitError.set(
        `A quantidade de colaboradores selecionados excede a capacidade da turma (${capacity}).`,
      );
      return;
    }

    this.saving.set(true);
    this.submitError.set('');

    const employeeIds = this.selectedEmployees().map((employee) => employee.id);

    this.trainingSessionsService
      .updateParticipants(session.id, employeeIds)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (updated) => {
          this.reset();
          this.updated.emit(updated);
        },
        error: (error: HttpErrorResponse) => {
          this.submitError.set(this.messageFor(error));
        },
      });
  }

  private close(): void {
    this.reset();
    this.closed.emit();
  }

  private reset(): void {
    this.selectedEmployees.set([]);
    this.submitError.set('');
  }

  private messageFor(error: HttpErrorResponse): string {
    const backendMessage = this.backendMessage(error);

    if (error.status === 400 || error.status === 422) {
      return backendMessage ?? 'Verifique os dados informados e tente novamente.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Sessão ou colaborador não encontrado.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível atualizar os colaboradores da turma.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível atualizar os colaboradores agora. Tente novamente.';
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

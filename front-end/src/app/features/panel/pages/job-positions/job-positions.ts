import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../../core/auth/auth-service';
import { JobPositionsService } from '../../services/job-positions-service';
import { JobPositionOption } from '../../types/job-position-option';
import { JobPositionModal } from './components/job-position-modal/job-position-modal';

@Component({
  imports: [JobPositionModal],
  selector: 'app-job-positions',
  styleUrl: './job-positions.css',
  templateUrl: './job-positions.html',
})
export class JobPositions {
  private readonly jobPositionsService = inject(JobPositionsService);
  private readonly authService = inject(AuthService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly skeletonCards = [1, 2, 3, 4, 5, 6];

  protected readonly search = signal('');
  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly actionError = signal('');
  protected readonly deletingId = signal<string | null>(null);
  protected readonly jobPositions = signal<JobPositionOption[]>([]);
  protected readonly modalOpen = signal(false);
  protected readonly editingJobPosition = signal<JobPositionOption | null>(null);

  protected readonly canEdit = computed(
    () => this.authService.authenticatedUser()?.role === 'ADMIN',
  );

  protected readonly totalElements = computed(() => this.jobPositions().length);

  protected readonly visibleJobPositions = computed(() => {
    const term = this.search().trim().toLocaleLowerCase('pt-BR');
    return this.jobPositions().filter(
      (jobPosition) =>
        !term || jobPosition.name.toLocaleLowerCase('pt-BR').includes(term),
    );
  });

  constructor() {
    this.reload();
  }

  protected openCreateModal(): void {
    this.editingJobPosition.set(null);
    this.modalOpen.set(true);
  }

  protected openEditModal(jobPosition: JobPositionOption): void {
    this.editingJobPosition.set(jobPosition);
    this.modalOpen.set(true);
  }

  protected closeModal(): void {
    this.modalOpen.set(false);
    this.editingJobPosition.set(null);
  }

  protected onSaved(): void {
    this.closeModal();
    this.reload();
  }

  protected onSearch(event: Event): void {
    this.search.set((event.target as HTMLInputElement).value);
  }

  protected clearFilters(): void {
    this.search.set('');
  }

  protected retry(): void {
    this.reload();
  }

  protected dismissActionError(): void {
    this.actionError.set('');
  }

  protected remove(jobPosition: JobPositionOption): void {
    if (!window.confirm(`Excluir o cargo "${jobPosition.name}"?`)) {
      return;
    }

    this.actionError.set('');
    this.deletingId.set(jobPosition.id);

    this.jobPositionsService
      .delete(jobPosition.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.deletingId.set(null);
          this.reload();
        },
        error: (error: HttpErrorResponse) => {
          this.deletingId.set(null);
          this.actionError.set(this.messageFor(error));
        },
      });
  }

  private reload(): void {
    this.loading.set(true);
    this.error.set(false);

    this.jobPositionsService
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (items) => {
          this.jobPositions.set(items);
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
      return backendMessage ?? 'Não foi possível excluir o cargo com os dados informados.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Cargo não encontrado.';
    }

    if (error.status === 403) {
      return backendMessage ?? 'Você não tem permissão para realizar esta ação.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível excluir o cargo agora. Tente novamente.';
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

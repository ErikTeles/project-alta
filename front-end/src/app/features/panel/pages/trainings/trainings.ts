import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { TrainingsService } from '../../services/trainings-service';
import { TrainingResponse } from '../../types/training';
import { TrainingCreateModal } from './components/training-create-modal/training-create-modal';

type StatusFilter = 'ALL' | 'ACTIVE' | 'INACTIVE';

@Component({
  imports: [TrainingCreateModal],
  selector: 'app-trainings',
  styleUrl: './trainings.css',
  templateUrl: './trainings.html',
})
export class Trainings {
  private readonly trainingsService = inject(TrainingsService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly skeletonCards = [1, 2, 3, 4, 5, 6];

  protected readonly search = signal('');
  protected readonly status = signal<StatusFilter>('ALL');
  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly trainings = signal<TrainingResponse[]>([]);
  protected readonly createModalOpen = signal(false);

  protected readonly totalElements = computed(() => this.trainings().length);
  protected readonly visibleTrainings = computed(() => {
    const term = this.search().trim().toLocaleLowerCase('pt-BR');
    const status = this.status();

    return this.trainings().filter((training) => {
      if (status === 'ACTIVE' && !training.active) return false;
      if (status === 'INACTIVE' && training.active) return false;
      return !term || training.name.toLocaleLowerCase('pt-BR').includes(term);
    });
  });

  constructor() {
    this.reload();
  }

  protected openCreateModal(): void {
    this.createModalOpen.set(true);
  }

  protected closeCreateModal(): void {
    this.createModalOpen.set(false);
  }

  protected onTrainingCreated(): void {
    this.createModalOpen.set(false);
    this.reload();
  }

  protected onSearch(event: Event): void {
    this.search.set((event.target as HTMLInputElement).value);
  }

  protected onStatusChange(event: Event): void {
    this.status.set((event.target as HTMLSelectElement).value as StatusFilter);
  }

  protected clearFilters(): void {
    this.search.set('');
    this.status.set('ALL');
  }

  protected retry(): void {
    this.reload();
  }

  private reload(): void {
    this.loading.set(true);
    this.error.set(false);

    this.trainingsService
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (items) => {
          this.trainings.set(items);
          this.loading.set(false);
        },
        error: () => {
          this.error.set(true);
          this.loading.set(false);
        },
      });
  }
}

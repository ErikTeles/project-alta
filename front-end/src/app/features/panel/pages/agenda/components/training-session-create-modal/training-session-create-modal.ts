import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { EmployeeSelector } from '../../../../components/employee-selector/employee-selector';
import { Modal } from '../../../../components/modal/modal';
import { TrainingSessionsService } from '../../../../services/training-sessions-service';
import { EmployeeSelection } from '../../../../types/employee-selection';
import { InstructorSummary } from '../../../../types/instructor-summary';
import { TrainingOption } from '../../../../types/training-option';
import { TrainingSessionCreateRequest } from '../../../../types/training-session';

@Component({
  imports: [Modal, ReactiveFormsModule, EmployeeSelector],
  selector: 'app-training-session-create-modal',
  styleUrl: './training-session-create-modal.css',
  templateUrl: './training-session-create-modal.html',
})
export class TrainingSessionCreateModal {
  private readonly formBuilder = inject(FormBuilder);
  private readonly trainingSessionsService = inject(TrainingSessionsService);

  readonly open = input(false);
  readonly initialDate = input('');
  readonly initialStartTime = input('');
  readonly initialEndTime = input('');

  readonly closed = output<void>();
  readonly created = output<void>();

  protected readonly trainings = signal<TrainingOption[]>([]);
  protected readonly instructors = signal<InstructorSummary[]>([]);
  protected readonly optionsLoading = signal(false);
  protected readonly optionsError = signal(false);
  protected readonly saving = signal(false);
  protected readonly submitError = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    trainingId: ['', [Validators.required]],
    date: ['', [Validators.required]],
    startTime: ['', [Validators.required]],
    endTime: ['', [Validators.required]],
    workload: ['', [Validators.required, Validators.min(1), Validators.pattern(/^\d+$/)]],
    location: [''],
    capacity: [''],
  });

  protected readonly selectedInstructorIds = signal<Set<string>>(new Set());
  protected readonly selectedEmployees = signal<EmployeeSelection[]>([]);

  constructor() {
    effect(() => {
      if (this.open()) {
        const date = this.initialDate();
        const startTime = this.initialStartTime();
        const endTime = this.initialEndTime();
        untracked(() => {
          this.submitError.set('');
          this.form.patchValue({
            date: date || '',
            startTime: startTime || '',
            endTime: endTime || '',
          });
          this.loadOptionsIfNeeded();
        });
      }
    });
  }

  protected get trainingId() {
    return this.form.controls.trainingId;
  }

  protected get date() {
    return this.form.controls.date;
  }

  protected get startTime() {
    return this.form.controls.startTime;
  }

  protected get endTime() {
    return this.form.controls.endTime;
  }

  protected get workload() {
    return this.form.controls.workload;
  }

  protected capacityLimit(): number | null {
    const raw = this.form.controls.capacity.value;
    if (!raw) return null;
    const value = Number(raw);
    return Number.isFinite(value) && value > 0 ? value : null;
  }

  protected isInstructorSelected(id: string): boolean {
    return this.selectedInstructorIds().has(id);
  }

  protected toggleInstructor(id: string): void {
    this.selectedInstructorIds.update((current) => {
      const next = new Set(current);
      if (next.has(id)) {
        next.delete(id);
      } else {
        next.add(id);
      }
      return next;
    });
  }

  protected requestClose(): void {
    if (this.saving()) {
      return;
    }

    if (this.form.dirty && !window.confirm('Descartar as informações preenchidas?')) {
      return;
    }

    this.close();
  }

  protected retryOptions(): void {
    this.loadOptions(true);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    if (value.startTime && value.endTime && value.endTime <= value.startTime) {
      this.submitError.set('O horário de término deve ser posterior ao horário de início.');
      return;
    }

    const capacity = this.capacityLimit();
    if (capacity !== null && this.selectedEmployees().length > capacity) {
      this.submitError.set(
        `A quantidade de colaboradores selecionados excede a capacidade da turma (${capacity}).`,
      );
      return;
    }

    this.saving.set(true);
    this.submitError.set('');

    const payload: TrainingSessionCreateRequest = {
      trainingId: value.trainingId,
      date: value.date,
      startTime: this.normalizeTime(value.startTime),
      endTime: this.normalizeTime(value.endTime),
      workload: Number(value.workload),
      ...(value.location.trim() ? { location: value.location.trim() } : {}),
      ...(value.capacity ? { capacity: Number(value.capacity) } : {}),
      instructorIds: Array.from(this.selectedInstructorIds()),
      employeeIds: this.selectedEmployees().map((employee) => employee.id),
    };

    this.trainingSessionsService
      .create(payload)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.close();
          this.created.emit();
        },
        error: (error: HttpErrorResponse) => {
          this.submitError.set(this.messageFor(error));
        },
      });
  }

  private close(): void {
    this.form.reset({
      trainingId: '',
      date: '',
      startTime: '',
      endTime: '',
      workload: '',
      location: '',
      capacity: '',
    });
    this.selectedInstructorIds.set(new Set());
    this.selectedEmployees.set([]);
    this.submitError.set('');
    this.closed.emit();
  }

  private loadOptionsIfNeeded(): void {
    if ((this.trainings().length > 0 && this.instructors().length > 0) || this.optionsLoading()) {
      return;
    }
    this.loadOptions();
  }

  private loadOptions(force = false): void {
    if (this.optionsLoading()) return;
    if (!force && (this.trainings().length > 0 || this.instructors().length > 0) && !this.optionsError()) {
      return;
    }

    this.optionsLoading.set(true);
    this.optionsError.set(false);

    // Load trainings and instructors in parallel (simple sequential is fine here)
    let trainingsDone = false;
    let instructorsDone = false;
    let failed = false;

    const checkDone = () => {
      if (trainingsDone && instructorsDone) {
        this.optionsLoading.set(false);
        if (failed) this.optionsError.set(true);
      }
    };

    this.trainingSessionsService.trainings().subscribe({
      next: (items) => {
        this.trainings.set(items);
        trainingsDone = true;
        checkDone();
      },
      error: () => {
        failed = true;
        trainingsDone = true;
        checkDone();
      },
    });

    this.trainingSessionsService.instructors().subscribe({
      next: (items) => {
        this.instructors.set(items);
        instructorsDone = true;
        checkDone();
      },
      error: () => {
        failed = true;
        instructorsDone = true;
        checkDone();
      },
    });
  }

  private normalizeTime(value: string): string {
    if (!value) return value;
    return value.length === 5 ? `${value}:00` : value;
  }

  private messageFor(error: HttpErrorResponse): string {
    const backendMessage = this.backendMessage(error);

    if (error.status === 400 || error.status === 422) {
      return backendMessage ?? 'Verifique os dados informados e tente novamente.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Treinamento, instrutor ou colaborador não encontrado.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível criar a turma com os dados informados.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível criar a turma agora. Tente novamente.';
  }

  private backendMessage(error: HttpErrorResponse): string | null {
    const body = error.error;
    if (typeof body === 'string' && body.trim()) {
      return body;
    }
    if (body && typeof body === 'object' && 'message' in body) {
      const message = (body as { message?: unknown }).message;
      if (typeof message === 'string' && message.trim()) {
        return message;
      }
    }
    return null;
  }
}

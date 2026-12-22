import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Modal } from '../../../../components/modal/modal';
import { TrainingsService } from '../../../../services/trainings-service';
import { RecordTypeOption } from '../../../../types/record-type-option';
import { TrainingCreateRequest } from '../../../../types/training-create-request';

@Component({
  imports: [Modal, ReactiveFormsModule],
  selector: 'app-training-create-modal',
  styleUrl: './training-create-modal.css',
  templateUrl: './training-create-modal.html',
})
export class TrainingCreateModal {
  private readonly formBuilder = inject(FormBuilder);
  private readonly trainingsService = inject(TrainingsService);

  readonly open = input(false);

  readonly closed = output<void>();
  readonly created = output<void>();

  protected readonly recordTypes = signal<RecordTypeOption[]>([]);
  protected readonly optionsLoading = signal(false);
  protected readonly optionsError = signal(false);
  protected readonly saving = signal(false);
  protected readonly submitError = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(200)]],
    recordTypeId: ['', [Validators.required]],
    workload: ['', [Validators.required, Validators.min(1), Validators.pattern(/^\d+$/)]],
    validityPeriod: ['', [Validators.min(1), Validators.pattern(/^\d+$/)]],
    description: ['', [Validators.maxLength(2000)]],
    active: [true],
  });

  constructor() {
    effect(() => {
      if (this.open()) {
        untracked(() => {
          this.form.reset({
            name: '',
            recordTypeId: '',
            workload: '',
            validityPeriod: '',
            description: '',
            active: true,
          });
          this.submitError.set('');
          this.loadRecordTypes();
        });
      }
    });
  }

  protected get name() {
    return this.form.controls.name;
  }

  protected get recordTypeId() {
    return this.form.controls.recordTypeId;
  }

  protected get workload() {
    return this.form.controls.workload;
  }

  protected get validityPeriod() {
    return this.form.controls.validityPeriod;
  }

  protected get description() {
    return this.form.controls.description;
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
    this.loadRecordTypes(true);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.submitError.set('');

    const value = this.form.getRawValue();
    const payload: TrainingCreateRequest = {
      name: value.name.trim(),
      workload: Number(value.workload),
      recordTypeId: value.recordTypeId,
      active: value.active,
      ...(value.validityPeriod ? { validityPeriod: Number(value.validityPeriod) } : {}),
      ...(value.description.trim() ? { description: value.description.trim() } : {}),
    };

    this.trainingsService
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
      name: '',
      recordTypeId: '',
      workload: '',
      validityPeriod: '',
      description: '',
      active: true,
    });
    this.submitError.set('');
    this.closed.emit();
  }

  private loadRecordTypes(force = false): void {
    if (this.optionsLoading()) return;
    if (!force && (this.recordTypes().length > 0 || this.optionsError())) return;

    this.optionsLoading.set(true);
    this.optionsError.set(false);

    this.trainingsService.recordTypes().subscribe({
      next: (items) => {
        this.recordTypes.set(items);
        this.optionsLoading.set(false);
      },
      error: () => {
        this.optionsError.set(true);
        this.optionsLoading.set(false);
      },
    });
  }

  private messageFor(error: HttpErrorResponse): string {
    const backendMessage = this.backendMessage(error);

    if (error.status === 400 || error.status === 422) {
      return backendMessage ?? 'Verifique os dados informados e tente novamente.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Tipo de registro não encontrado.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível cadastrar o treinamento com os dados informados.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível cadastrar o treinamento agora. Tente novamente.';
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

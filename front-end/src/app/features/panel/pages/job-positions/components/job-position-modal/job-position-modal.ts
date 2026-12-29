import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Modal } from '../../../../components/modal/modal';
import { JobPositionsService } from '../../../../services/job-positions-service';
import { JobPositionOption } from '../../../../types/job-position-option';

@Component({
  imports: [Modal, ReactiveFormsModule],
  selector: 'app-job-position-modal',
  styleUrl: './job-position-modal.css',
  templateUrl: './job-position-modal.html',
})
export class JobPositionModal {
  private readonly formBuilder = inject(FormBuilder);
  private readonly jobPositionsService = inject(JobPositionsService);

  readonly open = input(false);
  readonly jobPosition = input<JobPositionOption | null>(null);

  readonly closed = output<void>();
  readonly saved = output<void>();

  protected readonly saving = signal(false);
  protected readonly submitError = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(200)]],
    description: ['', [Validators.maxLength(2000)]],
  });

  constructor() {
    effect(() => {
      if (this.open()) {
        const jobPosition = this.jobPosition();
        untracked(() => {
          this.submitError.set('');
          this.form.reset({
            name: jobPosition?.name ?? '',
            description: jobPosition?.description ?? '',
          });
        });
      }
    });
  }

  protected get name() {
    return this.form.controls.name;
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

    this.closed.emit();
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const payload = {
      name: value.name.trim(),
      ...(value.description.trim() ? { description: value.description.trim() } : {}),
    };

    const jobPosition = this.jobPosition();
    this.saving.set(true);
    this.submitError.set('');

    const request$ = jobPosition
      ? this.jobPositionsService.update(jobPosition.id, payload)
      : this.jobPositionsService.create(payload);

    request$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.closed.emit();
        this.saved.emit();
      },
      error: (error: HttpErrorResponse) => {
        this.submitError.set(this.messageFor(error));
      },
    });
  }

  private messageFor(error: HttpErrorResponse): string {
    const backendMessage = this.backendMessage(error);

    if (error.status === 400 || error.status === 422) {
      return backendMessage ?? 'Verifique os dados informados e tente novamente.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Cargo não encontrado.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível salvar o cargo com os dados informados.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível salvar o cargo agora. Tente novamente.';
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

import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Modal } from '../../../../components/modal/modal';
import { ShiftsService } from '../../../../services/shifts-service';
import { ShiftResponse } from '../../../../types/shift';

@Component({
  imports: [Modal, ReactiveFormsModule],
  selector: 'app-shift-management-modal',
  styleUrl: './shift-management-modal.css',
  templateUrl: './shift-management-modal.html',
})
export class ShiftManagementModal {
  private readonly formBuilder = inject(FormBuilder);
  private readonly shiftsService = inject(ShiftsService);

  readonly open = input(false);
  readonly closed = output<void>();
  readonly changed = output<void>();

  protected readonly shifts = signal<ShiftResponse[]>([]);
  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly saving = signal(false);
  protected readonly submitError = signal('');
  protected readonly editingId = signal<string | null>(null);

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(100)]],
    startTime: ['', [Validators.required]],
    endTime: ['', [Validators.required]],
    crossesMidnight: [false],
    active: [true],
  });

  constructor() {
    effect(() => {
      if (this.open()) {
        untracked(() => {
          this.resetForm();
          this.load();
        });
      }
    });
  }

  protected get name() {
    return this.form.controls.name;
  }

  protected get startTime() {
    return this.form.controls.startTime;
  }

  protected get endTime() {
    return this.form.controls.endTime;
  }

  protected requestClose(): void {
    if (this.saving()) {
      return;
    }
    this.closed.emit();
  }

  protected retry(): void {
    this.load();
  }

  protected edit(shift: ShiftResponse): void {
    this.submitError.set('');
    this.editingId.set(shift.id);
    this.form.reset({
      name: shift.name,
      startTime: shift.startTime.slice(0, 5),
      endTime: shift.endTime.slice(0, 5),
      crossesMidnight: shift.crossesMidnight,
      active: shift.active,
    });
  }

  protected cancelEdit(): void {
    this.resetForm();
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const payload = {
      name: value.name.trim(),
      startTime: this.normalizeTime(value.startTime),
      endTime: this.normalizeTime(value.endTime),
      crossesMidnight: value.crossesMidnight,
      active: value.active,
    };

    const editingId = this.editingId();
    this.saving.set(true);
    this.submitError.set('');

    const request$ = editingId
      ? this.shiftsService.update(editingId, payload)
      : this.shiftsService.create(payload);

    request$.pipe(finalize(() => this.saving.set(false))).subscribe({
      next: () => {
        this.resetForm();
        this.changed.emit();
        this.load();
      },
      error: (error: HttpErrorResponse) => {
        this.submitError.set(this.messageFor(error));
      },
    });
  }

  protected remove(shift: ShiftResponse): void {
    if (!window.confirm(`Excluir o turno "${shift.name}"?`)) {
      return;
    }

    this.saving.set(true);
    this.submitError.set('');

    this.shiftsService
      .delete(shift.id)
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          if (this.editingId() === shift.id) {
            this.resetForm();
          }
          this.changed.emit();
          this.load();
        },
        error: (error: HttpErrorResponse) => {
          this.submitError.set(this.messageFor(error));
        },
      });
  }

  private resetForm(): void {
    this.editingId.set(null);
    this.submitError.set('');
    this.form.reset({
      name: '',
      startTime: '',
      endTime: '',
      crossesMidnight: false,
      active: true,
    });
  }

  private load(): void {
    this.loading.set(true);
    this.error.set(false);

    this.shiftsService
      .list()
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (items) => {
          this.shifts.set(items);
        },
        error: () => {
          this.error.set(true);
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
      return backendMessage ?? 'Turno não encontrado.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível salvar o turno com os dados informados.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível salvar o turno agora. Tente novamente.';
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

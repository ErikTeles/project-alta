import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Modal } from '../../../../components/modal/modal';
import { ScheduleEntriesService } from '../../../../services/schedule-entries-service';
import { EmployeeSelection } from '../../../../types/employee-selection';
import {
  ScheduleEntryResponse,
  ScheduleEntryType,
} from '../../../../types/schedule-entry';
import { ShiftResponse } from '../../../../types/shift';

@Component({
  imports: [Modal, ReactiveFormsModule],
  selector: 'app-schedule-entry-modal',
  styleUrl: './schedule-entry-modal.css',
  templateUrl: './schedule-entry-modal.html',
})
export class ScheduleEntryModal {
  private readonly formBuilder = inject(FormBuilder);
  private readonly scheduleEntriesService = inject(ScheduleEntriesService);

  readonly open = input(false);
  readonly entry = input<ScheduleEntryResponse | null>(null);
  readonly employee = input<EmployeeSelection | null>(null);
  readonly presetDate = input('');
  readonly shifts = input<ShiftResponse[]>([]);

  readonly closed = output<void>();
  readonly saved = output<void>();

  protected readonly saving = signal(false);
  protected readonly submitError = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    workDate: ['', [Validators.required]],
    entryType: ['WORK' as ScheduleEntryType, [Validators.required]],
    shiftId: [''],
    reason: ['', [Validators.maxLength(500)]],
  });

  protected readonly entryTypes: { value: ScheduleEntryType; label: string }[] = [
    { value: 'WORK', label: 'Trabalho' },
    { value: 'DAY_OFF', label: 'Folga' },
    { value: 'VACATION', label: 'Férias' },
    { value: 'LEAVE', label: 'Afastamento' },
  ];

  constructor() {
    effect(() => {
      if (this.open()) {
        const entry = this.entry();
        const presetDate = this.presetDate();
        untracked(() => {
          this.submitError.set('');
          if (entry) {
            this.form.reset({
              workDate: entry.workDate,
              entryType: entry.entryType,
              shiftId: entry.shiftId ?? '',
              reason: '',
            });
            this.form.controls.workDate.disable();
            this.form.controls.reason.enable();
          } else {
            this.form.reset({
              workDate: presetDate,
              entryType: 'WORK',
              shiftId: '',
              reason: '',
            });
            this.form.controls.workDate.enable();
            this.form.controls.reason.disable();
          }
        });
      }
    });

    this.form.controls.entryType.valueChanges.subscribe((type) => {
      if (type !== 'WORK') {
        this.form.controls.shiftId.setValue('');
      }
    });
  }

  protected get workDate() {
    return this.form.controls.workDate;
  }

  protected get entryType() {
    return this.form.controls.entryType;
  }

  protected get reason() {
    return this.form.controls.reason;
  }

  protected requestClose(): void {
    if (this.saving()) {
      return;
    }
    this.closed.emit();
  }

  protected submit(): void {
    const entry = this.entry();
    const employee = this.employee();

    if (!entry && !employee) {
      this.submitError.set('Selecione um colaborador antes de criar um lançamento.');
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const value = this.form.getRawValue();
    const requiresShift = value.entryType === 'WORK';
    if (requiresShift && !value.shiftId) {
      this.submitError.set('O turno é obrigatório para lançamentos do tipo trabalho.');
      return;
    }

    const shiftId = requiresShift ? value.shiftId : undefined;
    this.saving.set(true);
    this.submitError.set('');

    const request$ = entry
      ? this.scheduleEntriesService.update(entry.id, {
          entryType: value.entryType,
          ...(shiftId ? { shiftId } : {}),
          ...(value.reason.trim() ? { reason: value.reason.trim() } : {}),
        })
      : this.scheduleEntriesService.create({
          employeeId: employee!.id,
          workDate: value.workDate,
          entryType: value.entryType,
          ...(shiftId ? { shiftId } : {}),
        });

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
      return backendMessage ?? 'Colaborador, turno ou lançamento não encontrado.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível salvar o lançamento com os dados informados.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível salvar o lançamento agora. Tente novamente.';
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

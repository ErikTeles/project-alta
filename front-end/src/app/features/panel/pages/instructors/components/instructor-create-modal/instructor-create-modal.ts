import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, output, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { Modal } from '../../../../components/modal/modal';
import { InstructorsService } from '../../../../services/instructors-service';
import { InstructorCreateRequest } from '../../../../types/instructor-create-request';

@Component({
  imports: [Modal, ReactiveFormsModule],
  selector: 'app-instructor-create-modal',
  styleUrl: './instructor-create-modal.css',
  templateUrl: './instructor-create-modal.html',
})
export class InstructorCreateModal {
  private readonly formBuilder = inject(FormBuilder);
  private readonly instructorsService = inject(InstructorsService);

  readonly open = input(false);

  readonly closed = output<void>();
  readonly created = output<void>();

  protected readonly saving = signal(false);
  protected readonly submitError = signal('');

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required]],
    cpf: ['', [Validators.required, Validators.pattern(/^\d{11}$/)]],
    email: ['', [Validators.required, Validators.email]],
    phoneNumber: ['', [Validators.pattern(/^$|^\d{11}$/)]],
    specialization: ['', [Validators.required]],
  });

  protected get name() {
    return this.form.controls.name;
  }

  protected get cpf() {
    return this.form.controls.cpf;
  }

  protected get email() {
    return this.form.controls.email;
  }

  protected get phoneNumber() {
    return this.form.controls.phoneNumber;
  }

  protected get specialization() {
    return this.form.controls.specialization;
  }

  protected onDigitsInput(controlName: 'cpf' | 'phoneNumber', event: Event): void {
    const input = event.target as HTMLInputElement;
    const digits = input.value.replace(/\D/g, '').slice(0, 11);
    this.form.controls[controlName].setValue(digits);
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

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.submitError.set('');

    const value = this.form.getRawValue();
    const payload: InstructorCreateRequest = {
      name: value.name.trim(),
      cpf: value.cpf,
      email: value.email.trim(),
      specialization: value.specialization.trim(),
      ...(value.phoneNumber ? { phoneNumber: value.phoneNumber } : {}),
    };

    this.instructorsService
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
      cpf: '',
      email: '',
      phoneNumber: '',
      specialization: '',
    });
    this.submitError.set('');
    this.closed.emit();
  }

  private messageFor(error: HttpErrorResponse): string {
    const backendMessage = this.backendMessage(error);

    if (error.status === 400 || error.status === 422) {
      return backendMessage ?? 'Verifique os dados informados e tente novamente.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível criar o instrutor com os dados informados.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível criar o instrutor agora. Tente novamente.';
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

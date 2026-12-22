import { HttpErrorResponse } from '@angular/common/http';
import { Component, effect, inject, input, output, signal, untracked } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { EmployeesService } from '../../../../services/employees-service';
import { JobPositionsService } from '../../../../services/job-positions-service';
import { DepartmentOption } from '../../../../types/department-option';
import { EmployeeCreateRequest } from '../../../../types/employee-create-request';
import { JobPositionOption } from '../../../../types/job-position-option';
import { Modal } from '../../../../components/modal/modal';

@Component({
  imports: [Modal, ReactiveFormsModule],
  selector: 'app-employee-create-modal',
  styleUrl: './employee-create-modal.css',
  templateUrl: './employee-create-modal.html',
})
export class EmployeeCreateModal {
  private readonly formBuilder = inject(FormBuilder);
  private readonly employeesService = inject(EmployeesService);
  private readonly jobPositionsService = inject(JobPositionsService);

  readonly open = input(false);
  readonly departments = input<DepartmentOption[]>([]);

  readonly closed = output<void>();
  readonly created = output<void>();

  protected readonly jobPositions = signal<JobPositionOption[]>([]);
  protected readonly jobPositionsLoading = signal(false);
  protected readonly jobPositionsError = signal(false);
  protected readonly saving = signal(false);
  protected readonly submitError = signal('');
  protected readonly showPassword = signal(false);

  protected readonly form = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required]],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
    cpf: ['', [Validators.required, Validators.pattern(/^\d{11}$/)]],
    birthDate: [''],
    phoneNumber: ['', [Validators.pattern(/^$|^\d{11}$/)]],
    admissionDate: ['', [Validators.required]],
    departmentId: ['', [Validators.required]],
    jobPositionId: ['', [Validators.required]],
  });

  constructor() {
    effect(() => {
      if (this.open()) {
        untracked(() => {
          this.submitError.set('');
          this.loadJobPositionsIfNeeded();
        });
      }
    });
  }

  protected get name() {
    return this.form.controls.name;
  }

  protected get email() {
    return this.form.controls.email;
  }

  protected get password() {
    return this.form.controls.password;
  }

  protected get cpf() {
    return this.form.controls.cpf;
  }

  protected get phoneNumber() {
    return this.form.controls.phoneNumber;
  }

  protected get admissionDate() {
    return this.form.controls.admissionDate;
  }

  protected get departmentId() {
    return this.form.controls.departmentId;
  }

  protected get jobPositionId() {
    return this.form.controls.jobPositionId;
  }

  protected togglePassword(): void {
    this.showPassword.update((visible) => !visible);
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

  protected retryJobPositions(): void {
    this.loadJobPositions(true);
  }

  protected submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.saving.set(true);
    this.submitError.set('');

    const value = this.form.getRawValue();
    const payload: EmployeeCreateRequest = {
      user: {
        name: value.name.trim(),
        email: value.email.trim(),
        password: value.password,
        cpf: value.cpf,
        ...(value.birthDate ? { birthDate: value.birthDate } : {}),
        ...(value.phoneNumber ? { phoneNumber: value.phoneNumber } : {}),
      },
      admissionDate: value.admissionDate,
      departmentId: value.departmentId,
      jobPositionId: value.jobPositionId,
    };

    this.employeesService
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
      email: '',
      password: '',
      cpf: '',
      birthDate: '',
      phoneNumber: '',
      admissionDate: '',
      departmentId: '',
      jobPositionId: '',
    });
    this.submitError.set('');
    this.showPassword.set(false);
    this.closed.emit();
  }

  private loadJobPositionsIfNeeded(): void {
    if (this.jobPositions().length > 0 || this.jobPositionsLoading()) {
      return;
    }

    this.loadJobPositions();
  }

  private loadJobPositions(force = false): void {
    if (this.jobPositionsLoading()) {
      return;
    }
    if (!force && (this.jobPositions().length > 0 || this.jobPositionsError())) {
      return;
    }

    this.jobPositionsLoading.set(true);
    this.jobPositionsError.set(false);

    this.jobPositionsService
      .list()
      .pipe(finalize(() => this.jobPositionsLoading.set(false)))
      .subscribe({
        next: (positions) => this.jobPositions.set(positions),
        error: () => this.jobPositionsError.set(true),
      });
  }

  private messageFor(error: HttpErrorResponse): string {
    const backendMessage = this.backendMessage(error);

    if (error.status === 400 || error.status === 422) {
      return backendMessage ?? 'Verifique os dados informados e tente novamente.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Departamento ou cargo não encontrado.';
    }

    if (error.status === 409) {
      return backendMessage ?? 'Não foi possível criar o colaborador com os dados informados.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível criar o colaborador agora. Tente novamente.';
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

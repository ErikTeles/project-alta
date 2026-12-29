import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AuthService } from '../../../../core/auth/auth-service';
import { DepartmentsService } from '../../services/departments-service';
import { DepartmentOption } from '../../types/department-option';
import { DepartmentModal } from './components/department-modal/department-modal';

@Component({
  imports: [DepartmentModal],
  selector: 'app-departments',
  styleUrl: './departments.css',
  templateUrl: './departments.html',
})
export class Departments {
  private readonly departmentsService = inject(DepartmentsService);
  private readonly authService = inject(AuthService);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly skeletonCards = [1, 2, 3, 4, 5, 6];

  protected readonly search = signal('');
  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly actionError = signal('');
  protected readonly deletingId = signal<string | null>(null);
  protected readonly departments = signal<DepartmentOption[]>([]);
  protected readonly modalOpen = signal(false);
  protected readonly editingDepartment = signal<DepartmentOption | null>(null);

  protected readonly canEdit = computed(
    () => this.authService.authenticatedUser()?.role === 'ADMIN',
  );

  protected readonly totalElements = computed(() => this.departments().length);

  protected readonly visibleDepartments = computed(() => {
    const term = this.search().trim().toLocaleLowerCase('pt-BR');
    return this.departments().filter(
      (department) =>
        !term || department.name.toLocaleLowerCase('pt-BR').includes(term),
    );
  });

  constructor() {
    this.reload();
  }

  protected openCreateModal(): void {
    this.editingDepartment.set(null);
    this.modalOpen.set(true);
  }

  protected openEditModal(department: DepartmentOption): void {
    this.editingDepartment.set(department);
    this.modalOpen.set(true);
  }

  protected closeModal(): void {
    this.modalOpen.set(false);
    this.editingDepartment.set(null);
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

  protected remove(department: DepartmentOption): void {
    if (!window.confirm(`Excluir o departamento "${department.name}"?`)) {
      return;
    }

    this.actionError.set('');
    this.deletingId.set(department.id);

    this.departmentsService
      .delete(department.id)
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

    this.departmentsService
      .list()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (items) => {
          this.departments.set(items);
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
      return backendMessage ?? 'Não foi possível excluir o departamento com os dados informados.';
    }

    if (error.status === 404) {
      return backendMessage ?? 'Departamento não encontrado.';
    }

    if (error.status === 403) {
      return backendMessage ?? 'Você não tem permissão para realizar esta ação.';
    }

    if (error.status === 0 || [502, 503, 504].includes(error.status)) {
      return 'Não foi possível conectar ao servidor. Verifique se a API está rodando.';
    }

    return backendMessage ?? 'Não foi possível excluir o departamento agora. Tente novamente.';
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

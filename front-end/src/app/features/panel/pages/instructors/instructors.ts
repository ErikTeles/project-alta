import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  Subject,
  catchError,
  debounceTime,
  distinctUntilChanged,
  merge,
  of,
  switchMap,
  tap,
} from 'rxjs';
import { InstructorsService } from '../../services/instructors-service';
import { InstructorPageResponse } from '../../types/instructor-list';
import { InstructorSummary } from '../../types/instructor-summary';
import { InstructorCreateModal } from './components/instructor-create-modal/instructor-create-modal';

@Component({
  imports: [InstructorCreateModal],
  selector: 'app-instructors',
  styleUrl: './instructors.css',
  templateUrl: './instructors.html',
})
export class Instructors {
  private readonly instructorsService = inject(InstructorsService);

  private readonly search$ = new Subject<string>();
  private readonly reload$ = new Subject<void>();

  protected readonly pageSize = 20;
  protected readonly skeletonCards = [1, 2, 3, 4, 5, 6];

  protected readonly search = signal('');
  protected readonly page = signal(0);

  protected readonly loading = signal(true);
  protected readonly error = signal(false);
  protected readonly result = signal<InstructorPageResponse | null>(null);
  protected readonly createModalOpen = signal(false);

  protected readonly instructors = computed<InstructorSummary[]>(() => this.result()?.content ?? []);
  protected readonly totalElements = computed(() => this.result()?.page.totalElements ?? 0);
  protected readonly totalPages = computed(() => this.result()?.page.totalPages ?? 0);

  protected readonly rangeStart = computed(() =>
    this.totalElements() === 0 ? 0 : this.page() * this.pageSize + 1,
  );
  protected readonly rangeEnd = computed(() =>
    Math.min((this.page() + 1) * this.pageSize, this.totalElements()),
  );

  protected readonly pageItems = computed<(number | null)[]>(() => {
    const total = this.totalPages();
    if (total <= 7) {
      return Array.from({ length: total }, (_, index) => index);
    }

    const current = this.page();
    const start = Math.max(1, Math.min(current - 1, total - 4));
    const end = Math.min(total - 2, Math.max(current + 1, 3));
    const items: (number | null)[] = [0];

    if (start > 1) {
      items.push(null);
    }
    for (let index = start; index <= end; index++) {
      items.push(index);
    }
    if (end < total - 2) {
      items.push(null);
    }

    items.push(total - 1);
    return items;
  });

  constructor() {
    merge(this.search$.pipe(debounceTime(300), distinctUntilChanged()), this.reload$)
      .pipe(switchMap(() => this.fetch()), takeUntilDestroyed())
      .subscribe();

    this.reload$.next();
  }

  protected openCreateModal(): void {
    this.createModalOpen.set(true);
  }

  protected closeCreateModal(): void {
    this.createModalOpen.set(false);
  }

  protected onInstructorCreated(): void {
    this.createModalOpen.set(false);
    this.reload$.next();
  }

  protected onSearch(event: Event): void {
    const value = (event.target as HTMLInputElement).value;
    this.search.set(value);
    this.page.set(0);
    this.search$.next(value.trim());
  }

  protected goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages() || page === this.page()) {
      return;
    }

    this.page.set(page);
    this.reload$.next();
  }

  protected selectPage(item: number | null): void {
    if (item !== null) {
      this.goToPage(item);
    }
  }

  protected pageItemLabel(item: number | null): string {
    return item === null ? '…' : String(item + 1);
  }

  protected pageItemAriaLabel(item: number | null): string | null {
    return item === null ? null : `Página ${item + 1}`;
  }

  protected retry(): void {
    this.reload$.next();
  }

  protected initials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .map((part) => part[0])
      .join('')
      .slice(0, 3)
      .toUpperCase();
  }

  private fetch() {
    this.loading.set(true);
    this.error.set(false);

    return this.instructorsService
      .list({
        q: this.search().trim() || undefined,
        page: this.page(),
        size: this.pageSize,
        sort: 'name,asc',
      })
      .pipe(
        tap({
          next: (response) => {
            this.result.set(response);
            this.loading.set(false);
          },
          error: () => {
            this.error.set(true);
            this.loading.set(false);
          },
        }),
        catchError(() => of(null)),
      );
  }
}

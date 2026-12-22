import { Component, HostListener, input, output } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-modal',
  styleUrl: './modal.css',
  templateUrl: './modal.html',
})
export class Modal {
  readonly open = input(false);
  readonly title = input('');
  readonly subtitle = input('');
  readonly closeDisabled = input(false);

  readonly closed = output<void>();

  @HostListener('document:keydown.escape')
  protected onEscape(): void {
    if (this.open() && !this.closeDisabled()) {
      this.closed.emit();
    }
  }

  protected onBackdropClick(event: MouseEvent): void {
    if (event.target === event.currentTarget && !this.closeDisabled()) {
      this.closed.emit();
    }
  }

  protected close(): void {
    if (!this.closeDisabled()) {
      this.closed.emit();
    }
  }
}

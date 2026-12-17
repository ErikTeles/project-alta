import { ChangeDetectionStrategy, Component, OnDestroy, signal } from '@angular/core';

const MAX_FILE_SIZE = 200 * 1024 * 1024;

@Component({
  selector: 'app-hero-video',
  templateUrl: './hero-video.html',
  styleUrl: './hero-video.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HeroVideo implements OnDestroy {
  readonly videoUrl = signal<string | null>(null);
  readonly fileName = signal('');
  readonly fileSize = signal('');
  readonly error = signal('');
  readonly isDragging = signal(false);

  openPicker(input: HTMLInputElement): void {
    input.click();
  }

  onFileSelected(input: HTMLInputElement): void {
    const file = input.files?.[0];
    if (file) {
      this.setFile(file);
    }
    input.value = '';
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(true);
  }

  onDragLeave(): void {
    this.isDragging.set(false);
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.isDragging.set(false);
    const file = event.dataTransfer?.files?.[0];
    if (file) {
      this.setFile(file);
    }
  }

  remove(): void {
    this.revokeUrl();
    this.videoUrl.set(null);
    this.fileName.set('');
    this.fileSize.set('');
    this.error.set('');
  }

  ngOnDestroy(): void {
    this.revokeUrl();
  }

  private setFile(file: File): void {
    const isVideo =
      file.type.startsWith('video/') || /\.(mp4|webm|mov|m4v|ogv|avi|mkv)$/i.test(file.name);

    if (!isVideo) {
      this.error.set('Escolha um arquivo de vídeo (MP4, WebM, MOV…).');
      return;
    }

    if (file.size > MAX_FILE_SIZE) {
      this.error.set('O vídeo precisa ter no máximo 200 MB.');
      return;
    }

    this.revokeUrl();
    this.error.set('');
    this.videoUrl.set(URL.createObjectURL(file));
    this.fileName.set(file.name);
    this.fileSize.set(this.formatSize(file.size));
  }

  private revokeUrl(): void {
    const url = this.videoUrl();
    if (url) {
      URL.revokeObjectURL(url);
    }
  }

  private formatSize(bytes: number): string {
    if (bytes < 1024 * 1024) {
      return `${Math.max(1, Math.round(bytes / 1024))} KB`;
    }
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }
}

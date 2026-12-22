import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  ElementRef,
  afterNextRender,
  effect,
  inject,
  signal,
  viewChild,
} from '@angular/core';

const STORAGE_KEY = 'alta:intro-seen';
const FADE_DURATION = 400;

@Component({
  selector: 'app-intro',
  templateUrl: './intro.html',
  styleUrl: './intro.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Intro {
  private readonly skipButton = viewChild<ElementRef<HTMLButtonElement>>('skip');
  private readonly destroyRef = inject(DestroyRef);

  readonly visible = signal(false);
  readonly closing = signal(false);
  readonly progress = signal(0);

  private previousBodyOverflow = '';

  constructor() {
    afterNextRender(() => {
      const reduceMotion =
        typeof window.matchMedia === 'function' &&
        window.matchMedia('(prefers-reduced-motion: reduce)').matches;

      if (reduceMotion || this.hasSeenIntro()) {
        return;
      }

      this.markIntroSeen();
      this.previousBodyOverflow = document.body.style.overflow;
      document.body.style.overflow = 'hidden';
      this.visible.set(true);
    });

    effect(() => {
      if (this.visible() && !this.closing()) {
        this.skipButton()?.nativeElement.focus();
      }
    });

    this.destroyRef.onDestroy(() => this.unlockScroll());
  }

  onTimeUpdate(event: Event): void {
    const video = event.target as HTMLVideoElement;
    if (video.duration > 0) {
      this.progress.set((video.currentTime / video.duration) * 100);
    }
  }

  close(): void {
    if (!this.visible() || this.closing()) {
      return;
    }

    this.closing.set(true);
    setTimeout(() => {
      this.visible.set(false);
      this.unlockScroll();
    }, FADE_DURATION);
  }

  private unlockScroll(): void {
    if (typeof document === 'undefined') {
      return;
    }
    document.body.style.overflow = this.previousBodyOverflow;
  }

  private hasSeenIntro(): boolean {
    try {
      return sessionStorage.getItem(STORAGE_KEY) === '1';
    } catch {
      return false;
    }
  }

  private markIntroSeen(): void {
    try {
      sessionStorage.setItem(STORAGE_KEY, '1');
    } catch {
      // Storage indisponível: a abertura aparece a cada visita.
    }
  }
}

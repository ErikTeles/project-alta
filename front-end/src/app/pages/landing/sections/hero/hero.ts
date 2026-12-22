import {
  ChangeDetectionStrategy,
  Component,
  DestroyRef,
  ElementRef,
  afterNextRender,
  inject,
  signal,
  viewChild,
} from '@angular/core';
import { HeroMockup } from './hero-mockup/hero-mockup';

@Component({
  selector: 'app-hero',
  imports: [HeroMockup],
  templateUrl: './hero.html',
  styleUrl: './hero.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Hero {
  private readonly video = viewChild.required<ElementRef<HTMLVideoElement>>('video');
  private readonly destroyRef = inject(DestroyRef);

  readonly playing = signal(false);

  private autoPaused = false;

  constructor() {
    afterNextRender(() => {
      const video = this.video().nativeElement;
      const reduceMotion =
        typeof window.matchMedia === 'function' &&
        window.matchMedia('(prefers-reduced-motion: reduce)').matches;

      if (!reduceMotion) {
        void video.play().catch(() => this.playing.set(false));
      }

      if (typeof IntersectionObserver === 'undefined') {
        return;
      }

      const observer = new IntersectionObserver(
        (entries) => {
          for (const entry of entries) {
            if (!entry.isIntersecting && !video.paused) {
              video.pause();
              this.autoPaused = true;
            } else if (entry.isIntersecting && this.autoPaused) {
              this.autoPaused = false;
              if (!reduceMotion) {
                void video.play().catch(() => this.playing.set(false));
              }
            }
          }
        },
        { threshold: 0.25 },
      );

      observer.observe(video);
      this.destroyRef.onDestroy(() => observer.disconnect());
    });
  }

  togglePlayback(): void {
    const video = this.video().nativeElement;
    this.autoPaused = false;

    if (video.paused) {
      void video.play().catch(() => this.playing.set(false));
    } else {
      video.pause();
    }
  }
}

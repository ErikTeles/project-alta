import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-hero-mockup',
  templateUrl: './hero-mockup.html',
  styleUrl: './hero-mockup.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class HeroMockup {}

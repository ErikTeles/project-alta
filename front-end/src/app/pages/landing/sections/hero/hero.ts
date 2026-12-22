import { ChangeDetectionStrategy, Component } from '@angular/core';
import { HeroMockup } from './hero-mockup/hero-mockup';

@Component({
  selector: 'app-hero',
  imports: [HeroMockup],
  templateUrl: './hero.html',
  styleUrl: './hero.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Hero {}

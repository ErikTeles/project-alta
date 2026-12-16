import { ChangeDetectionStrategy, Component } from '@angular/core';
import { Button } from '../../../../shared/ui/button/button';
import { HeroMockup } from './hero-mockup/hero-mockup';

@Component({
  selector: 'app-hero',
  imports: [Button, HeroMockup],
  templateUrl: './hero.html',
  styleUrl: './hero.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Hero {}

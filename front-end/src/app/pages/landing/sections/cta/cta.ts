import { ChangeDetectionStrategy, Component } from '@angular/core';
import { Button } from '../../../../shared/ui/button/button';

@Component({
  selector: 'app-cta',
  imports: [Button],
  templateUrl: './cta.html',
  styleUrl: './cta.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Cta {}

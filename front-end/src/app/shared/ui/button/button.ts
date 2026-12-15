import { ChangeDetectionStrategy, Component, input } from '@angular/core';

type ButtonVariant = 'primary' | 'dark' | 'outline';

@Component({
  selector: 'a[appButton], button[appButton]',
  templateUrl: './button.html',
  styleUrl: './button.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    class: 'app-button',
    '[class.app-button--primary]': "variant() === 'primary'",
    '[class.app-button--dark]': "variant() === 'dark'",
    '[class.app-button--outline]': "variant() === 'outline'",
  },
})
export class Button {
  variant = input<ButtonVariant>('primary');
}

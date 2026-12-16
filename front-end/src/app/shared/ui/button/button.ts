import { ChangeDetectionStrategy, Component, input } from '@angular/core';

type ButtonVariant = 'accent' | 'dark' | 'light';

@Component({
  selector: 'a[appButton], button[appButton]',
  templateUrl: './button.html',
  styleUrl: './button.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
  host: {
    class: 'app-button',
    '[class.app-button--accent]': "variant() === 'accent'",
    '[class.app-button--dark]': "variant() === 'dark'",
    '[class.app-button--light]': "variant() === 'light'",
  },
})
export class Button {
  variant = input<ButtonVariant>('accent');
}

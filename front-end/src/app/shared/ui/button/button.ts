import { ChangeDetectionStrategy, Component, input } from '@angular/core';

type ButtonVariant = 'accent' | 'dark' | 'light';
type ButtonIcon = 'chat' | 'arrow-right' | 'arrow-down';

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
    '[class.app-button--icon-arrow-right]': "icon() === 'arrow-right'",
    '[class.app-button--icon-arrow-down]': "icon() === 'arrow-down'",
  },
})
export class Button {
  variant = input<ButtonVariant>('accent');
  icon = input<ButtonIcon | null>(null);
}

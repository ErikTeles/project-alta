import { ChangeDetectionStrategy, Component } from '@angular/core';

@Component({
  selector: 'app-whatsapp-preview',
  templateUrl: './whatsapp-preview.html',
  styleUrl: './whatsapp-preview.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class WhatsappPreview {}

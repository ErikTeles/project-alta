import { ChangeDetectionStrategy, Component } from '@angular/core';
import { Navbar } from '../../layout/navbar/navbar';
import { Footer } from '../../layout/footer/footer';
import { Hero } from './sections/hero/hero';
import { Features } from './sections/features/features';
import { HowItWorks } from './sections/how-it-works/how-it-works';
import { WhatsappPreview } from './sections/whatsapp-preview/whatsapp-preview';
import { Pricing } from './sections/pricing/pricing';
import { Team } from './sections/team/team';
import { Cta } from './sections/cta/cta';

@Component({
  selector: 'app-landing',
  imports: [
    Navbar,
    Footer,
    Hero,
    Features,
    HowItWorks,
    WhatsappPreview,
    Pricing,
    Team,
    Cta,
  ],
  templateUrl: './landing.html',
  styleUrl: './landing.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Landing {}

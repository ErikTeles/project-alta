import { ChangeDetectionStrategy, Component, signal } from '@angular/core';
import { Navbar } from '../../layout/navbar/navbar';
import { Footer } from '../../layout/footer/footer';
import { Intro } from '../../layout/intro/intro';
import { Hero } from './sections/hero/hero';
import { ProblemSolution } from './sections/problem-solution/problem-solution';
import { Features } from './sections/features/features';
import { HowItWorks } from './sections/how-it-works/how-it-works';
import { WhatsappPreview } from './sections/whatsapp-preview/whatsapp-preview';
import { Pricing } from './sections/pricing/pricing';
import { Team } from './sections/team/team';
import { MindMap } from './sections/mind-map/mind-map';
import { Cta } from './sections/cta/cta';

@Component({
  selector: 'app-landing',
  imports: [
    Navbar,
    Footer,
    Intro,
    Hero,
    ProblemSolution,
    Features,
    HowItWorks,
    WhatsappPreview,
    Pricing,
    Team,
    MindMap,
    Cta,
  ],
  templateUrl: './landing.html',
  styleUrl: './landing.css',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class Landing {
  readonly mindMapOpen = signal(false);
}

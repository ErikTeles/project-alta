import { Component, computed, signal } from '@angular/core';

type Situation = 'ok' | 'warn' | 'danger';

interface Collaborator {
  name: string;
  registration: string;
  sector: string;
  role: string;
  shift: 'A' | 'B' | 'C';
  trainings: string[];
  nextDue: string;
  situation: Situation;
}

@Component({
  selector: 'app-colaboradores',
  templateUrl: './colaboradores.html',
  styleUrl: './colaboradores.css',
})
export class Colaboradores {
  protected readonly search = signal('');
  protected readonly sector = signal('all');
  protected readonly situation = signal<'all' | Situation>('all');
  protected readonly shift = signal<'all' | 'A' | 'B' | 'C'>('all');

  protected readonly sectors = ['Manutenção', 'Elétrica', 'Caldeira', 'Moagem', 'Logística'];

  protected readonly collaborators: Collaborator[] = [
    { name: 'João Pereira', registration: '10231', sector: 'Manutenção', role: 'Mecânico', shift: 'A', trainings: ['NR-10', 'NR-12', 'NR-35'], nextDue: 'NR-35 · venceu 01/12', situation: 'danger' },
    { name: 'Ana Lima', registration: '10457', sector: 'Elétrica', role: 'Eletricista', shift: 'A', trainings: ['NR-10', 'NR-35'], nextDue: 'NR-10 · 16/12', situation: 'warn' },
    { name: 'Rui Souza', registration: '10112', sector: 'Caldeira', role: 'Operador', shift: 'C', trainings: ['NR-13', 'NR-20'], nextDue: 'NR-13 · 21/01', situation: 'ok' },
    { name: 'Lucas Reis', registration: '10688', sector: 'Caldeira', role: 'Operador', shift: 'A', trainings: ['NR-13', 'NR-35'], nextDue: 'NR-35 · 24/12', situation: 'warn' },
    { name: 'Marta Dias', registration: '10390', sector: 'Elétrica', role: 'Técnica', shift: 'B', trainings: ['NR-10'], nextDue: 'NR-10 · venceu 03/12', situation: 'danger' },
    { name: 'Pedro Alves', registration: '10544', sector: 'Caldeira', role: 'Auxiliar', shift: 'A', trainings: ['NR-13', 'NR-35'], nextDue: 'NR-35 · venceu 28/11', situation: 'danger' },
    { name: 'Carla Nunes', registration: '10871', sector: 'Moagem', role: 'Operadora', shift: 'C', trainings: ['NR-12'], nextDue: 'NR-12 · venceu 02/12', situation: 'danger' },
    { name: 'Diego Rocha', registration: '10205', sector: 'Manutenção', role: 'Soldador', shift: 'B', trainings: ['NR-12', 'NR-33', 'NR-35'], nextDue: 'NR-33 · 30/12', situation: 'warn' },
    { name: 'Paula Melo', registration: '10733', sector: 'Logística', role: 'Conferente', shift: 'A', trainings: ['NR-11', 'NR-35'], nextDue: 'NR-35 · 14/01', situation: 'ok' },
    { name: 'Tiago Brito', registration: '10619', sector: 'Moagem', role: 'Operador', shift: 'C', trainings: ['NR-12'], nextDue: 'NR-12 · 28/01', situation: 'ok' },
    { name: 'Bruno Lopes', registration: '10902', sector: 'Logística', role: 'Operador de empilhadeira', shift: 'B', trainings: ['NR-11'], nextDue: 'NR-11 · 09/03', situation: 'ok' },
  ];

  protected readonly filtered = computed(() => {
    const q = this.search().toLowerCase().trim();
    const sector = this.sector();
    const situation = this.situation();
    const shift = this.shift();

    return this.collaborators.filter((person) => {
      const matchesQuery =
        !q || person.name.toLowerCase().includes(q) || person.registration.includes(q);
      const matchesSector = sector === 'all' || person.sector === sector;
      const matchesSituation = situation === 'all' || person.situation === situation;
      const matchesShift = shift === 'all' || person.shift === shift;
      return matchesQuery && matchesSector && matchesSituation && matchesShift;
    });
  });

  protected initials(name: string): string {
    return name
      .split(' ')
      .filter(Boolean)
      .map((part) => part[0])
      .join('');
  }

  protected situationLabel(situation: Situation): string {
    const labels: Record<Situation, string> = {
      ok: 'em dia',
      warn: 'a vencer',
      danger: 'vencido',
    };
    return labels[situation];
  }

  protected onSearch(event: Event): void {
    this.search.set((event.target as HTMLInputElement).value);
  }

  protected onSectorChange(event: Event): void {
    this.sector.set((event.target as HTMLSelectElement).value);
  }

  protected onSituationChange(event: Event): void {
    this.situation.set((event.target as HTMLSelectElement).value as 'all' | Situation);
  }

  protected setShift(shift: 'all' | 'A' | 'B' | 'C'): void {
    this.shift.set(shift);
  }
}

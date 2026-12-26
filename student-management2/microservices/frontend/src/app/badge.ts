import { Component, input } from '@angular/core';

export type Tone = 'ok' | 'warn' | 'bad' | 'info' | 'idle';

/** Petite étiquette d'état. Le texte dit l'état, la couleur l'accompagne. */
@Component({
  selector: 'app-badge',
  template: '<ng-content />',
  host: { '[class]': 'tone()' },
  styles: `
    :host { display: inline-block; padding: .125rem .5rem; border-radius: 4px; font-size: .8125rem; font-weight: 600; white-space: nowrap; }
    :host(.ok) { color: var(--ok); background: var(--ok-bg); }
    :host(.warn) { color: var(--warn); background: var(--warn-bg); }
    :host(.bad) { color: var(--bad); background: var(--bad-bg); }
    :host(.info) { color: var(--info); background: var(--info-bg); }
    :host(.idle) { color: var(--idle); background: var(--idle-bg); }
  `,
})
export class Badge {
  readonly tone = input<Tone>('idle');
}

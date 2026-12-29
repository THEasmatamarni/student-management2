import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, catchError, exhaustMap, firstValueFrom, timer } from 'rxjs';
import { ApiService, errorMessage } from '../api.service';
import { Badge, Tone } from '../badge';
import { circuitLabel } from '../labels';
import { CircuitStatus } from '../models';
import { SCENARIOS, ScenarioCard, Verdict } from './scenarios';

type Run = { state: 'running' } | { state: 'done'; verdict: Verdict } | { state: 'error'; message: string };

@Component({
  selector: 'app-resilience',
  imports: [Badge],
  templateUrl: './resilience.html',
  styleUrl: './resilience.css',
})
export class Resilience {
  private readonly api = inject(ApiService);

  protected readonly scenarios = SCENARIOS;
  protected readonly runs = signal<Record<string, Run>>({});
  protected readonly circuits = signal<CircuitStatus[]>([]);
  protected readonly busy = signal(false);
  protected readonly circuitLabel = circuitLabel;
  protected readonly validated = computed(() =>
    Object.values(this.runs()).filter((r) => r.state === 'done' && r.verdict.ok).length);

  constructor() {
    timer(0, 2000).pipe(
      exhaustMap(() => this.api.circuits().pipe(catchError(() => { this.circuits.set([]); return EMPTY; }))),
      takeUntilDestroyed(inject(DestroyRef)),
    ).subscribe((c) => this.circuits.set(c));
  }

  protected async runOne(s: ScenarioCard): Promise<void> {
    this.busy.set(true);
    await this.execute(s);
    this.busy.set(false);
  }

  /** L'un après l'autre : le Circuit Breaker est dernier car il laisse le circuit ouvert 10 s. */
  protected async runAll(): Promise<void> {
    this.busy.set(true);
    this.runs.set({});
    for (const s of this.scenarios) {
      await this.execute(s);
    }
    this.busy.set(false);
  }

  protected badge(id: string): { text: string; tone: Tone } {
    const run = this.runs()[id];
    if (!run) return { text: 'À tester', tone: 'idle' };
    if (run.state === 'running') return { text: 'En cours…', tone: 'info' };
    if (run.state === 'error') return { text: 'Erreur', tone: 'bad' };
    return run.verdict.ok ? { text: 'Validé', tone: 'ok' } : { text: 'Non conforme', tone: 'warn' };
  }

  protected verdict(id: string): Verdict | null {
    const run = this.runs()[id];
    return run?.state === 'done' ? run.verdict : null;
  }

  protected failureOf(id: string): string {
    const run = this.runs()[id];
    return run?.state === 'error' ? run.message : '';
  }

  private async execute(s: ScenarioCard): Promise<void> {
    this.set(s.id, { state: 'running' });
    try {
      this.set(s.id, { state: 'done', verdict: await firstValueFrom(s.run(this.api)) });
    } catch (e) {
      this.set(s.id, { state: 'error', message: errorMessage(e as HttpErrorResponse) });
    }
  }

  private set(id: string, run: Run): void {
    this.runs.update((runs) => ({ ...runs, [id]: run }));
  }
}

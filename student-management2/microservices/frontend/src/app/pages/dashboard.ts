import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, catchError, exhaustMap, timer } from 'rxjs';
import { ApiService, errorMessage } from '../api.service';
import { Badge } from '../badge';
import { ServiceStatus } from '../models';

const EXPECTED = [
  { name: 'api-gateway', role: 'Point d’entrée unique : routage et sécurité' },
  { name: 'student-service', role: 'Étudiants et départements' },
  { name: 'course-service', role: 'Catalogue des cours' },
  { name: 'enrollment-service', role: 'Inscriptions, résilience et CQRS' },
];

@Component({
  selector: 'app-dashboard',
  imports: [Badge],
  template: `
    <h1>État des services</h1>
    <p class="lead">Liste lue dans l’annuaire Eureka, actualisée toutes les 5 secondes.</p>
    @if (error()) { <p class="message error" role="alert">{{ error() }}</p> }
    <section class="panel table-wrap">
      <table>
        <thead><tr><th>Service</th><th>Rôle</th><th>Instances (ports)</th><th>État</th></tr></thead>
        <tbody>
          @for (s of rows(); track s.name) {
            <tr>
              <td><strong>{{ s.name }}</strong></td>
              <td>{{ s.role }}</td>
              <td>{{ s.ports.length ? s.ports.join(', ') : 'Aucune' }}</td>
              <td><app-badge [tone]="s.ports.length ? 'ok' : 'bad'">{{ s.ports.length ? 'En ligne' : 'Hors ligne' }}</app-badge></td>
            </tr>
          }
        </tbody>
      </table>
    </section>
    <section class="panel">
      <h2>Outils de surveillance</h2>
      <ul>
        @for (t of tools; track t.url) {
          <li><a [href]="t.url" target="_blank" rel="noopener">{{ t.name }}</a> : {{ t.use }}</li>
        }
      </ul>
    </section>
  `,
  styles: 'ul { margin: 0; padding-left: 1.25rem; } li { margin: .25rem 0; } a { color: var(--brand); }',
})
export class Dashboard {
  private readonly api = inject(ApiService);
  private readonly found = signal<ServiceStatus[]>([]);

  protected readonly error = signal('');
  protected readonly rows = computed(() =>
    EXPECTED.map((e) => ({ ...e, ports: this.found().find((s) => s.name === e.name)?.ports ?? [] })));

  protected readonly tools = [
    { name: 'Eureka', url: 'http://localhost:8761', use: 'annuaire des services' },
    { name: 'Zipkin', url: 'http://localhost:9411', use: 'trajet d’une requête entre les services' },
    { name: 'Prometheus', url: 'http://localhost:9090', use: 'collecte des métriques' },
    { name: 'Grafana', url: 'http://localhost:3000', use: 'graphiques' },
    { name: 'Axon Server', url: 'http://localhost:8024', use: 'commandes et événements' },
  ];

  constructor() {
    timer(0, 5000).pipe(
      exhaustMap(() => this.api.services().pipe(
        catchError((e: HttpErrorResponse) => {
          this.found.set([]);
          this.error.set(errorMessage(e));
          return EMPTY;
        }))),
      takeUntilDestroyed(inject(DestroyRef)),
    ).subscribe((services) => {
      this.error.set('');
      this.found.set(services);
    });
  }
}

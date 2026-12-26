import { Observable, map } from 'rxjs';
import { ApiService } from '../api.service';
import { Tone } from '../badge';
import { FAILURE, circuitLabel } from '../labels';
import { FailureType, ScenarioResult } from '../models';

export interface Fact { text: string; tone: Tone; }

/** ok = le résultat est bien celui attendu ; summary et facts décrivent ce qui s'est passé. */
export interface Verdict { ok: boolean; summary: string; facts: Fact[]; }

export interface ScenarioCard {
  id: string;
  title: string;
  what: string;
  expected: string;
  run: (api: ApiService) => Observable<Verdict>;
}

export function toFacts(r: ScenarioResult): Fact[] {
  const circuit = circuitLabel(r.circuitState);
  return [
    { text: r.fallback ? 'Fallback utilisé' : 'Réponse directe', tone: r.fallback ? 'warn' : 'ok' },
    ...(r.failure && r.failure !== 'CIRCUIT_OPEN' ? [{ text: FAILURE[r.failure], tone: 'bad' as Tone }] : []),
    { text: `${r.networkCalls} appel${r.networkCalls > 1 ? 's' : ''} réseau`, tone: 'idle' },
    { text: `${(r.durationMs / 1000).toFixed(1)} s`.replace('.', ','), tone: 'idle' },
    { text: `Circuit ${circuit.text.toLowerCase()}`, tone: circuit.tone },
  ];
}

function failure(id: string, type: FailureType, title: string, what: string, expected: string): ScenarioCard {
  return {
    id, title, what, expected,
    run: (api) => api.scenario(id).pipe(map((r) => ({
      ok: r.fallback && r.failure === type,
      summary: r.message,
      facts: toFacts(r),
    }))),
  };
}

export const SCENARIOS: ScenarioCard[] = [
  {
    id: 'NORMAL', title: 'Appel normal', what: 'student-service répond correctement.',
    expected: 'Une seule tentative, sans fallback.',
    run: (api) => api.scenario('NORMAL').pipe(map((r) => ({ ok: !r.fallback, summary: r.message, facts: toFacts(r) }))),
  },
  failure('UNAVAILABLE', 'UNAVAILABLE', '1. Service indisponible', 'student-service répond « 503 ».',
    '3 tentatives, puis fallback.'),
  failure('LATENCY', 'LATENCY', '2. Réponse trop lente', 'student-service attend 7 secondes avant de répondre.',
    'Abandon après 5 secondes, puis fallback.'),
  failure('CORRUPTED', 'CORRUPTED', '3. Réponse incorrecte', 'Le service répond, mais les données sont vides.',
    'Données refusées, puis fallback.'),
  failure('NETWORK', 'NETWORK', '4. Erreur réseau', 'L’adresse du service est fausse (port 9999).',
    'Connexion impossible, puis fallback.'),
  failure('DATABASE', 'DATABASE', '5. Base inaccessible', 'student-service n’atteint plus sa base MySQL.',
    'Panne reconnue, puis fallback.'),
  {
    id: 'FLAKY', title: 'Retry', what: 'Les 2 premiers appels échouent, le 3e réussit.',
    expected: 'Réussite à la 3e tentative, sans fallback.',
    run: (api) => api.scenario('FLAKY').pipe(map((r) => ({
      ok: !r.fallback && r.networkCalls === 3, summary: r.message, facts: toFacts(r),
    }))),
  },
  {
    id: 'RATE', title: 'Rate Limiter', what: '10 appels sont envoyés d’un coup.',
    expected: '5 acceptés, les autres refusés.',
    run: (api) => api.rateLimiter().pipe(map((r) => ({
      ok: r.rejected > 0,
      summary: 'La limite est de 5 appels par seconde.',
      facts: [{ text: `${r.accepted} acceptés`, tone: 'ok' }, { text: `${r.rejected} refusés`, tone: 'warn' }],
    }))),
  },
  {
    id: 'BALANCING', title: 'Équilibrage de charge', what: '10 appels vers les instances de student-service.',
    expected: 'Appels répartis entre au moins 2 ports.',
    run: (api) => api.loadBalancing().pipe(map((r) => {
      const ports = Object.entries(r);
      return {
        ok: ports.length > 1,
        summary: ports.length > 1
          ? 'Les appels sont répartis entre les instances.'
          : 'Une seule instance répond : démarrez la deuxième sur le port 8091.',
        facts: ports.map(([port, n]) => ({ text: `Port ${port} : ${n} appels`, tone: 'info' as Tone })),
      };
    })),
  },
  {
    id: 'CIRCUIT', title: 'Circuit Breaker', what: '4 appels de suite vers un service en panne.',
    expected: 'Le circuit s’ouvre et les derniers appels ne partent plus.',
    run: (api) => api.circuitBreaker().pipe(map((results) => {
      const last = results[results.length - 1];
      return {
        ok: last.circuitState === 'OPEN' && last.networkCalls === 0,
        summary: `Appels réseau à chaque demande : ${results.map((r) => r.networkCalls).join(', ')}.`,
        facts: toFacts(last),
      };
    })),
  },
];

import { Tone } from './badge';
import { CircuitState, EnrollmentStatus, FailureType } from './models';

type Label = { text: string; tone: Tone };

export const STATUS: Record<EnrollmentStatus, Label> = {
  ACTIVE: { text: 'En cours', tone: 'info' },
  COMPLETED: { text: 'Validé', tone: 'ok' },
  FAILED: { text: 'Échoué', tone: 'bad' },
  DROPPED: { text: 'Abandonné', tone: 'warn' },
  WITHDRAWN: { text: 'Retiré', tone: 'idle' },
};

export const FAILURE: Record<FailureType, string> = {
  UNAVAILABLE: 'Service indisponible',
  LATENCY: 'Réponse trop lente',
  CORRUPTED: 'Réponse incorrecte',
  NETWORK: 'Erreur réseau',
  DATABASE: 'Base inaccessible',
  CIRCUIT_OPEN: 'Circuit ouvert',
  RATE_LIMITED: 'Limite atteinte',
};

export function circuitLabel(state: CircuitState): Label {
  switch (state) {
    case 'CLOSED': return { text: 'Fermé', tone: 'ok' };
    case 'OPEN': return { text: 'Ouvert', tone: 'bad' };
    case 'HALF_OPEN': return { text: 'Semi-ouvert', tone: 'warn' };
    default: return { text: state, tone: 'idle' };
  }
}

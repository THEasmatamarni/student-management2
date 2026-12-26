import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { ApiService } from './api.service';
import { AuthService, authInterceptor } from './auth.service';
import { SCENARIOS, Verdict } from './pages/scenarios';

describe('Frontend', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideRouter([]), provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  function run(id: string): { verdict?: Verdict } {
    const out: { verdict?: Verdict } = {};
    SCENARIOS.find((s) => s.id === id)!.run(TestBed.inject(ApiService)).subscribe((v) => (out.verdict = v));
    return out;
  }

  it('sends the login header after a successful login', () => {
    TestBed.inject(AuthService).login('admin', 'x').subscribe();
    http.expectOne('/api/platform/me').flush({ username: 'admin', roles: ['ROLE_ADMIN'] });
    TestBed.inject(ApiService).students().subscribe();
    const request = http.expectOne('/api/students').request;
    expect(request.headers.get('Authorization')).toBe('Basic ' + btoa('admin:x'));
    expect(TestBed.inject(AuthService).isAdmin()).toBe(true);
  });

  it('validates a failure scenario only when the right failure is detected', () => {
    const base = { scenario: 'LATENCY', fallback: true, message: '', networkCalls: 1, durationMs: 5000, circuitState: 'CLOSED' };
    const good = run('LATENCY');
    http.expectOne('/api/resilience/scenarios/LATENCY').flush({ ...base, failure: 'LATENCY' });
    expect(good.verdict?.ok).toBe(true);
    const bad = run('LATENCY');
    http.expectOne('/api/resilience/scenarios/LATENCY').flush({ ...base, failure: 'NETWORK' });
    expect(bad.verdict?.ok).toBe(false);
  });

  it('does not validate load balancing with a single instance', () => {
    const out = run('BALANCING');
    http.expectOne('/api/resilience/load-balancing').flush({ '8081': 10 });
    expect(out.verdict?.ok).toBe(false);
  });
});

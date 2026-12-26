import { HttpClient, HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Observable, catchError, tap, throwError } from 'rxjs';
import { CurrentUser } from './models';

const KEY = 'gestion-etudiants-session';

interface Session { header: string; user: CurrentUser; }

/** Garde l'utilisateur connecté jusqu'à la fermeture de l'onglet. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly session = signal<Session | null>(readSession());

  readonly user = computed(() => this.session()?.user ?? null);
  readonly isAdmin = computed(() => this.user()?.roles.includes('ROLE_ADMIN') ?? false);

  get header(): string | null {
    return this.session()?.header ?? null;
  }

  /** HTTP Basic : la gateway vérifie l'en-tête à chaque requête. */
  login(username: string, password: string): Observable<CurrentUser> {
    const header = 'Basic ' + btoa(`${username}:${password}`);
    return this.http
      .get<CurrentUser>('/api/platform/me', { headers: { Authorization: header } })
      .pipe(tap((user) => {
        const session = { header, user };
        sessionStorage.setItem(KEY, JSON.stringify(session));
        this.session.set(session);
      }));
  }

  logout(): void {
    sessionStorage.removeItem(KEY);
    this.session.set(null);
  }
}

function readSession(): Session | null {
  try {
    return JSON.parse(sessionStorage.getItem(KEY) ?? 'null');
  } catch {
    return null;
  }
}

/** Ajoute l'en-tête de connexion ; renvoie vers la page de connexion si la gateway répond 401. */
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (request.headers.has('Authorization') || !auth.header) {
    return next(request);
  }
  return next(request.clone({ setHeaders: { Authorization: auth.header } })).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        auth.logout();
        router.navigateByUrl('/connexion');
      }
      return throwError(() => error);
    }),
  );
};

export const authGuard: CanActivateFn = () =>
  inject(AuthService).user() ? true : inject(Router).createUrlTree(['/connexion']);

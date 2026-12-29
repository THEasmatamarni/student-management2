import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { errorMessage } from '../api.service';
import { AuthService } from '../auth.service';

@Component({
  selector: 'app-login',
  imports: [FormsModule],
  template: `
    <section class="panel">
      <h1>Gestion des étudiants</h1>
      <p class="muted">Connectez-vous pour continuer.</p>
      @if (error()) { <p class="message error" role="alert">{{ error() }}</p> }
      <form (ngSubmit)="submit()">
        <label>Identifiant <input name="username" [(ngModel)]="username" autocomplete="username" required></label>
        <label>Mot de passe <input name="password" type="password" [(ngModel)]="password" autocomplete="current-password" required></label>
        <button [disabled]="busy() || !username || !password">Se connecter</button>
      </form>
    </section>
  `,
  styles: `
    section { max-width: 400px; margin: 8vh auto 0; padding: 2rem; }
    form { display: grid; gap: 1rem; margin-top: 1.25rem; }
    .message { margin: 1rem 0 0; }
  `,
})
export class Login {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected username = '';
  protected password = '';
  protected readonly error = signal('');
  protected readonly busy = signal(false);

  protected submit(): void {
    this.busy.set(true);
    this.error.set('');
    this.auth.login(this.username, this.password).subscribe({
      next: () => this.router.navigateByUrl('/'),
      error: (e: HttpErrorResponse) => {
        this.busy.set(false);
        this.error.set(e.status === 401 ? 'Identifiant ou mot de passe incorrect.' : errorMessage(e));
      },
    });
  }
}

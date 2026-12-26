import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from '../api.service';
import { AuthService } from '../auth.service';
import { Course } from '../models';

@Component({
  selector: 'app-courses',
  imports: [FormsModule],
  templateUrl: './courses.html',
})
export class Courses {
  private readonly api = inject(ApiService);
  protected readonly auth = inject(AuthService);

  protected readonly courses = signal<Course[]>([]);
  protected readonly loaded = signal(false);
  protected readonly error = signal('');
  protected readonly info = signal('');
  protected draft: Course = blank();

  constructor() {
    this.load();
  }

  protected edit(c: Course): void {
    this.draft = { ...c };
    window.scrollTo({ top: 0 });
  }

  protected reset(): void {
    this.draft = blank();
  }

  protected save(): void {
    this.api.saveCourse(this.draft).subscribe({
      next: (c) => { this.done(`Le cours ${c.name} est enregistré.`); this.reset(); },
      error: this.fail,
    });
  }

  protected remove(c: Course): void {
    this.api.deleteCourse(c.idCourse!).subscribe({
      next: () => this.done(`Le cours ${c.name} est supprimé.`),
      error: this.fail,
    });
  }

  private done(message: string): void {
    this.error.set('');
    this.info.set(message);
    this.load();
  }

  private load(): void {
    this.api.courses().subscribe({
      next: (c) => { this.courses.set(c); this.loaded.set(true); },
      error: this.fail,
    });
  }

  private readonly fail = (e: HttpErrorResponse) => {
    this.info.set('');
    this.error.set(errorMessage(e));
  };
}

function blank(): Course {
  return { name: '', code: '', credit: 3, description: '' };
}

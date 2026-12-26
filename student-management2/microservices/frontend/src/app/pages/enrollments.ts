import { DatePipe, JsonPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Observable, forkJoin } from 'rxjs';
import { ApiService, errorMessage } from '../api.service';
import { AuthService } from '../auth.service';
import { Badge } from '../badge';
import { FAILURE, STATUS } from '../labels';
import { Course, Enrollment, EnrollmentDetails, EventRecord, Student } from '../models';

/** Délai avant relecture : le projecteur met MySQL à jour juste après l'écriture. */
const PROJECTION_DELAY_MS = 700;

@Component({
  selector: 'app-enrollments',
  imports: [FormsModule, Badge, DatePipe, JsonPipe],
  templateUrl: './enrollments.html',
  styleUrl: './enrollments.css',
})
export class Enrollments {
  private readonly api = inject(ApiService);
  protected readonly auth = inject(AuthService);
  protected readonly status = STATUS;
  protected readonly failure = FAILURE;

  protected readonly enrollments = signal<Enrollment[]>([]);
  protected readonly students = signal<Student[]>([]);
  protected readonly courses = signal<Course[]>([]);
  protected readonly details = signal<EnrollmentDetails | null>(null);
  protected readonly events = signal<EventRecord[]>([]);
  protected readonly loaded = signal(false);
  protected readonly busy = signal(false);
  protected readonly error = signal('');
  protected readonly info = signal('');
  protected studentId: number | null = null;
  protected courseId: number | null = null;
  protected grade: number | null = null;

  constructor() {
    this.load();
    this.api.students().subscribe({ next: (s) => this.students.set(s), error: this.fail });
    this.api.courses().subscribe({ next: (c) => this.courses.set(c), error: this.fail });
  }

  protected enroll(): void {
    this.send(this.api.enroll(this.studentId!, this.courseId!), 'Inscription enregistrée.');
  }

  protected saveGrade(e: Enrollment): void {
    this.send(this.api.grade(e.enrollmentId, this.grade!), 'Note enregistrée.', e.enrollmentId);
    this.grade = null;
  }

  protected cancel(e: Enrollment, status: 'DROPPED' | 'WITHDRAWN'): void {
    this.send(this.api.cancel(e.enrollmentId, status), 'Inscription arrêtée.', e.enrollmentId);
  }

  protected open(id: string): void {
    forkJoin({ details: this.api.enrollmentDetails(id), events: this.api.enrollmentEvents(id) }).subscribe({
      next: (r) => { this.details.set(r.details); this.events.set(r.events); this.error.set(''); },
      error: this.fail,
    });
  }

  private send(request: Observable<unknown>, message: string, reopen?: string): void {
    this.busy.set(true);
    request.subscribe({
      next: () => setTimeout(() => {
        this.busy.set(false);
        this.error.set('');
        this.info.set(message);
        this.load();
        if (reopen) this.open(reopen);
      }, PROJECTION_DELAY_MS),
      error: this.fail,
    });
  }

  private load(): void {
    this.api.enrollments().subscribe({
      next: (e) => { this.enrollments.set(e); this.loaded.set(true); },
      error: this.fail,
    });
  }

  private readonly fail = (e: HttpErrorResponse) => {
    this.busy.set(false);
    this.info.set('');
    this.error.set(errorMessage(e));
  };
}

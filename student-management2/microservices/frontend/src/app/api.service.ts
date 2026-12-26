import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import {
  CircuitStatus, Course, Department, Enrollment, EnrollmentDetails, EnrollmentStatus,
  EventRecord, ScenarioResult, ServiceStatus, Student,
} from './models';

/** Tous les appels passent par la gateway (/api). */
@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  services() { return this.http.get<ServiceStatus[]>('/api/platform/services'); }

  departments() { return this.http.get<Department[]>('/api/departments'); }
  students() { return this.http.get<Student[]>('/api/students'); }
  saveStudent(s: Student) {
    return s.idStudent
      ? this.http.put<Student>(`/api/students/${s.idStudent}`, s)
      : this.http.post<Student>('/api/students', s);
  }
  deleteStudent(id: number) { return this.http.delete<void>(`/api/students/${id}`); }

  courses() { return this.http.get<Course[]>('/api/courses'); }
  saveCourse(c: Course) {
    return c.idCourse
      ? this.http.put<Course>(`/api/courses/${c.idCourse}`, c)
      : this.http.post<Course>('/api/courses', c);
  }
  deleteCourse(id: number) { return this.http.delete<void>(`/api/courses/${id}`); }

  enrollments() { return this.http.get<Enrollment[]>('/api/enrollments'); }
  enroll(studentId: number, courseId: number) {
    return this.http.post<{ enrollmentId: string }>('/api/enrollments', { studentId, courseId });
  }
  grade(id: string, grade: number) { return this.http.put<void>(`/api/enrollments/${id}/grade`, { grade }); }
  cancel(id: string, status: EnrollmentStatus) {
    return this.http.put<void>(`/api/enrollments/${id}/cancel`, { status });
  }
  enrollmentDetails(id: string) { return this.http.get<EnrollmentDetails>(`/api/enrollments/${id}/details`); }
  enrollmentEvents(id: string) { return this.http.get<EventRecord[]>(`/api/enrollments/${id}/events`); }

  scenario(name: string) { return this.http.get<ScenarioResult>(`/api/resilience/scenarios/${name}`); }
  circuitBreaker() { return this.http.get<ScenarioResult[]>('/api/resilience/circuit-breaker'); }
  rateLimiter() { return this.http.get<{ accepted: number; rejected: number }>('/api/resilience/rate-limiter'); }
  loadBalancing() { return this.http.get<Record<string, number>>('/api/resilience/load-balancing'); }
  circuits() { return this.http.get<CircuitStatus[]>('/api/resilience/circuits'); }
}

/** Message lisible à partir d'une erreur HTTP. */
export function errorMessage(error: HttpErrorResponse): string {
  if (error.status === 0) return 'La gateway ne répond pas. Vérifiez qu’elle est démarrée.';
  if (error.status === 403) return 'Action réservée à l’administrateur.';
  if (error.status === 503 || error.status === 504) {
    return error.error?.message ?? 'Le service demandé est indisponible. Réessayez dans quelques secondes.';
  }
  return error.error?.message ?? `Erreur ${error.status}.`;
}

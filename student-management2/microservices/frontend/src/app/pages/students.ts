import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService, errorMessage } from '../api.service';
import { AuthService } from '../auth.service';
import { Department, Student } from '../models';

@Component({
  selector: 'app-students',
  imports: [FormsModule],
  templateUrl: './students.html',
})
export class Students {
  private readonly api = inject(ApiService);
  protected readonly auth = inject(AuthService);

  protected readonly students = signal<Student[]>([]);
  protected readonly departments = signal<Department[]>([]);
  protected readonly loaded = signal(false);
  protected readonly error = signal('');
  protected readonly info = signal('');
  protected draft: Student = blank();
  protected departmentId: number | null = null;

  constructor() {
    this.load();
    this.api.departments().subscribe({ next: (d) => this.departments.set(d), error: this.fail });
  }

  protected edit(s: Student): void {
    this.draft = { ...s };
    this.departmentId = s.department?.idDepartment ?? null;
    window.scrollTo({ top: 0 });
  }

  protected reset(): void {
    this.draft = blank();
    this.departmentId = null;
  }

  protected save(): void {
    const student: Student = {
      ...this.draft,
      dateOfBirth: this.draft.dateOfBirth || undefined,
      department: this.departmentId ? { idDepartment: this.departmentId } : null,
    };
    this.api.saveStudent(student).subscribe({
      next: (saved) => {
        this.done(`${saved.firstName} ${saved.lastName} est enregistré.`);
        this.reset();
      },
      error: this.fail,
    });
  }

  protected remove(s: Student): void {
    this.api.deleteStudent(s.idStudent!).subscribe({
      next: () => this.done(`${s.firstName} ${s.lastName} est supprimé.`),
      error: this.fail,
    });
  }

  private done(message: string): void {
    this.error.set('');
    this.info.set(message);
    this.load();
  }

  private load(): void {
    this.api.students().subscribe({
      next: (s) => { this.students.set(s); this.loaded.set(true); },
      error: this.fail,
    });
  }

  private readonly fail = (e: HttpErrorResponse) => {
    this.info.set('');
    this.error.set(errorMessage(e));
  };
}

function blank(): Student {
  return { firstName: '', lastName: '', email: '', phone: '', dateOfBirth: '' };
}

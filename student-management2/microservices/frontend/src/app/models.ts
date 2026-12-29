export interface Department { idDepartment: number; name: string; location?: string; }

export interface Student {
  idStudent?: number;
  firstName: string;
  lastName: string;
  email: string;
  phone?: string;
  dateOfBirth?: string;
  address?: string;
  department?: { idDepartment: number; name?: string } | null;
}

export interface Course { idCourse?: number; name: string; code: string; credit: number; description?: string; }

export type EnrollmentStatus = 'ACTIVE' | 'COMPLETED' | 'FAILED' | 'DROPPED' | 'WITHDRAWN';

export interface Enrollment {
  enrollmentId: string;
  studentId: number;
  studentName: string;
  courseId: number;
  courseName: string;
  enrollmentDate: string;
  grade: number | null;
  status: EnrollmentStatus;
}

export type FailureType =
  'UNAVAILABLE' | 'LATENCY' | 'CORRUPTED' | 'NETWORK' | 'DATABASE' | 'CIRCUIT_OPEN' | 'RATE_LIMITED';

export interface RemoteInfo { id: number; label: string; available: boolean; failure: FailureType | null; }
export interface EnrollmentDetails { enrollment: Enrollment; student: RemoteInfo; course: RemoteInfo; degraded: boolean; }
export interface EventRecord { sequence: number; type: string; timestamp: string; payload: Record<string, unknown>; }

export type CircuitState = 'CLOSED' | 'OPEN' | 'HALF_OPEN' | string;

export interface ScenarioResult {
  scenario: string;
  fallback: boolean;
  failure: FailureType | null;
  message: string;
  networkCalls: number;
  durationMs: number;
  circuitState: CircuitState;
}

export interface CircuitStatus { name: string; state: CircuitState; failureRate: number; recordedCalls: number; }
export interface ServiceStatus { name: string; ports: number[]; }
export interface CurrentUser { username: string; roles: string[]; }

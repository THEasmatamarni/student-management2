import { Routes } from '@angular/router';
import { authGuard } from './auth.service';

export const routes: Routes = [
  { path: 'connexion', loadComponent: () => import('./pages/login').then((m) => m.Login) },
  {
    path: '',
    canActivate: [authGuard],
    children: [
      { path: '', loadComponent: () => import('./pages/dashboard').then((m) => m.Dashboard) },
      { path: 'etudiants', loadComponent: () => import('./pages/students').then((m) => m.Students) },
      { path: 'cours', loadComponent: () => import('./pages/courses').then((m) => m.Courses) },
      { path: 'inscriptions', loadComponent: () => import('./pages/enrollments').then((m) => m.Enrollments) },
      { path: 'resilience', loadComponent: () => import('./pages/resilience').then((m) => m.Resilience) },
    ],
  },
  { path: '**', redirectTo: '' },
];

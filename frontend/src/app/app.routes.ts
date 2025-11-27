import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/dashboard',
    pathMatch: 'full'
  },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'dashboard',
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'events',
    loadChildren: () => import('./features/events/events.routes').then(m => m.EVENTS_ROUTES),
    canActivate: [authGuard]
  },
  {
    path: 'wizard',
    loadComponent: () => import('./features/wizard/wizard.component').then(m => m.WizardComponent),
    canActivate: [authGuard]
  },
  {
    path: 'admin/create-user',
    loadComponent: () => import('./features/admin/create-user/create-user.component').then(m => m.CreateUserComponent),
    canActivate: [authGuard]
  },
  {
    path: '**',
    redirectTo: '/dashboard'
  }
];


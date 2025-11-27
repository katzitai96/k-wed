import { Routes } from '@angular/router';

export const EVENTS_ROUTES: Routes = [
  {
    path: ':id',
    loadComponent: () => import('./event-detail/event-detail.component').then(m => m.EventDetailComponent)
  },
  {
    path: ':id/guests',
    loadComponent: () => import('./guests/guests.component').then(m => m.GuestsComponent)
  },
  {
    path: ':id/guests/import',
    loadComponent: () => import('./guests/guest-import/guest-import.component').then(m => m.GuestImportComponent)
  }
];


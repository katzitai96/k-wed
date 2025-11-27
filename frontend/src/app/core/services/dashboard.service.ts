import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { DashboardStats } from '../models/dashboard.model';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {
  private readonly api = inject(ApiService);

  getDashboard(eventId: number): Observable<DashboardStats> {
    return this.api.get<DashboardStats>(`/api/events/${eventId}/dashboard`);
  }
}


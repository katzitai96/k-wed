import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
import { EventService } from '../../core/services/event.service';
import { DashboardService } from '../../core/services/dashboard.service';
import { AuthService } from '../../core/services/auth.service';
import { Event } from '../../core/models/event.model';
import { DashboardStats } from '../../core/models/dashboard.model';
import { forkJoin, of } from 'rxjs';
import { catchError } from 'rxjs/operators';

interface EventWithStats extends Event {
  stats?: DashboardStats;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private readonly eventService = inject(EventService);
  private readonly dashboardService = inject(DashboardService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  events: EventWithStats[] = [];
  isLoading = true;
  errorMessage = '';
  isAdmin = false;

  ngOnInit(): void {
    this.isAdmin = this.authService.isAdmin();
    this.loadEvents();
  }

  loadEvents(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.eventService.getUserEvents().subscribe({
      next: (events) => {
        if (events.length === 0) {
          this.events = [];
          this.isLoading = false;
          return;
        }

        // If user has only one event, redirect directly to event dashboard
        if (events.length === 1) {
          this.router.navigate(['/events', events[0].id]);
          return;
        }

        // Load stats for each event
        const statsRequests = events.map(event =>
          this.dashboardService.getDashboard(event.id).pipe(
            catchError(() => of({ invited: 0, confirmed: 0, pending: 0, declined: 0 }))
          )
        );

        forkJoin(statsRequests).subscribe({
          next: (stats) => {
            this.events = events.map((event, index) => ({
              ...event,
              stats: stats[index]
            }));
            this.isLoading = false;
          },
          error: () => {
            this.events = events;
            this.isLoading = false;
          }
        });
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load events';
        this.isLoading = false;
      }
    });
  }

  viewEvent(eventId: number): void {
    this.router.navigate(['/events', eventId]);
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}


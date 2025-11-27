import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { EventService } from '../../../core/services/event.service';
import { DashboardService } from '../../../core/services/dashboard.service';
import { Event } from '../../../core/models/event.model';
import { DashboardStats } from '../../../core/models/dashboard.model';

@Component({
  selector: 'app-event-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './event-detail.component.html',
  styleUrl: './event-detail.component.scss'
})
export class EventDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly eventService = inject(EventService);
  private readonly dashboardService = inject(DashboardService);

  event: Event | null = null;
  stats: DashboardStats | null = null;
  isLoading = true;
  errorMessage = '';

  ngOnInit(): void {
    const eventId = this.route.snapshot.params['id'];
    this.loadEvent(eventId);
    this.loadStats(eventId);
  }

  loadEvent(eventId: number): void {
    this.eventService.getEvent(eventId).subscribe({
      next: (event) => {
        this.event = event;
        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load event';
        this.isLoading = false;
      }
    });
  }

  loadStats(eventId: number): void {
    this.dashboardService.getDashboard(eventId).subscribe({
      next: (stats) => {
        this.stats = stats;
      },
      error: () => {
        // Stats are optional, don't show error
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/dashboard']);
  }

  manageGuests(): void {
    if (this.event) {
      this.router.navigate(['/events', this.event.id, 'guests']);
    }
  }
}


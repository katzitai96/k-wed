import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { DashboardService } from './dashboard.service';
import { environment } from '../../../environments/environment';

describe('DashboardService', () => {
  let service: DashboardService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [DashboardService]
    });
    service = TestBed.inject(DashboardService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  // Test #15: DashboardService.getDashboard() Test
  it('should get dashboard stats', () => {
    const eventId = 1;
    const mockStats = {
      invited: 10,
      confirmed: 5,
      pending: 3,
      declined: 2
    };

    service.getDashboard(eventId).subscribe(stats => {
      expect(stats).toEqual(mockStats);
      expect(stats.invited).toBe(10);
      expect(stats.confirmed).toBe(5);
      expect(stats.pending).toBe(3);
      expect(stats.declined).toBe(2);
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/dashboard`);
    expect(req.request.method).toBe('GET');
    req.flush(mockStats);
  });

  it('should handle empty dashboard stats', () => {
    const eventId = 1;
    const mockStats = {
      invited: 0,
      confirmed: 0,
      pending: 0,
      declined: 0
    };

    service.getDashboard(eventId).subscribe(stats => {
      expect(stats).toEqual(mockStats);
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/dashboard`);
    req.flush(mockStats);
  });

  it('should handle dashboard error', () => {
    const eventId = 1;

    service.getDashboard(eventId).subscribe({
      next: () => fail('should have failed with 404 error'),
      error: (error) => {
        expect(error.status).toBe(404);
      }
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/dashboard`);
    req.flush('Event not found', { status: 404, statusText: 'Not Found' });
  });
});


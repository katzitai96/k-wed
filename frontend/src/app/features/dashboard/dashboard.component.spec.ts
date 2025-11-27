import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DashboardComponent } from './dashboard.component';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter, Router } from '@angular/router';
import { EventService } from '../../core/services/event.service';
import { DashboardService } from '../../core/services/dashboard.service';
import { AuthService } from '../../core/services/auth.service';
import { of, throwError } from 'rxjs';
import { Event } from '../../core/models/event.model';

describe('DashboardComponent', () => {
  let component: DashboardComponent;
  let fixture: ComponentFixture<DashboardComponent>;
  let eventService: jasmine.SpyObj<EventService>;
  let dashboardService: jasmine.SpyObj<DashboardService>;
  let authService: jasmine.SpyObj<AuthService>;
  let router: Router;

  const mockEvents: Event[] = [
    {
      id: 1,
      userId: 1,
      eventName: 'Wedding 1',
      eventDate: '2024-06-15',
      location: 'Venue 1',
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: '2024-01-01T00:00:00Z'
    },
    {
      id: 2,
      userId: 1,
      eventName: 'Wedding 2',
      eventDate: '2024-07-20',
      location: 'Venue 2',
      createdAt: '2024-01-02T00:00:00Z',
      updatedAt: '2024-01-02T00:00:00Z'
    }
  ];

  beforeEach(async () => {
    const eventServiceSpy = jasmine.createSpyObj('EventService', ['getUserEvents']);
    const dashboardServiceSpy = jasmine.createSpyObj('DashboardService', ['getDashboard']);
    const authServiceSpy = jasmine.createSpyObj('AuthService', ['isAdmin']);

    await TestBed.configureTestingModule({
      imports: [DashboardComponent],
      providers: [
        provideHttpClient(),
        provideRouter([]),
        { provide: EventService, useValue: eventServiceSpy },
        { provide: DashboardService, useValue: dashboardServiceSpy },
        { provide: AuthService, useValue: authServiceSpy }
      ]
    }).compileComponents();

    eventService = TestBed.inject(EventService) as jasmine.SpyObj<EventService>;
    dashboardService = TestBed.inject(DashboardService) as jasmine.SpyObj<DashboardService>;
    authService = TestBed.inject(AuthService) as jasmine.SpyObj<AuthService>;
    router = TestBed.inject(Router);

    authService.isAdmin.and.returnValue(false);
    dashboardService.getDashboard.and.returnValue(of({ invited: 10, confirmed: 5, pending: 3, declined: 2 }));
  });

  it('should create', () => {
    eventService.getUserEvents.and.returnValue(of(mockEvents));
    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    expect(component).toBeTruthy();
  });

  it('should redirect to event dashboard when user has only one event', () => {
    const singleEvent = [mockEvents[0]];
    eventService.getUserEvents.and.returnValue(of(singleEvent));
    spyOn(router, 'navigate');

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    expect(router.navigate).toHaveBeenCalledWith(['/events', 1]);
  });

  it('should display multiple events when user has more than one event', (done) => {
    eventService.getUserEvents.and.returnValue(of(mockEvents));

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    setTimeout(() => {
      expect(component.events.length).toBe(2);
      expect(component.events[0].eventName).toBe('Wedding 1');
      expect(component.events[1].eventName).toBe('Wedding 2');
      expect(component.isLoading).toBe(false);
      done();
    }, 100);
  });

  it('should handle empty events list', () => {
    eventService.getUserEvents.and.returnValue(of([]));

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.events.length).toBe(0);
    expect(component.isLoading).toBe(false);
  });

  it('should handle error when loading events', () => {
    const error = { error: { message: 'Failed to load' } };
    eventService.getUserEvents.and.returnValue(throwError(() => error));

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.errorMessage).toBe('Failed to load');
    expect(component.isLoading).toBe(false);
  });

  it('should set isAdmin flag based on auth service', () => {
    authService.isAdmin.and.returnValue(true);
    eventService.getUserEvents.and.returnValue(of(mockEvents));

    fixture = TestBed.createComponent(DashboardComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();

    expect(component.isAdmin).toBe(true);
  });
});


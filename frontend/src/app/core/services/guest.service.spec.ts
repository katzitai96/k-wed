import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { GuestService } from './guest.service';
import { environment } from '../../../environments/environment';
import { RsvpStatus } from '../models/guest.model';

describe('GuestService', () => {
  let service: GuestService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [GuestService]
    });
    service = TestBed.inject(GuestService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  // Test #14: GuestService.addGuest() Test
  it('should add a guest', () => {
    const eventId = 1;
    const newGuest = {
      name: 'John',
      phone: '+1234567890',
      groupName: 'Family',
      notes: 'Vegetarian'
    };
    const mockResponse = {
      id: 1,
      eventId: 1,
      name: 'John',
      phone: '+1234567890',
      groupName: 'Family',
      rsvpStatus: RsvpStatus.PENDING,
      partySize: undefined,
      notes: 'Vegetarian',
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: '2024-01-01T00:00:00Z'
    };

    service.addGuest(eventId, newGuest).subscribe(response => {
      expect(response).toEqual(mockResponse);
      expect(response.id).toBe(1);
      expect(response.name).toBe('John');
      expect(response.phone).toBe('+1234567890');
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/guests`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual(newGuest);
    req.flush(mockResponse);
  });

  it('should get all guests for an event', () => {
    const eventId = 1;
    const mockGuests = [
      {
        id: 1,
        eventId: 1,
        name: 'John',
        phone: '+1234567890',
        groupName: 'Family',
        rsvpStatus: RsvpStatus.CONFIRMED,
        partySize: 2,
        notes: '',
        createdAt: '2024-01-01T00:00:00Z',
        updatedAt: '2024-01-01T00:00:00Z'
      }
    ];

    service.getGuests(eventId).subscribe(guests => {
      expect(guests.length).toBe(1);
      expect(guests).toEqual(mockGuests);
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/guests`);
    expect(req.request.method).toBe('GET');
    req.flush(mockGuests);
  });

  it('should get a single guest', () => {
    const eventId = 1;
    const guestId = 1;
    const mockGuest = {
      id: 1,
      eventId: 1,
      name: 'John',
      phone: '+1234567890',
      groupName: 'Family',
      rsvpStatus: RsvpStatus.PENDING,
      partySize: undefined,
      notes: '',
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: '2024-01-01T00:00:00Z'
    };

    service.getGuest(eventId, guestId).subscribe(guest => {
      expect(guest).toEqual(mockGuest);
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/guests/${guestId}`);
    expect(req.request.method).toBe('GET');
    req.flush(mockGuest);
  });

  it('should update a guest', () => {
    const eventId = 1;
    const guestId = 1;
    const updateData = {
      name: 'John Updated',
      rsvpStatus: RsvpStatus.CONFIRMED
    };
    const mockResponse = {
      id: 1,
      eventId: 1,
      name: 'John Updated',
      phone: '+1234567890',
      groupName: 'Family',
      rsvpStatus: RsvpStatus.CONFIRMED,
      partySize: 2,
      notes: '',
      createdAt: '2024-01-01T00:00:00Z',
      updatedAt: '2024-01-02T00:00:00Z'
    };

    service.updateGuest(eventId, guestId, updateData).subscribe(guest => {
      expect(guest).toEqual(mockResponse);
      expect(guest.name).toBe('John Updated');
      expect(guest.rsvpStatus).toBe(RsvpStatus.CONFIRMED);
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/guests/${guestId}`);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual(updateData);
    req.flush(mockResponse);
  });

  it('should delete a guest', () => {
    const eventId = 1;
    const guestId = 1;

    service.deleteGuest(eventId, guestId).subscribe(response => {
      expect(response).toBeUndefined();
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/guests/${guestId}`);
    expect(req.request.method).toBe('DELETE');
    req.flush(null);
  });

  it('should import guests from CSV', () => {
    const eventId = 1;
    const file = new File(['name,phone\nJohn,+123'], 'guests.csv', { type: 'text/csv' });
    const mockResponse = {
      successCount: 3,
      failureCount: 0,
      errors: []
    };

    service.importGuests(eventId, file).subscribe(response => {
      expect(response).toEqual(mockResponse);
      expect(response.successCount).toBe(3);
      expect(response.failureCount).toBe(0);
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/events/${eventId}/guests/import`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body instanceof FormData).toBe(true);
    req.flush(mockResponse);
  });
});


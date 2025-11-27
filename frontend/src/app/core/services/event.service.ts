import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Event, CreateEventRequest, UpdateEventRequest } from '../models/event.model';

@Injectable({
  providedIn: 'root'
})
export class EventService {
  private readonly api = inject(ApiService);

  getAllEvents(): Observable<Event[]> {
    return this.api.get<Event[]>('/api/events');
  }

  getUserEvents(): Observable<Event[]> {
    return this.api.get<Event[]>('/api/events/user');
  }

  getEvent(id: number): Observable<Event> {
    return this.api.get<Event>(`/api/events/${id}`);
  }

  createEvent(request: CreateEventRequest): Observable<Event> {
    return this.api.post<Event>('/api/events', request);
  }

  updateEvent(id: number, request: UpdateEventRequest): Observable<Event> {
    return this.api.put<Event>(`/api/events/${id}`, request);
  }

  deleteEvent(id: number): Observable<void> {
    return this.api.delete<void>(`/api/events/${id}`);
  }
}


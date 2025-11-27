import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { Guest, CreateGuestRequest, UpdateGuestRequest, ImportGuestsResponse } from '../models/guest.model';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({
  providedIn: 'root'
})
export class GuestService {
  private readonly api = inject(ApiService);
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  getGuests(eventId: number): Observable<Guest[]> {
    return this.api.get<Guest[]>(`/api/events/${eventId}/guests`);
  }

  getGuest(eventId: number, guestId: number): Observable<Guest> {
    return this.api.get<Guest>(`/api/events/${eventId}/guests/${guestId}`);
  }

  addGuest(eventId: number, request: CreateGuestRequest): Observable<Guest> {
    return this.api.post<Guest>(`/api/events/${eventId}/guests`, request);
  }

  updateGuest(eventId: number, guestId: number, request: UpdateGuestRequest): Observable<Guest> {
    return this.api.put<Guest>(`/api/events/${eventId}/guests/${guestId}`, request);
  }

  deleteGuest(eventId: number, guestId: number): Observable<void> {
    return this.api.delete<void>(`/api/events/${eventId}/guests/${guestId}`);
  }

  importGuests(eventId: number, file: File): Observable<ImportGuestsResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<ImportGuestsResponse>(
      `${this.apiUrl}/api/events/${eventId}/guests/import`,
      formData
    );
  }
}


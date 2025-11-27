export interface Guest {
  id: number;
  eventId: number;
  name: string;
  phone: string;
  groupName?: string;
  rsvpStatus: RsvpStatus;
  partySize?: number;
  notes?: string;
  createdAt: string;
  updatedAt: string;
}

export enum RsvpStatus {
  PENDING = 'PENDING',
  CONFIRMED = 'CONFIRMED',
  DECLINED = 'DECLINED',
  MAYBE = 'MAYBE'
}

export interface CreateGuestRequest {
  name: string;
  phone: string;
  groupName?: string;
  notes?: string;
}

export interface UpdateGuestRequest {
  name?: string;
  phone?: string;
  groupName?: string;
  rsvpStatus?: RsvpStatus;
  partySize?: number;
  notes?: string;
}

export interface ImportGuestsResponse {
  successCount: number;
  failureCount: number;
  errors: string[];
}


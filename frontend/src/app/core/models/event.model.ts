export interface Event {
  id: number;
  userId: number;
  eventName: string;
  eventDate: string;
  location: string;
  description?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateEventRequest {
  eventName: string;
  eventDate: string;
  location: string;
  description?: string;
}

export interface UpdateEventRequest {
  eventName?: string;
  eventDate?: string;
  location?: string;
  description?: string;
}


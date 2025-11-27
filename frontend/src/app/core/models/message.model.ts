export interface SendMessageRequest {
  eventId: number;
  guestId: number;
  messageText: string;
}

export interface SendMessageResponse {
  messageId: string;
  status: string;
  timestamp: string;
}


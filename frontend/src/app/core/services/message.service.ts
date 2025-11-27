import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { SendMessageRequest, SendMessageResponse } from '../models/message.model';

@Injectable({
  providedIn: 'root'
})
export class MessageService {
  private readonly api = inject(ApiService);

  sendMessage(request: SendMessageRequest): Observable<SendMessageResponse> {
    return this.api.post<SendMessageResponse>('/api/messages/send', request);
  }
}


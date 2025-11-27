import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-error-display',
  standalone: true,
  imports: [CommonModule],
  template: `
    @if (message) {
      <div class="error-alert" [class.warning]="type === 'warning'">
        <span class="icon">{{ type === 'warning' ? '⚠️' : '❌' }}</span>
        <span class="message">{{ message }}</span>
      </div>
    }
  `,
  styles: [`
    .error-alert {
      display: flex;
      align-items: center;
      gap: 10px;
      padding: 15px;
      background-color: #f8d7da;
      border: 1px solid #f5c6cb;
      color: #721c24;
      border-radius: 4px;
      margin-bottom: 20px;

      &.warning {
        background-color: #fff3cd;
        border-color: #ffeaa7;
        color: #856404;
      }

      .icon {
        font-size: 20px;
      }

      .message {
        flex: 1;
      }
    }
  `]
})
export class ErrorDisplayComponent {
  @Input() message: string = '';
  @Input() type: 'error' | 'warning' = 'error';
}


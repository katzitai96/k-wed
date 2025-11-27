import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { EventService } from '../../core/services/event.service';

@Component({
  selector: 'app-wizard',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './wizard.component.html',
  styleUrl: './wizard.component.scss'
})
export class WizardComponent {
  private readonly eventService = inject(EventService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  currentStep = 1;
  totalSteps = 2;
  
  eventForm: FormGroup;
  isSubmitting = false;
  errorMessage = '';

  constructor() {
    this.eventForm = this.fb.group({
      eventName: ['', Validators.required],
      eventDate: ['', Validators.required],
      location: ['', Validators.required],
      description: ['']
    });
  }

  nextStep(): void {
    if (this.currentStep < this.totalSteps) {
      this.currentStep++;
    }
  }

  previousStep(): void {
    if (this.currentStep > 1) {
      this.currentStep--;
    }
  }

  submitEvent(): void {
    if (this.eventForm.invalid) {
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';

    this.eventService.createEvent(this.eventForm.value).subscribe({
      next: (event) => {
        this.router.navigate(['/events', event.id]);
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to create event';
        this.isSubmitting = false;
      }
    });
  }

  skipWizard(): void {
    this.router.navigate(['/dashboard']);
  }
}


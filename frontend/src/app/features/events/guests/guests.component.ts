import { Component, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { GuestService } from '../../../core/services/guest.service';
import { MessageService } from '../../../core/services/message.service';
import { Guest, RsvpStatus } from '../../../core/models/guest.model';

@Component({
  selector: 'app-guests',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './guests.component.html',
  styleUrl: './guests.component.scss'
})
export class GuestsComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly guestService = inject(GuestService);
  private readonly messageService = inject(MessageService);
  private readonly fb = inject(FormBuilder);

  eventId!: number;
  guests: Guest[] = [];
  isLoading = true;
  errorMessage = '';
  
  showAddForm = false;
  showEditForm = false;
  selectedGuest: Guest | null = null;
  
  guestForm: FormGroup;
  RsvpStatus = RsvpStatus;

  constructor() {
    this.guestForm = this.fb.group({
      name: ['', Validators.required],
      phone: ['', Validators.required],
      groupName: [''],
      notes: ['']
    });
  }

  ngOnInit(): void {
    this.eventId = +this.route.snapshot.params['id'];
    this.loadGuests();
  }

  loadGuests(): void {
    this.isLoading = true;
    this.guestService.getGuests(this.eventId).subscribe({
      next: (guests) => {
        this.guests = guests;
        this.isLoading = false;
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to load guests';
        this.isLoading = false;
      }
    });
  }

  openAddForm(): void {
    this.showAddForm = true;
    this.showEditForm = false;
    this.guestForm.reset();
  }

  openEditForm(guest: Guest): void {
    this.selectedGuest = guest;
    this.showEditForm = true;
    this.showAddForm = false;
    this.guestForm.patchValue({
      name: guest.name,
      phone: guest.phone,
      groupName: guest.groupName,
      notes: guest.notes
    });
  }

  cancelForm(): void {
    this.showAddForm = false;
    this.showEditForm = false;
    this.selectedGuest = null;
    this.guestForm.reset();
  }

  addGuest(): void {
    if (this.guestForm.invalid) {
      return;
    }

    this.guestService.addGuest(this.eventId, this.guestForm.value).subscribe({
      next: () => {
        this.loadGuests();
        this.cancelForm();
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to add guest';
      }
    });
  }

  updateGuest(): void {
    if (this.guestForm.invalid || !this.selectedGuest) {
      return;
    }

    this.guestService.updateGuest(
      this.eventId,
      this.selectedGuest.id,
      this.guestForm.value
    ).subscribe({
      next: () => {
        this.loadGuests();
        this.cancelForm();
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to update guest';
      }
    });
  }

  deleteGuest(guestId: number): void {
    if (!confirm('Are you sure you want to delete this guest?')) {
      return;
    }

    this.guestService.deleteGuest(this.eventId, guestId).subscribe({
      next: () => {
        this.loadGuests();
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to delete guest';
      }
    });
  }

  sendMessage(guest: Guest): void {
    const message = `Hello ${guest.name}! You're invited to our event.`;
    this.messageService.sendMessage({
      eventId: this.eventId,
      guestId: guest.id,
      messageText: message
    }).subscribe({
      next: () => {
        alert('Message sent successfully!');
      },
      error: (error) => {
        alert(error.error?.message || 'Failed to send message');
      }
    });
  }

  getStatusClass(status: RsvpStatus): string {
    switch (status) {
      case RsvpStatus.CONFIRMED:
        return 'confirmed';
      case RsvpStatus.DECLINED:
        return 'declined';
      case RsvpStatus.MAYBE:
        return 'maybe';
      default:
        return 'pending';
    }
  }

  goBack(): void {
    this.router.navigate(['/events', this.eventId]);
  }
}


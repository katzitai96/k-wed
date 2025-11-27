import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { GuestService } from '../../../../core/services/guest.service';

@Component({
  selector: 'app-guest-import',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './guest-import.component.html',
  styleUrl: './guest-import.component.scss'
})
export class GuestImportComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly guestService = inject(GuestService);

  eventId!: number;
  selectedFile: File | null = null;
  isUploading = false;
  errorMessage = '';
  successMessage = '';

  constructor() {
    this.eventId = +this.route.snapshot.params['id'];
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files.length > 0) {
      this.selectedFile = input.files[0];
      this.errorMessage = '';
      this.successMessage = '';
    }
  }

  uploadFile(): void {
    if (!this.selectedFile) {
      this.errorMessage = 'Please select a file';
      return;
    }

    this.isUploading = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.guestService.importGuests(this.eventId, this.selectedFile).subscribe({
      next: (response) => {
        this.successMessage = `Successfully imported ${response.successCount} guests`;
        if (response.failureCount > 0) {
          this.errorMessage = `Failed to import ${response.failureCount} guests. Errors: ${response.errors.join(', ')}`;
        }
        this.isUploading = false;
        this.selectedFile = null;

        // Navigate back after 2 seconds
        setTimeout(() => {
          this.goBack();
        }, 2000);
      },
      error: (error) => {
        this.errorMessage = error.error?.message || 'Failed to import guests';
        this.isUploading = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/events', this.eventId, 'guests']);
  }
}


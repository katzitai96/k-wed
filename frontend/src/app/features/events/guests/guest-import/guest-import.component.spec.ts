import { ComponentFixture, TestBed } from '@angular/core/testing';
import { GuestImportComponent } from './guest-import.component';
import { provideHttpClient } from '@angular/common/http';
import { provideRouter } from '@angular/router';

describe('GuestImportComponent', () => {
  let component: GuestImportComponent;
  let fixture: ComponentFixture<GuestImportComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [GuestImportComponent],
      providers: [
        provideHttpClient(),
        provideRouter([])
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(GuestImportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});


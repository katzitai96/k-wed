import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AuthService } from './auth.service';
import { environment } from '../../../environments/environment';

describe('AuthService', () => {
  let service: AuthService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [AuthService]
    });
    service = TestBed.inject(AuthService);
    httpMock = TestBed.inject(HttpTestingController);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  // Test #10: AuthService.login() Test
  it('should login successfully and store token', () => {
    const mockResponse = {
      token: 'test-jwt-token',
      user: {
        id: 1,
        name: 'Test User',
        email: 'test@example.com',
        phone: '+1234567890',
        role: 'USER',
        createdAt: '2024-01-01T00:00:00Z'
      }
    };

    service.login('test@example.com', 'password').subscribe(response => {
      expect(response).toEqual(mockResponse);
      expect(localStorage.getItem('k-wed-token')).toBe('test-jwt-token');
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/auth/login`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({
      email: 'test@example.com',
      password: 'password'
    });
    req.flush(mockResponse);
  });

  // Test #11: AuthService.login() Test - Invalid Credentials
  it('should handle login failure', () => {
    const mockError = { message: 'Invalid credentials' };

    service.login('test@example.com', 'wrongpassword').subscribe({
      next: () => fail('should have failed with 401 error'),
      error: (error) => {
        expect(error.status).toBe(401);
        expect(localStorage.getItem('k-wed-token')).toBeNull();
      }
    });

    const req = httpMock.expectOne(`${environment.apiUrl}/api/auth/login`);
    req.flush(mockError, { status: 401, statusText: 'Unauthorized' });
  });

  it('should return stored token', () => {
    localStorage.setItem('k-wed-token', 'test-token');
    expect(service.getToken()).toBe('test-token');
  });

  it('should return null when no token stored', () => {
    expect(service.getToken()).toBeNull();
  });

  it('should set token in localStorage', () => {
    service.setToken('new-token');
    expect(localStorage.getItem('k-wed-token')).toBe('new-token');
  });

  it('should remove token on logout', () => {
    localStorage.setItem('k-wed-token', 'test-token');
    service.logout();
    expect(localStorage.getItem('k-wed-token')).toBeNull();
  });

  it('should return false when not authenticated (no token)', () => {
    expect(service.isAuthenticated()).toBe(false);
  });

  it('should return false when token is invalid', () => {
    localStorage.setItem('k-wed-token', 'invalid-token');
    expect(service.isAuthenticated()).toBe(false);
  });
});


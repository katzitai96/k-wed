import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';

describe('authInterceptor', () => {
  let httpClient: HttpClient;
  let httpMock: HttpTestingController;
  let authService: AuthService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        AuthService
      ]
    });

    httpClient = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
    authService = TestBed.inject(AuthService);
    localStorage.clear();
  });

  afterEach(() => {
    httpMock.verify();
    localStorage.clear();
  });

  // Test #12: AuthInterceptor Test - Adds Token
  it('should add Authorization header to protected requests', () => {
    const testToken = 'test-jwt-token';
    authService.setToken(testToken);

    httpClient.get('/api/events/1').subscribe();

    const req = httpMock.expectOne('/api/events/1');
    expect(req.request.headers.has('Authorization')).toBe(true);
    expect(req.request.headers.get('Authorization')).toBe(`Bearer ${testToken}`);
    req.flush({});
  });

  // Test #13: AuthInterceptor Test - Skips Public Routes
  it('should not add Authorization header to login request', () => {
    const testToken = 'test-jwt-token';
    authService.setToken(testToken);

    httpClient.post('/api/auth/login', { email: 'test@example.com', password: 'password' }).subscribe();

    const req = httpMock.expectOne('/api/auth/login');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });

  it('should not add Authorization header to webhook routes', () => {
    const testToken = 'test-jwt-token';
    authService.setToken(testToken);

    httpClient.post('/api/webhooks/whatsapp', {}).subscribe();

    const req = httpMock.expectOne('/api/webhooks/whatsapp');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });

  it('should not add Authorization header when no token is available', () => {
    httpClient.get('/api/events/1').subscribe();

    const req = httpMock.expectOne('/api/events/1');
    expect(req.request.headers.has('Authorization')).toBe(false);
    req.flush({});
  });
});


# K-Wed Phase 1 (MVP) Implementation Plan

## Overview
This plan implements Phase 1 (MVP) of K-Wed per TRD/PRD:
- Browser-based web application for event RSVP management
- Angular SPA frontend (Vercel)
- Spring Boot backend (GCP Cloud Run)
- MySQL database (PlanetScale)
- Redis queue (Upstash)
- WhatsApp Cloud API integration (existing app)

## Phase 0 - Repository, Infrastructure, and Cursor IDE Preparation

### Completed Tasks
- [x] Create mono-repo structure (`frontend/`, `backend/`, `infra/`, `docs/`, `scripts/`)
- [x] Add shared engineering files (`.editorconfig`, `.gitignore`, `.prettierrc.json`, etc.)
- [x] Set up Cursor IDE configuration (`.cursorignore`, `.cursorrules`, PR/issue templates)
- [x] Configure GitHub Actions CI/CD pipelines
- [x] Define environment variable examples (`infra/backend.env.example`, `infra/frontend.env.example`)

### Database Schema Architecture
- **System Schema** (Flyway migration on startup):
  - `users` - User accounts
  - `events` - Event metadata
  - `message_templates` - Default message presets
- **Event Schema** (created per event):
  - `messages` - User-customized messages for the event
  - `guests` - Guest list
  - `planned_messages` - Scheduled messages
  - `sent_messages` - Message delivery log
  - `webhook_logs` - WhatsApp webhook events

### Build System
- Backend uses **Gradle** (Java 21, Spring Boot 3.3.4)
- Frontend will use **npm** (Angular)

## Phase 1 - Database and Schema ✅

### Completed
- [x] Split schema into system vs per-event tables
- [x] Configure Flyway for system migrations only
- [x] Create event schema DDL template

## Phase 2 - Backend Foundations ✅

### Completed
- [x] Scaffold Spring Boot project with Gradle
- [x] Configure dependencies (Web, Security, JPA, Flyway, Redis, Actuator)
- [x] Set up `application.yml` with env variable placeholders

## Phase 3 - Authentication and Authorization ✅

### Completed
- [x] Implement JWT-based authentication
  - `JwtService` for token generation/validation
  - `JwtAuthenticationFilter` for request authentication
  - `SecurityConfig` with stateless sessions and CORS
- [x] User entity, repository, and service
- [x] Login endpoint: `POST /api/auth/login`
- [x] Admin-only user creation: `POST /api/users` (requires ADMIN role)
- [x] Global exception handler for consistent error responses

### Testing Milestone
- [x] Unit tests: UserService, JwtService, UserRepository (Tests #1-9)
- [x] Integration tests: Login and user creation endpoints (Tests #16-19)

## Phase 4 - Core APIs ✅

### Completed
- [x] Create Event entity and repository
- [x] Implement event CRUD endpoints:
  - `POST /api/events` - Create event
  - `GET /api/events/:id` - Get event details
  - `PUT /api/events/:id` - Update event properties
- [x] Create Guest entity (with event_id foreign key)
- [x] Implement guest management:
  - `GET /api/events/:id/guests` - List guests
  - `POST /api/events/:id/guests` - Add guest
  - `PUT /api/events/:id/guests/:guestId` - Update guest
  - `DELETE /api/events/:id/guests/:guestId` - Remove guest
  - `POST /api/events/:id/guests/import` - Import from CSV
- [x] Dashboard endpoint:
  - `GET /api/events/:id/dashboard` - RSVP counts (invited/confirmed/pending/declined)
- [x] Manual message sending:
  - `POST /api/messages/send` - Send to single guest (stub implementation)

### Testing Milestone
- [x] Integration tests: Event and guest CRUD endpoints (Tests #20-24)

## Phase 5 - WhatsApp Integration ✅

### Completed
- [x] WhatsApp outbound service:
  - `WhatsAppService` - Sends interactive button messages via WhatsApp Cloud API
  - `WhatsAppConfig` - Configuration for WhatsApp credentials
  - Interactive button messages with Yes/No/Maybe RSVP options
  - Template message support with parameter substitution
- [x] Webhook endpoint:
  - `GET /api/webhooks/whatsapp` - Verification (verify_token)
  - `POST /api/webhooks/whatsapp` - Receive events with HMAC-SHA256 signature validation
  - `WhatsAppWebhookController` - Webhook verification and event handling
  - `WebhookSignatureValidator` - HMAC-SHA256 signature validation
  - Handle delivery/read/reply events
- [x] RSVP handling via WhatsApp:
  - **RSVP entirely within WhatsApp** (no web page/token needed)
  - Button reply processing (rsvp_yes → CONFIRMED, rsvp_no → DECLINED, rsvp_maybe → MAYBE)
  - Text reply fallback (recognizes "yes", "no", "maybe" keywords)
  - `WhatsAppWebhookService` - Processes webhook events and updates guest status
  - `GuestService.updateGuestStatusByPhone()` - Updates guest status by phone number
  - Phone-based guest matching across events
- [x] Message entities and repositories:
  - `SentMessage` - Tracks sent messages with WhatsApp message IDs
  - `PlannedMessage` - Stores scheduled messages
  - `WebhookLog` - Logs all webhook events
  - Repository implementations using event schema pattern
- [x] Message scheduling (basic MVP):
  - `MessageSchedulingService` - Creates and processes planned messages
  - `schedulePlannedMessages()` - Persists planned messages for guests
  - `processDueMessages()` - Background job to send scheduled messages
  - Status tracking (pending → sent → delivered → read)
- [x] Updated `MessageController`:
  - Sends real WhatsApp interactive messages with RSVP buttons
  - Persists to `sent_messages` table
  - Returns WhatsApp message ID and status

### Testing Milestone
- [x] Integration tests: Webhook signature validation (Tests #25-26)
  - `WhatsAppWebhookControllerIntegrationTest` - 5 tests (verification, button/text replies, invalid signature)
- [x] Unit tests: WhatsApp service and webhook handlers
  - `WhatsAppServiceTest` - 4 tests (interactive messages, templates, buttons, failures)
  - `WebhookSignatureValidatorTest` - 7 tests (valid/invalid signatures)
  - `WhatsAppWebhookServiceTest` - 8 tests (button/text replies, status updates)
  - `MessageSchedulingServiceTest` - 4 tests (scheduling, processing)
  - `GuestServiceTest` - 10 tests (including updateGuestStatusByPhone)
  - `EventServiceTest` - 10 tests (including getAllEvents)
- [x] Updated integration tests:
  - `MessageControllerIntegrationTest` - Updated for WhatsApp integration

## Phase 6 - Frontend Skeleton

### Tasks
- [ ] Scaffold Angular application
- [ ] Create module structure:
  - `AuthModule` - Login/authentication
  - `DashboardModule` - Event overview and statistics
  - `EventsModule` - Event management
  - `GuestsModule` - Guest CRUD and import
  - `WizardModule` - Onboarding flow (MVP subset)
  - `SharedModule` - Shared components
- [ ] Set up routing and API client service

## Phase 7 - Frontend Core Pages

### Tasks
- [ ] Login page
- [ ] Onboarding wizard (auto-create event after registration)
- [ ] Dashboard page (RSVP statistics)
- [ ] Event overview page
- [ ] Guests management (list, add, edit, delete)
- [ ] Guest import page (CSV/XLSX upload)

### Testing Milestone
- [ ] Unit tests: Frontend services (AuthService, GuestService, DashboardService) (Tests #10-15)

## Phase 8 - Initial E2E Deployment and Testing

### Overview
Deploy the complete application to hosting providers for the first time and perform comprehensive end-to-end testing of all integrated components in a production-like environment.

### Deployment Tasks
- [ ] **Database Setup (PlanetScale)**:
  - Create production database instance
  - Configure connection credentials
  - Apply Flyway migrations for system schema
  - Verify schema creation and connectivity
  
- [ ] **Backend Deployment (GCP Cloud Run)**:
  - Create Dockerfile for Spring Boot application
  - Build and push to GCP Artifact Registry
  - Deploy to Cloud Run with environment variables
  - Configure health check endpoints
  - Test backend API directly
  
- [ ] **Frontend Deployment (Vercel)**:
  - Configure Vercel project
  - Set environment variables (API base URL)
  - Deploy Angular application
  - Enable preview deployments on PR
  - Verify frontend loads and connects to backend

- [ ] **Infrastructure Configuration**:
  - Configure CORS for frontend-backend communication
  - Set up HTTPS enforcement
  - Configure WhatsApp webhook URL pointing to deployed backend
  - Test webhook verification with WhatsApp

### E2E Testing in Deployed Environment
Run complete end-to-end user flows against deployed environment:

- [ ] **Test #27: Complete RSVP Flow via WhatsApp**
  - Create event and add guest through admin UI
  - Send WhatsApp message to test guest
  - Guest responds via WhatsApp button (Yes/No/Maybe)
  - Verify guest status updates in dashboard
  - Test webhook delivery and read receipts
  
- [ ] **Test #28: Admin User Creation and Event Setup Flow**
  - Admin logs in via deployed frontend
  - Admin creates new user via API
  - New user logs in
  - System auto-creates event for new user
  - User navigates through onboarding wizard
  - Verify event creation and persistence
  
- [ ] **Test #29: Guest Import and Message Sending Flow**
  - User uploads CSV file with guest list
  - System validates and imports guests
  - User sends manual message to specific guest
  - Verify message sent via WhatsApp API
  - Track message status in sent_messages table
  
- [ ] **Test #30: Dashboard RSVP Statistics Update**
  - Create event with multiple guests
  - Guests respond via WhatsApp with different statuses
  - Verify dashboard statistics update correctly
  - Test real-time or refresh-based updates
  
- [ ] **Test #31: WhatsApp Webhook Event Processing**
  - Send message to guest
  - Verify delivery webhook received and processed
  - Guest reads message
  - Verify read webhook received and status updated
  - Guest replies via WhatsApp
  - Verify reply logged in webhook_logs
  
- [ ] **Test #32: Error Handling - Invalid RSVP Token**
  - Access RSVP page with invalid/expired token (future feature placeholder)
  - Verify appropriate error handling
  
- [ ] **Test #33: Mobile Responsiveness**
  - Test frontend on mobile devices (iOS Safari, Android Chrome)
  - Verify UI renders correctly
  - Test all interactive elements

### Success Criteria
- All backend APIs respond correctly in deployed environment
- Frontend successfully communicates with backend API
- WhatsApp integration works end-to-end (send → webhook → status update)
- Database operations persist correctly
- All E2E tests pass in deployed environment
- No critical security or performance issues identified

## Phase 9 - Redis Queue Integration

### Tasks
- [ ] Configure Upstash Redis connection
- [ ] Implement rate-limited message dispatch queue
- [ ] Background job for processing queued messages
- [ ] Update message sending to use queue instead of synchronous dispatch
- [ ] Test queue processing with multiple messages

## Phase 10 - Import/Export Features

### Tasks
- [ ] CSV/XLSX import:
  - Column mapping (name, phone, group, notes)
  - Validation and error handling
- [ ] CSV export:
  - Download guest list with RSVP status
  - Include event-specific fields

## Phase 11 - Quality, Security, and Observability

### Unit Testing

#### Backend Unit Tests

**1. UserService.createUser() Test**
- **Before:** Empty database, no existing users
- **Action:** Call `createUser()` with valid name, email, phone, password, role
- **Intended Outcome:** 
  - User entity persisted with hashed password (not plain text)
  - Role defaults to "USER" if not provided
  - Throws exception if email already exists
  - Returns saved user with ID

**2. UserService.createUser() Duplicate Email Test**
- **Before:** Database contains user with email "test@example.com"
- **Action:** Call `createUser()` with same email "test@example.com"
- **Intended Outcome:** Throws `IllegalArgumentException` with message "Email already in use"

**3. JwtService.generateToken() Test**
- **Before:** JWT secret configured, expiry set to 60 minutes
- **Action:** Generate token with subject "user@example.com"
- **Intended Outcome:** 
  - Returns valid JWT string
  - Token contains subject claim matching input
  - Token expires in 60 minutes
  - Token signed with configured secret

**4. JwtService.extractSubject() Test**
- **Before:** Valid JWT token generated with subject "user@example.com"
- **Action:** Call `extractSubject()` with the token
- **Intended Outcome:** Returns "user@example.com"

**5. JwtService.isValid() Test - Valid Token**
- **Before:** Valid, non-expired JWT token
- **Action:** Call `isValid()` with the token
- **Intended Outcome:** Returns `true`

**6. JwtService.isValid() Test - Expired Token**
- **Before:** JWT token with expiration in the past
- **Action:** Call `isValid()` with the expired token
- **Intended Outcome:** Returns `false`

**7. JwtService.isValid() Test - Invalid Signature**
- **Before:** JWT token signed with different secret
- **Action:** Call `isValid()` with the invalid token
- **Intended Outcome:** Returns `false`

**8. UserRepository.findByEmail() Test**
- **Before:** Database contains user with email "test@example.com"
- **Action:** Call `findByEmail("test@example.com")`
- **Intended Outcome:** Returns `Optional<User>` with matching user

**9. UserRepository.findByEmail() Test - Not Found**
- **Before:** Database empty or no user with email "nonexistent@example.com"
- **Action:** Call `findByEmail("nonexistent@example.com")`
- **Intended Outcome:** Returns `Optional.empty()`

#### Frontend Unit Tests

**10. AuthService.login() Test**
- **Before:** Mock HTTP service, no stored token
- **Action:** Call `login("user@example.com", "password")`
- **Intended Outcome:** 
  - Sends POST to `/api/auth/login` with credentials
  - Stores received JWT token in localStorage/sessionStorage
  - Returns success response

**11. AuthService.login() Test - Invalid Credentials**
- **Before:** Mock HTTP service returning 401
- **Action:** Call `login("user@example.com", "wrongpassword")`
- **Intended Outcome:** 
  - Throws error or returns error response
  - No token stored
  - User not authenticated

**12. AuthInterceptor Test - Adds Token**
- **Before:** JWT token stored, interceptor configured
- **Action:** Make HTTP request to protected endpoint
- **Intended Outcome:** Request includes `Authorization: Bearer <token>` header

**13. AuthInterceptor Test - Skips Public Routes**
- **Before:** JWT token stored, interceptor configured
- **Action:** Make HTTP request to `/api/auth/login`
- **Intended Outcome:** No Authorization header added

**14. GuestService.addGuest() Test**
- **Before:** Mock API service, event ID = 1
- **Action:** Call `addGuest(1, {name: "John", phone: "+1234567890"})`
- **Intended Outcome:** 
  - Sends POST to `/api/events/1/guests` with guest data
  - Returns created guest object with ID

**15. DashboardService.getDashboard() Test**
- **Before:** Mock API service, event ID = 1
- **Action:** Call `getDashboard(1)`
- **Intended Outcome:** 
  - Sends GET to `/api/events/1/dashboard`
  - Returns dashboard object with RSVP counts (invited, confirmed, pending, declined)

### Integration Testing

#### Backend API Integration Tests (Testcontainers)

**16. POST /api/auth/login - Success**
- **Before:** Testcontainers MySQL with user seeded (email: "user@test.com", password: "hashedPassword")
- **Action:** POST to `/api/auth/login` with `{"email": "user@test.com", "password": "correctPassword"}`
- **Intended Outcome:** 
  - Status 200 OK
  - Response contains JWT token
  - Token is valid and contains user email as subject

**17. POST /api/auth/login - Invalid Credentials**
- **Before:** Testcontainers MySQL with user seeded
- **Action:** POST to `/api/auth/login` with `{"email": "user@test.com", "password": "wrongPassword"}`
- **Intended Outcome:** Status 400 or 401, error message indicating invalid credentials

**18. POST /api/users - Admin Success**
- **Before:** Testcontainers MySQL, authenticated ADMIN user (JWT token in header)
- **Action:** POST to `/api/users` with valid user data, Authorization header with ADMIN token
- **Intended Outcome:** 
  - Status 200 OK
  - User created in database with hashed password
  - Response contains created user (password hash not included)

**19. POST /api/users - Non-Admin Rejected**
- **Before:** Testcontainers MySQL, authenticated USER role (JWT token in header)
- **Action:** POST to `/api/users` with valid user data, Authorization header with USER token
- **Intended Outcome:** Status 403 Forbidden

**20. GET /api/events/:id - Authorized**
- **Before:** Testcontainers MySQL with event owned by user, valid JWT token
- **Action:** GET to `/api/events/1` with Authorization header
- **Intended Outcome:** Status 200 OK, returns event details

**21. GET /api/events/:id - Unauthorized**
- **Before:** Testcontainers MySQL with event owned by different user
- **Action:** GET to `/api/events/1` with Authorization header for different user
- **Intended Outcome:** Status 403 Forbidden or 404 Not Found

**22. POST /api/events/:id/guests - Success**
- **Before:** Testcontainers MySQL with event, event schema created, valid JWT token
- **Action:** POST to `/api/events/1/guests` with guest data, Authorization header
- **Intended Outcome:** 
  - Status 201 Created
  - Guest persisted in event schema
  - RSVP token generated
  - Response contains created guest

**23. POST /api/events/:id/guests/import - CSV Success**
- **Before:** Testcontainers MySQL with event, CSV file with 3 valid guest rows
- **Action:** POST multipart/form-data to `/api/events/1/guests/import` with CSV file
- **Intended Outcome:** 
  - Status 200 OK
  - 3 guests created in database
  - Response indicates success count

**24. GET /api/events/:id/dashboard - Success**
- **Before:** Testcontainers MySQL with event containing 10 guests: 5 confirmed, 3 pending, 2 declined
- **Action:** GET to `/api/events/1/dashboard` with Authorization header
- **Intended Outcome:** 
  - Status 200 OK
  - Response: `{invited: 10, confirmed: 5, pending: 3, declined: 2}`

**25. Webhook Signature Validation Test**
- **Before:** Valid WhatsApp webhook secret configured
- **Action:** POST to `/api/webhooks/whatsapp` with valid signature header
- **Intended Outcome:** Request processed, webhook event logged

**26. Webhook Signature Validation Test - Invalid Signature**
- **Before:** Valid WhatsApp webhook secret configured
- **Action:** POST to `/api/webhooks/whatsapp` with invalid/missing signature header
- **Intended Outcome:** Status 401 Unauthorized, request rejected

### End-to-End Testing

#### E2E User Flows (Cypress/Playwright)

**27. Complete RSVP Flow**
- **Before:** 
  - Production/preview environment deployed
  - Event created with guest "John Doe" (phone: "+1234567890")
  - Guest received WhatsApp message with RSVP link
- **Action:** 
  1. Guest clicks RSVP link (opens public RSVP page)
  2. Guest views event details (date, time, location)
  3. Guest clicks "Confirm Attendance"
  4. Guest enters party size: 2
  5. Guest submits RSVP
- **Intended Outcome:** 
  - RSVP page loads with event information
  - Confirmation message displayed
  - Guest status updated to "CONFIRMED" in database
  - Party size saved as 2
  - Dashboard reflects updated RSVP count

**28. Admin User Creation and Event Setup Flow**
- **Before:** 
  - Production/preview environment deployed
  - Admin user exists (or can be created manually)
- **Action:** 
  1. Admin logs in via `/login` page
  2. Admin navigates to user management (if implemented) or uses API directly
  3. Admin creates new user via `POST /api/users`
  4. New user logs in
  5. System auto-creates event for new user
  6. User views onboarding wizard
  7. User completes wizard (adds event details, imports guests)
- **Intended Outcome:** 
  - New user created successfully
  - New user can log in
  - Event automatically created on first login
  - Onboarding wizard guides user through setup
  - Guests imported successfully

**29. Guest Import and Message Sending Flow**
- **Before:** 
  - Production/preview environment deployed
  - Event created, user authenticated
  - CSV file with guest list ready
- **Action:** 
  1. User navigates to guests page
  2. User uploads CSV file
  3. System validates and imports guests
  4. User navigates to messages page
  5. User selects guest and sends manual message
  6. System queues message via Redis
  7. Message sent via WhatsApp API
- **Intended Outcome:** 
  - CSV parsed and validated
  - Guests created in database
  - Manual message queued successfully
  - Message sent via WhatsApp
  - Message status tracked (sent → delivered → read)

**30. Dashboard RSVP Statistics Update**
- **Before:** 
  - Production/preview environment deployed
  - Event with 20 guests (all status: PENDING)
- **Action:** 
  1. User views dashboard
  2. 5 guests respond via RSVP links (3 confirm, 2 decline)
  3. User refreshes dashboard
- **Intended Outcome:** 
  - Dashboard initially shows: invited: 20, pending: 20, confirmed: 0, declined: 0
  - After responses: invited: 20, pending: 15, confirmed: 3, declined: 2
  - Statistics update in real-time or on refresh

**31. WhatsApp Webhook Event Processing**
- **Before:** 
  - Production/preview environment deployed
  - Message sent to guest, message ID tracked
- **Action:** 
  1. WhatsApp delivers message (status: delivered)
  2. Webhook receives delivery event
  3. Guest reads message (status: read)
  4. Webhook receives read event
  5. Guest replies via WhatsApp
  6. Webhook receives message event
- **Intended Outcome:** 
  - All webhook events received and validated
  - Message status updated in database (delivered → read)
  - Guest reply logged in webhook_logs
  - System processes reply appropriately

**32. Error Handling - Invalid RSVP Token**
- **Before:** 
  - Production/preview environment deployed
  - Invalid or expired RSVP token
- **Action:** Guest accesses RSVP page with invalid token
- **Intended Outcome:** 
  - Error page displayed: "Invalid or expired RSVP link"
  - Appropriate error message shown
  - No system crash or exception

**33. Mobile Responsiveness - RSVP Page**
- **Before:** 
  - Production/preview environment deployed
  - RSVP page accessible via mobile device
- **Action:** Open RSVP page on mobile browser (Chrome mobile, Safari iOS)
- **Intended Outcome:** 
  - Page renders correctly on mobile
  - Buttons are tappable
  - Form inputs accessible
  - No horizontal scrolling required

### Security Testing

- [ ] CORS configuration:
  - Test cross-origin requests from allowed domains
  - Verify unauthorized origins rejected
- [ ] HTTPS enforcement:
  - Verify HTTP requests redirect to HTTPS
  - Verify HSTS headers present
- [ ] JWT token expiry/refresh:
  - Test expired token rejection
  - Test token refresh flow (if implemented)
- [ ] Secrets management:
  - Verify no secrets in code/logs
  - Test environment variable injection

### Observability

- [ ] Spring Boot Actuator endpoints:
  - `/actuator/health` returns UP
  - `/actuator/info` returns application info
  - `/actuator/metrics` accessible (if exposed)
- [ ] Structured logging:
  - Verify JSON log format
  - Test log levels (INFO, ERROR, WARN)
- [ ] Basic request metrics:
  - Request count, response times logged
  - Error rates tracked

## Phase 12 - Final Production Deployment and Optimization

### Tasks
- [ ] Production readiness:
  - Rate limiting configuration
  - Auto-scaling settings
  - Performance optimization
  - Error handling and monitoring
- [ ] DNS and custom domains:
  - Configure custom domains
  - Ensure HTTPS enforcement
- [ ] Smoke testing and rollback plan:
  - Run all E2E tests against final production deployment
  - Verify security, observability, and performance
  - Document rollback procedures
- [ ] Production monitoring setup:
  - Configure alerts for errors and downtime
  - Set up log aggregation
  - Monitor API performance metrics

## Current Status

**Completed:**
- Phase 0: Repository setup, CI/CD, env configs ✅
- Phase 1: Database schema split ✅
- Phase 2: Backend skeleton ✅
- Phase 3: JWT authentication ✅
- Phase 4: Core APIs (events, guests, dashboard) ✅
- Phase 5: WhatsApp integration (interactive messages, webhooks, RSVP via WhatsApp) ✅

**Next Steps:**
1. Phase 6: Frontend skeleton (Angular modules, routing)
2. Phase 7: Frontend core pages (login, dashboard, guest management)
3. Phase 8: Initial E2E deployment and testing (deploy to hosting providers, test complete flows)
4. Phase 9: Redis queue integration for rate-limited message dispatch
5. Phase 10: Import/Export features (CSV/XLSX)
6. Phase 11: Quality, security, and observability enhancements
7. Phase 12: Final production deployment and optimization

## Notes

- Backend build: **Gradle** (not Maven)
- Database: System tables via Flyway, event tables created per-event
- Authentication: JWT-based, stateless sessions
- Admin access: User creation restricted to ADMIN role during pilot phase
- **WhatsApp RSVP Flow**: Guests respond via WhatsApp buttons/text (no web RSVP page needed)
- Message sending: Synchronous in Phase 5, Redis queueing in Phase 9
- **Deployment Strategy**: Early deployment in Phase 8 allows for real-world testing before adding Redis complexity


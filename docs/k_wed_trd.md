# K-Wed Technical Requirements Document (TRD)

## Summary
**K-Wed** is an RSVP management system for events, based on integration with the **WhatsApp Cloud API**. It allows event organizers to add guests, send automated messages, track RSVP statuses, and export accurate data efficiently.

---

## Background
In many events, especially when supplier costs depend on the number of attendees, organizers must accurately plan expected attendance.

The free and widespread use of **WhatsApp** enables high-quality RSVP management at low cost without third-party intermediaries. Existing systems like **iPlan** and **Wiwi** charge high fees (around 300 ILS per event of 300 guests) and target large weddings.

**K-Wed** aims to provide a high-quality, affordable RSVP system for any type of event (weddings, birthdays, bar mitzvahs, watch parties) — offering a cost-effective alternative for smaller, more casual gatherings.

---

## User Stories

### 1. Wedding / Large Event Organizer
1.1 As an organizer, I want to import a guest list from Excel so I can add everyone at once.  
1.2 I want a dashboard showing RSVP breakdowns (Confirmed / Declined / Pending) so I can estimate attendance.  
1.3 I want to send automatic reminders to guests who haven’t replied.  
1.4 I want to allow guests to register for transport, get navigation links, submit special requests, and specify party size.  
1.5 I want to export the guest list and RSVP status in a format suitable for the venue or catering.  
1.6 I want an onboarding wizard to guide me through the initial setup.

### 2. Birthday / Small Event Organizer
2.1 I want to add guests manually from my phone contacts to quickly create small events.  
2.2 I want short and simple message templates to match the tone of small events.  
2.3 I want a simple dashboard showing how many guests confirmed attendance.

### 3. Event Guest
3.1 I want to receive a WhatsApp message with a one-click confirmation button.  
3.2 I want to update my RSVP later if my plans change.  
3.3 I want to see event details (date, time, location) on the RSVP page.  
3.4 I want to indicate how many people will come, request transport, or add notes.

### 4. New User (Onboarding)
4.1 I want an interactive wizard to help me create my first event.  
4.2 I want default message timing suggestions so I don’t have to decide everything manually.

### 5. Product Team (Admin)
5.1 I want to manually add new users to control access during the pilot.  
5.2 I want to track the number of events and messages sent to measure performance.

---

## System Scope

### 1. User Registration Screen
1.1 Initial user registration will be performed only by the product team.  
1.2 Each user profile includes: full name, email, phone number, and basic ID details.  
1.3 The user receives a registration confirmation message.

### 2. Login & Authentication Screen
2.1 Users log in with username/email and password.  
2.2 The system uses secure encryption protocols (HTTPS, hashed passwords).  
2.3 Password reset functionality supported.  
2.4 Optionally, remember last login for convenience.

### 3. Creating a New Event
3.1 After registration, a new event is automatically created with basic details: name, date, time, location.  
3.2 An onboarding wizard guides the user through event setup.  
3.3 The wizard presents predefined message presets with content and send schedules (invitation, reminder, thank you).  
3.4 Default templates can be selected or customized.  
3.5 Later in the wizard, the user can import guests, edit event details, and modify message settings.

### 4. Adding Guests
4.1 Guest addition methods:  
- Import from Excel  
- Import from phone contacts  
- Manual addition  
4.2 Guests can be grouped (family, friends, work).

### 5. Main Dashboard
5.1 Displays up-to-date RSVP status: invited, confirmed, pending, declined.  
5.2 Shows recent activities (latest responses, sent messages).  
5.3 Displays recommendations (e.g., “Send reminder to friends group”).

### 6. Guest RSVP Management
6.1 View each guest’s RSVP status.  
6.2 Manually update RSVP (Yes / No / Maybe).  
6.3 Delete a guest.  
6.4 Send manual message to individual guest.  
6.5 Sort and filter guest lists.

### 7. Message Management
7.1 Edit message templates (within WhatsApp API limits).  
7.2 Add dynamic variables to messages (e.g., `{waze}` for navigation link, guest name, event address).  
7.3 Modify message send schedule; preview message example.  
7.4 Display all scheduled messages with send times.

### 8. Data Export
8.1 Export guest data to CSV, Excel, or PDF formats compatible with venue systems.  
8.2 Export includes RSVP status and event-specific fields.

### 9. Event Management
9.1 Update event properties (name, date, location, time).  
9.2 Edit message scheduling after event creation.

### 10. Interactive Wizard
10.1 Step-by-step event creation wizard:  
- Add event details  
- Import guests  
- Choose message timing  
- Review summary  
10.2 User can continue from any stage.

---

## Assumptions
1. The system can operate at a low fixed cost (~100 ILS per event, up to 300 guests).  
2. Users are moderately tech-literate and can self-manage after onboarding.  
3. WhatsApp Cloud API remains stable and affordable.  
4. Guests are willing to respond to WhatsApp-based RSVP messages.

---

## Out of Scope
1. Full end-to-end event management (budgeting, seating, supplier logistics).  
2. SMS/Email communication (future possibility).  
3. Payment and gift systems (PayBox, Bit, credit) not included in MVP.  
4. External integrations (CRM, ERP, Venue systems).  
5. AI-based response analysis not included in the initial version.

---

## Solution Architecture

### Tech Stack
- **Frontend:** Angular (responsive SPA for desktop + mobile), hosted on **Vercel**.  
- **Backend:** Java Spring Boot, hosted on **Google Cloud Run**.  
- **Database:** MySQL.  
- **Queue:** Redis (for rate-limited message dispatch).  
- **Integration:** WhatsApp Cloud API + Webhooks.

### Software Architecture
**Frontend Modules:**
- `AuthModule` – Authentication and session management.  
- `DashboardModule` – Event overview, statistics, and key actions.  
- `EventPropertiesModule` – Event creation, editing, and scheduling.  
- `GuestsModule` – Guest CRUD, import, and grouping.  
- `MessagesModule` – Template and scheduling management.  
- `WizardModule` – Interactive onboarding flow.  
- `ExportsModule` – Data export (CSV, Excel, PDF).  
- `SharedModule` – Shared UI components (forms, tables, alerts).

**Backend Structure:**
- `/controllers` – REST API endpoints (`/api/events`, `/api/guests`, `/api/messages`).  
- `/services` – Business logic (events, messaging, RSVP updates, data import/export).  
- `/repositories` – Database access (Spring Data JPA).  
- `/models` – Entities (User, Event, Guest, Message, Template, Group, WebhookLog).  
- `/jobs` – Scheduled jobs (message sending, reminders, retries).  
- `/config` – Redis, API keys, CORS, security configuration.

---

## Database Schema
| Table | Description | Key Fields |
|--------|--------------|-------------|
| `users` | User information | id, name, email, phone, password_hash, role, created_at |
| `events` | Event details | id, user_id, name, date, time, location, status, template_id, wizard_status_json, planned_messages_timing |
| `message_templates` | Default message presets | id, name, content, type, default_timing |
| `guests` | Guest list per event | id, name, phone, group_name, status, transportation, food, notes |
| `sent_messages` | Sent messages log | id, guest_id, content, sent_time, status |
| `planned_messages` | Scheduled messages | id, guest_id, status_to_send_to, planned_time, message_id |
| `messages` | Custom messages saved by user | id, name, content |
| `webhook_logs` | WhatsApp webhook logs | id, message_id, event, payload, received_at |

---

## Key Processes
1. Add new event.  
2. Connect to existing event.  
3. Add guests (with grouping).  
4. Manage message configurations (timing, content, recipients).  
5. Modify event properties.  
6. Send manual message.  
7. View dashboard and metrics.  
8. Full flow via onboarding wizard.

---

## Testing & Deployment Criteria
| Domain | Criteria |
|---------|-----------|
| **Functional Testing** | All core processes operate without errors. |
| **Load Testing** | 1,000 concurrent message sends with response time < 300ms. |
| **Integration Testing** | Correct WhatsApp Webhook interaction (delivery, read, reply). |
| **UX Testing** | Max 3 clicks for main actions, max 8 clicks for secondary. |
| **Security Testing** | Proper authentication and webhook signature validation. |
| **Reliability** | Uptime ≥ 99.9%, active failover. |

---

## Work Plan
| Phase | Duration | Description |
|--------|-----------|-------------|
| **1. MVP** | 3 months | Backend, core APIs, DB, WhatsApp integration, basic UI. |
| **2. Alpha** | +1 month | Pilot with 2–3 real events. |
| **3. Beta** | +2–3 months | Broader usage, exports and reports. |
| **4. Launch** | +1 month | Public release, pricing model. |
| **5. Post Launch** | +1 month | Optimizations, translations, analytics, notifications. |

---

## Project Roles
| Role | Responsibility | Effort % |
|------|----------------|-----------|
| **Product Owner** | Requirement definition, QA review | 20% |
| **Full-Stack Developer** | Core FE/BE development and integrations | 100% |
| **DevOps Engineer** | CI/CD setup, cloud ops, monitoring | 30% |
| **UX/UI Designer** | Interface and wizard design | 20% |
| **QA Engineer** | Manual and automated testing | 30% |

---

## Risk Management
| Risk | Impact | Mitigation |
|-------|---------|-------------|
| Strong competition | Medium | Competitive pricing and user-friendly UX |
| High traffic load | High | Redis queue + Auto-scaling |
| WhatsApp API limits | High | Plan fallback (SMS/email) |
| Low user adoption | Medium | Clear wizard, tutorials, free version |
| Security breach | High | Token rotation, data encryption, access audits |

---

## Information Security
- Store user and guest data using **AES-256 encryption**.  
- Use only **HTTPS** protocol for all communications.  
- Implement **OAuth2 / JWT authentication** for all API calls.  
- Compliance with **GDPR** and Israeli privacy laws.  
- Support for full data deletion ("Right to be Forgotten").  
- Maintain full audit trails for all webhooks and sent messages.

---

**End of Document – K-Wed TRD**


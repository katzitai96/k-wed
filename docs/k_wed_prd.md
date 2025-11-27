# K-Wed Product Requirements Document (PRD)

## Summary
**K-Wed** is a system for managing RSVP confirmations for events, based on WhatsApp communication. The system allows event organizers to add guests, send automated messages, track attendance status, and export data efficiently and accurately.

---

## Background, Motivation, and Goals
In many events, especially where suppliers are paid per guest, there is a critical need to plan the number of attendees in advance.

Given the widespread and free use of WhatsApp, a technological opportunity exists to manage RSVPs and guest logistics effectively, at a relatively low cost, without relying on third-party communication channels.

Current systems in the market, such as **iPlan** and **Wiwi**, provide RSVP management mainly for large events (e.g., weddings) and cost around 300 ILS minimum per event with 300 guests.  

We believe it is possible to develop a high-quality RSVP management platform for **any event** — weddings, birthdays, bar mitzvahs, watch parties — with low and nearly fixed costs. **K-Wed** will serve as an affordable alternative for smaller, casual events while still supporting large ones, making RSVP management accessible without major financial investment.

---

## V1 Objectives
Develop a **browser-based web application** for event RSVP management integrated with **WhatsApp**, at a fixed low cost per event.

---

## Long-Term Goals
Develop a **cross-platform application** (Android, iOS, Windows) for end-to-end event management — including RSVPs, logistics, supplier coordination, messaging presets, and payment integrations (credit card, Bit, PayBox).

---

## Functional Requirements

### 1. User Registration
1.1 Initial registration will be performed manually by the product team during the pilot phase.  
1.2 Each user profile will include: full name, email, phone number, and basic identification details.  
1.3 Upon registration, the user will receive a confirmation message.

### 2. Authentication
2.1 Users can log in with their username/email and password.  
2.2 The system must use secure protocols (**HTTPS**, encrypted passwords).  
2.3 Password reset functionality must be supported.

### 3. Creating a New Event
3.1 After initial registration, the system automatically opens a new event with basic details (name, date, time, location).  
3.2 Ready-made **message presets** (e.g., invitation, reminder, thank you) will be presented for selection.  
3.3 Each preset includes default message content and timing, editable by the user.  
3.4 An **interactive wizard** will guide users through event setup.

### 4. Adding Guests
4.1 Multiple guest import options:  
- Import from Excel file  
- Sync/import from phone contacts  
- Manual entry  
4.2 Guests can be grouped (e.g., family, friends, work).

### 5. Dashboard
5.1 Display real-time RSVP status: total invited, confirmed, declined, pending.  
5.2 Show recent interactions (who replied, messages sent).  
5.3 Suggest recommended actions (e.g., "Send reminder to friends group").

### 6. RSVP Management
6.1 View each guest’s RSVP status.  
6.2 Manually update status (Yes / No / Maybe).  
6.3 Delete guests.  
6.4 Send individual WhatsApp messages manually.

### 7. Message Management
7.1 Edit message templates (within WhatsApp API limits).  
7.2 Adjust message scheduling and timing.  
7.3 View all scheduled messages in a timeline format with send dates and times.

### 8. Data Export
8.1 Export event data in multiple formats: **CSV, Excel, PDF**, compatible with venue management systems.  
8.2 Export includes RSVP status, group, response time, and other event details.

### 9. Event Management
9.1 Update event properties (name, date, location, start time).  
9.2 Modify message schedules even after event creation.

### 10. Interactive Wizard
10.1 Step-by-step onboarding assistant for new event creation.  
10.2 Steps include:
- Adding event details
- Importing guests
- Selecting message timings
- Final review before sending invitations  
10.3 The user can pause and resume the wizard at any stage.

---

## Architecture Overview
### Personas and User Stories

#### 1. Wedding / Large Event Organizer
1.1 As a wedding organizer, I want to import my guest list from Excel to add all guests at once.  
1.2 I want a dashboard showing RSVP breakdowns (Yes / No / Pending) to know expected attendance.  
1.3 I want to send automated reminders to guests who haven’t responded to increase response rates.  
1.4 I want to allow guests to register for transportation, get navigation links, request special meals, and specify party size.  
1.5 I want to export the RSVP list (including statuses) in a suitable format for the venue or catering service.  
1.6 I want an onboarding wizard guiding me through the main setup steps.

#### 2. Birthday / Small Event Organizer
2.1 I want to quickly add guests manually from my phone contacts.  
2.2 I want short, casual message templates suited for informal events.  
2.3 I want a simple dashboard showing how many people confirmed so I can plan food quantities.

#### 3. Event Guest
3.1 I want to receive a WhatsApp message with a one-click RSVP button.  
3.2 I want to update my RSVP later if my plans change.  
3.3 I want to view basic event details (date, time, location) in the RSVP page.  
3.4 I want to specify how many guests will attend, request transportation, and submit special notes.

#### 4. New System User (Onboarding)
4.1 I want an interactive wizard guiding me through creating my first event.  
4.2 I want default message timings so I don’t need to configure every detail manually.

#### 5. Product Team (Internal Admin)
5.1 As an admin, I want to manually add new users to control access during the pilot phase.  
5.2 I want to monitor total events and messages sent to track performance and usage volume.

---

## Advanced Features (Future Scope)
1. SMS message sending for guests without WhatsApp.  
2. Automated phone call rounds for non-responsive guests.  
3. Payment and gift integration (credit card, Bit, PayBox).  
4. Expanded event management:
   - Guest communication preferences (e.g., what to bring, food types, budgets).
   - Task management for event organization.
   - Supplier communication.

---

## Assumptions
1. The system can operate at a fixed price (~100 ILS per event) regardless of guest count (up to a reasonable limit).  
2. End users (event organizers) have basic to moderate technical literacy and can use the platform independently after short onboarding.  
3. WhatsApp Cloud API will remain accessible with stable, affordable pricing.  
4. Guests are willing to reply to WhatsApp RSVP messages.  
5. The event industry (in Israel and globally) remains active and demands digital RSVP tools.

---

## Risks
1. The business model may not support competitive pricing versus major platforms.  
2. Strong market competition from existing RSVP tools (e.g., iPlan, Wiwi).  
3. Insufficiently intuitive UX may cause user drop-off.  
4. Potential WhatsApp or Meta policy changes restricting message volume.  
5. Difficulty reaching critical user mass may delay product validation.  
6. Technical performance issues in message delivery or webhook reliability.  
7. Privacy and data protection regulations (GDPR, Israeli Privacy Law) may require extra compliance effort.

---

## Out of Scope
1. Full end-to-end event management (e.g., seating arrangements, supplier logistics, budgeting).  
2. Email or SMS communication (may be added later).  
3. Payment integrations (credit, Bit, PayBox) in the MVP.  
4. Integrations with external systems (CRM, ERP, Venue systems).  
5. Advanced AI analysis (e.g., natural language analysis of responses) — not planned for the first release.

---

## Non-Functional Requirements

### 1. Security
1.1 All communication must use **HTTPS** with valid SSL certificates.  
1.2 Passwords stored securely (Hash + Salt).  
1.3 API access via **token authentication** (JWT or equivalent).  
1.4 Validate WhatsApp (Meta) webhook signatures to prevent spoofing.  
1.5 Compliance with data security standards (e.g., GDPR / ISO27001 in the future).

### 2. Performance & Scalability
2.1 The system must handle sending and receiving **thousands of messages concurrently** without significant latency.  
2.2 Average API response time ≤ **300 ms** for critical endpoints.  
2.3 Dashboard and main views must load within **2 seconds** under normal network conditions.  
2.4 Support **horizontal scaling** for high-load scenarios.

### 3. Availability & Reliability
3.1 System uptime ≥ **99.9%**.  
3.2 Daily database backup and restore capability.  
3.3 Automatic failover in case of component failure.

### 4. Usability
4.1 Responsive UI supporting desktop and mobile.  
4.2 Interactive onboarding wizard for a quick start.  
4.3 Simple multilingual UI (Hebrew/English support in future).  
4.4 Max 3 clicks to reach core actions (create event, add guests, send messages).

### 5. Compatibility
5.1 Supported browsers: Chrome, Edge, Safari, Firefox (latest 2 versions).  
5.2 Full compliance with WhatsApp Cloud API and Meta’s terms.  
5.3 Support for importing Excel files in `.xlsx` and `.csv` formats.

### 6. Maintainability & Monitoring
6.1 Well-documented APIs (Swagger / OpenAPI).  
6.2 Centralized audit trail for all message activity (incoming/outgoing).  
6.3 Real-time monitoring and alerting for failures, load spikes, and security issues.  
6.4 Deployment downtime ≤ **15 minutes** for upgrades.

### 7. Privacy
7.1 All personal data (names, phone numbers) stored securely.  
7.2 No use of personal data for marketing without explicit consent.  
7.3 Event organizers can permanently delete event or guest data.

---

## Metrics

### 1. Adoption & Usage
- Number of new events created per month.  
- Active users (DAU/WAU/MAU).  
- Total guests managed through the system.  
- Wizard completion rate (users who reach "Send Invitations" stage).

### 2. Guest Engagement
- RSVP response rate (responses / total guests).  
- Average response time (from invite sent to response received).  
- Percentage of responses via public RSVP link vs free-form messages.

### 3. System Efficiency
- Average time from guest import to invite sent.  
- Dashboard average load time.  
- Average webhook processing time (from WhatsApp delivery/read to DB update).

### 4. Accuracy & Reliability
- RSVP data accuracy (vs actual attendance in pilot events).  
- WhatsApp API message delivery rate.  
- Message failure rate.  
- System uptime ≥ 99.9%.

### 5. User Experience
- NPS (Net Promoter Score) from first-time organizers.  
- Average user satisfaction score (1–5).  
- Wizard abandonment rate.

### 6. Business Metrics
- Average cost per event (hosting + WhatsApp messages).  
- Average revenue per organizer/event.  
- Conversion rate (free → paid users).  
- LTV/CAC ratio (lifetime value vs acquisition cost).

### 7. Scalability
- Maximum messages per minute without degradation.  
- Maximum concurrent events supported without slowdown.

---

**End of Document – K-Wed PRD**


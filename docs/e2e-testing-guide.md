# K-Wed End-to-End Testing Guide

This guide covers end-to-end testing of K-Wed in a deployed environment.

## Prerequisites

- Deployed backend (GCP Cloud Run)
- Deployed frontend (Vercel)
- PlanetScale database configured
- WhatsApp Business API configured
- Admin user created

## Test Execution

All tests should be performed against the deployed environment, not localhost.

## Test #27: Complete RSVP Flow via WhatsApp

**Objective**: Verify guests can RSVP via WhatsApp and status updates in dashboard

### Prerequisites
- Event created with at least one guest
- Guest has valid phone number

### Steps
1. Login to admin dashboard
2. Navigate to event details
3. Click "Manage Guests"
4. Add test guest with your phone number
5. Click "Send Message" for the guest
6. Verify WhatsApp message received with interactive buttons
7. Click "Yes" button in WhatsApp
8. Return to dashboard
9. Refresh page
10. Verify guest status changed to "CONFIRMED"

### Alternative: Text Reply
1. After receiving WhatsApp message
2. Reply with text: "yes", "no", or "maybe"
3. Verify status updates accordingly

### Expected Results
- ✅ Message received on WhatsApp within 30 seconds
- ✅ Interactive buttons displayed (Yes/No/Maybe)
- ✅ Button click triggers status update
- ✅ Text reply recognized and updates status
- ✅ Dashboard reflects new status immediately on refresh
- ✅ Webhook logs recorded in database

### Verification Queries
```sql
-- Check sent messages
SELECT * FROM event_1_schema.sent_messages ORDER BY created_at DESC LIMIT 5;

-- Check webhook logs
SELECT * FROM event_1_schema.webhook_logs ORDER BY created_at DESC LIMIT 10;

-- Check guest status
SELECT id, name, phone, rsvp_status FROM event_1_schema.guests WHERE phone = '+YOUR_PHONE';
```

---

## Test #28: Admin User Creation and Event Setup Flow

**Objective**: Verify admin can create users and new users can create events

### Prerequisites
- Admin user credentials

### Steps
1. Login as admin (admin@kwed.app)
2. Open browser console
3. Create new user via API:
```javascript
fetch('https://your-backend.run.app/api/users', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
    'Authorization': 'Bearer ' + localStorage.getItem('k-wed-token')
  },
  body: JSON.stringify({
    name: 'Test User',
    email: 'testuser@example.com',
    phone: '+1234567890',
    password: 'password123',
    role: 'USER'
  })
}).then(r => r.json()).then(console.log);
```
4. Logout
5. Login as new user (testuser@example.com / password123)
6. Navigate to wizard (/wizard) or click "Create Event"
7. Fill in event details:
   - Event Name: "Test Wedding"
   - Date: Future date
   - Location: "Test Venue"
   - Description: Optional
8. Click "Next"
9. Review and click "Create Event"
10. Verify redirected to event details page

### Expected Results
- ✅ Admin can create new user
- ✅ New user receives proper credentials
- ✅ New user can login
- ✅ Wizard guides through event creation
- ✅ Event persisted in database
- ✅ Event appears in dashboard
- ✅ Event schema created automatically

---

## Test #29: Guest Import and Message Sending Flow

**Objective**: Verify CSV import and bulk messaging capabilities

### Prerequisites
- Event created
- Sample CSV file prepared

### Sample CSV File
Create `test-guests.csv`:
```csv
name,phone,groupName,notes
John Doe,+1234567890,Family,Vegetarian
Jane Smith,+0987654321,Friends,
Bob Johnson,+1122334455,Coworkers,Plus one
```

### Steps
1. Login to dashboard
2. Navigate to event
3. Click "Manage Guests"
4. Click "Import Guests"
5. Select `test-guests.csv` file
6. Click "Upload"
7. Verify success message with count
8. Return to guests list
9. Verify all 3 guests imported
10. Select first guest
11. Click "Send Message"
12. Verify confirmation

### Expected Results
- ✅ CSV file uploads successfully
- ✅ All valid guests imported
- ✅ Invalid rows reported with errors
- ✅ Success count displayed
- ✅ Guests appear in list with correct data
- ✅ Message sent successfully
- ✅ Status tracked in sent_messages table

---

## Test #30: Dashboard RSVP Statistics Update

**Objective**: Verify dashboard statistics reflect guest responses

### Prerequisites
- Event with multiple guests (at least 5)

### Steps
1. Login to dashboard
2. Navigate to event details
3. Note current statistics:
   - Invited: X
   - Confirmed: Y
   - Pending: Z
   - Declined: W
4. Have multiple guests respond via WhatsApp:
   - 2 guests reply "yes"
   - 1 guest replies "no"
   - 1 guest replies "maybe"
5. Wait 10 seconds for webhooks to process
6. Refresh dashboard
7. Verify statistics updated

### Expected Results
- ✅ Invited count remains constant
- ✅ Confirmed increases by 2
- ✅ Declined increases by 1
- ✅ Maybe increases by 1 (if tracked)
- ✅ Pending decreases by 4
- ✅ Statistics add up correctly

---

## Test #31: WhatsApp Webhook Event Processing

**Objective**: Verify all webhook events are received and processed

### Prerequisites
- Event with guest
- WhatsApp webhook configured

### Steps
1. Send message to guest via dashboard
2. Note message ID from response
3. Monitor backend logs:
```bash
gcloud run services logs tail k-wed-backend --region us-central1
```
4. Wait for guest to receive message
5. Check logs for "delivered" webhook
6. Have guest open message
7. Check logs for "read" webhook
8. Have guest reply via WhatsApp
9. Check logs for "message" webhook

### Expected Results
- ✅ Message sent webhook logged
- ✅ Delivered webhook received within 30s
- ✅ sent_messages status updated to "delivered"
- ✅ Read webhook received when opened
- ✅ sent_messages status updated to "read"
- ✅ Reply webhook received
- ✅ Reply logged in webhook_logs table
- ✅ All webhooks have valid signatures

### Verification Queries
```sql
-- Check message status progression
SELECT id, whatsapp_message_id, status, created_at, updated_at 
FROM event_1_schema.sent_messages 
WHERE whatsapp_message_id = 'wamid.XXX';

-- Check webhook events
SELECT id, event_type, status, created_at 
FROM event_1_schema.webhook_logs 
WHERE message_id = 'wamid.XXX'
ORDER BY created_at;
```

---

## Test #32: Error Handling - Invalid RSVP Token

**Objective**: Verify graceful error handling for invalid access

### Note
This test is for future RSVP page feature (not currently implemented in Phase 1).

### Steps
1. Navigate to `/rsvp/invalid-token-12345`
2. Verify error page displayed
3. Check no console errors
4. Verify backend logs show 404 or validation error

### Expected Results
- ✅ User-friendly error message displayed
- ✅ No application crash
- ✅ Appropriate HTTP status code
- ✅ Error logged for monitoring

---

## Test #33: Mobile Responsiveness

**Objective**: Verify UI works on mobile devices

### Devices to Test
- iOS Safari (iPhone 12+)
- Android Chrome (Samsung Galaxy S21+)

### Steps
1. Open frontend on mobile device
2. Test login page:
   - Input fields tappable
   - Keyboard doesn't obscure inputs
   - Login button accessible
3. Test dashboard:
   - Event cards display properly
   - No horizontal scrolling
   - Touch targets at least 44x44px
4. Test event details:
   - All content visible
   - Buttons accessible
   - Stats readable
5. Test guest management:
   - Table scrollable
   - Action buttons tappable
   - Forms usable
6. Test guest import:
   - File picker works
   - Upload button accessible

### Expected Results
- ✅ No horizontal scrolling required
- ✅ All touch targets minimum 44x44px
- ✅ Text readable without zooming
- ✅ Forms completely accessible
- ✅ Buttons don't overlap
- ✅ Content doesn't overflow viewport
- ✅ Navigation works smoothly

---

## Test Automation (Future)

For future iterations, consider automating these tests with:

- **Cypress**: For frontend E2E tests
- **Playwright**: For cross-browser testing
- **Postman/Newman**: For API testing
- **K6**: For load testing

### Sample Cypress Test

```javascript
describe('RSVP Flow', () => {
  it('should complete full RSVP via dashboard', () => {
    cy.visit('https://k-wed.vercel.app/login');
    cy.get('input[type="email"]').type('admin@kwed.app');
    cy.get('input[type="password"]').type('password');
    cy.get('button[type="submit"]').click();
    cy.url().should('include', '/dashboard');
    // ... rest of test
  });
});
```

---

## Reporting Issues

When a test fails, collect:

1. **Screenshots**: Visual proof of failure
2. **Browser Console Logs**: JavaScript errors
3. **Network Tab**: Failed API calls
4. **Backend Logs**: Server-side errors
5. **Database State**: Relevant table data

Example bug report:
```
Test: #27 - Complete RSVP Flow via WhatsApp
Status: FAILED
Step: Verify guest status changed to "CONFIRMED"
Expected: Guest status = CONFIRMED
Actual: Guest status = PENDING

Logs:
- WhatsApp message sent successfully (wamid.XXX)
- No webhook received after 5 minutes
- Backend logs show: "Webhook signature validation failed"

Root Cause: WHATSAPP_APP_SECRET environment variable incorrect
Fix: Updated env var and redeployed
```

---

## Test Sign-off

After completing all tests, document results:

| Test # | Test Name | Status | Notes |
|--------|-----------|--------|-------|
| 27 | Complete RSVP Flow via WhatsApp | ✅ PASS | - |
| 28 | Admin User Creation and Event Setup | ✅ PASS | - |
| 29 | Guest Import and Message Sending | ✅ PASS | - |
| 30 | Dashboard RSVP Statistics Update | ✅ PASS | - |
| 31 | WhatsApp Webhook Event Processing | ✅ PASS | - |
| 32 | Error Handling - Invalid RSVP Token | ⚠️ SKIP | Future feature |
| 33 | Mobile Responsiveness | ✅ PASS | Tested on iPhone 13 & Galaxy S21 |

Sign-off:
- Tester: _________________
- Date: _________________
- Environment: Production / Staging
- Build Version: _________________


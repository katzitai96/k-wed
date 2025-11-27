# K-Wed Deployment Guide

This guide covers deploying K-Wed to production environments.

## Architecture

- **Frontend**: Vercel (Angular SPA)
- **Backend**: GCP Cloud Run (Spring Boot)
- **Database**: PlanetScale (MySQL)
- **Redis**: Upstash (Message queue)
- **WhatsApp**: Meta WhatsApp Cloud API

## Prerequisites

- GCP account with billing enabled
- PlanetScale account
- Vercel account
- Upstash account
- WhatsApp Business API credentials

## Phase 1: Database Setup (PlanetScale)

### 1.1 Create Database

**Install PlanetScale CLI:**

Unix/Linux/macOS:
```bash
brew install planetscale/tap/pscale
```

Windows:
```powershell
scoop bucket add pscale https://github.com/planetscale/scoop-bucket.git
scoop install pscale mysql
```

**Setup Database:**

```bash
# Login to PlanetScale
pscale auth login

# Create database
pscale database create k-wed-prod --region us-east

# Create branch (production)
pscale branch create k-wed-prod main
```

**Or use the automated script:**
```bash
# Unix/Linux/macOS
./scripts/setup-database.sh

# Windows PowerShell
.\scripts\setup-database.ps1
```

### 1.2 Get Connection String

```bash
# Create password for main branch
pscale password create k-wed-prod main db-password

# Note the connection details:
# - Host
# - Username
# - Password
```

### 1.3 Apply Migrations

The application will automatically apply Flyway migrations on startup. Ensure your `application.yml` has the correct connection details.

## Phase 2: Backend Deployment (GCP Cloud Run)

### 2.1 Setup GCP Project

```bash
# Install gcloud CLI
# https://cloud.google.com/sdk/docs/install

# Login
gcloud auth login

# Create project
gcloud projects create k-wed-prod --name="K-Wed Production"

# Set project
gcloud config set project k-wed-prod

# Enable required APIs
gcloud services enable \
  run.googleapis.com \
  artifactregistry.googleapis.com \
  cloudbuild.googleapis.com
```

### 2.2 Create Artifact Registry

```bash
# Create Docker repository
gcloud artifacts repositories create k-wed-backend \
  --repository-format=docker \
  --location=us-central1 \
  --description="K-Wed Backend Docker Images"
```

### 2.3 Build and Push Docker Image

**Unix/Linux/macOS:**
```bash
# Navigate to backend directory
cd backend

# Configure Docker auth
gcloud auth configure-docker us-central1-docker.pkg.dev

# Build image
docker build -t us-central1-docker.pkg.dev/k-wed-prod/k-wed-backend/app:latest .

# Push image
docker push us-central1-docker.pkg.dev/k-wed-prod/k-wed-backend/app:latest
```

**Windows PowerShell:**
```powershell
# Navigate to backend directory
cd backend

# Configure Docker auth
gcloud auth configure-docker us-central1-docker.pkg.dev

# Build image
docker build -t us-central1-docker.pkg.dev/k-wed-prod/k-wed-backend/app:latest .

# Push image
docker push us-central1-docker.pkg.dev/k-wed-prod/k-wed-backend/app:latest
```

**Or use the automated script:**
```bash
# Unix/Linux/macOS
./scripts/deploy-backend.sh

# Windows PowerShell
.\scripts\deploy-backend.ps1
```

### 2.4 Deploy to Cloud Run

```bash
# Deploy
gcloud run deploy k-wed-backend \
  --image us-central1-docker.pkg.dev/k-wed-prod/k-wed-backend/app:latest \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --port 8080 \
  --memory 1Gi \
  --cpu 1 \
  --min-instances 0 \
  --max-instances 10 \
  --timeout 300 \
  --set-env-vars "SPRING_PROFILES_ACTIVE=prod" \
  --set-env-vars "DB_HOST=<planetscale-host>" \
  --set-env-vars "DB_USERNAME=<planetscale-username>" \
  --set-env-vars "DB_PASSWORD=<planetscale-password>" \
  --set-env-vars "DB_NAME=k-wed-prod" \
  --set-env-vars "JWT_SECRET=<your-jwt-secret>" \
  --set-env-vars "JWT_EXPIRY_MS=3600000" \
  --set-env-vars "WHATSAPP_PHONE_NUMBER_ID=<your-phone-number-id>" \
  --set-env-vars "WHATSAPP_ACCESS_TOKEN=<your-access-token>" \
  --set-env-vars "WHATSAPP_VERIFY_TOKEN=<your-verify-token>" \
  --set-env-vars "WHATSAPP_APP_SECRET=<your-app-secret>"

# Get service URL
gcloud run services describe k-wed-backend --region us-central1 --format 'value(status.url)'
```

### 2.5 Test Backend

```bash
# Health check
curl https://k-wed-backend-xxxxx.run.app/actuator/health

# Should return: {"status":"UP"}
```

## Phase 3: Frontend Deployment (Vercel)

### 3.1 Connect Repository

1. Go to https://vercel.com
2. Click "Add New Project"
3. Import your Git repository
4. Vercel will auto-detect Angular

### 3.2 Configure Environment Variables

In Vercel dashboard, add:

```
API_URL=https://k-wed-backend-xxxxx.run.app
```

### 3.3 Deploy

```bash
# Install Vercel CLI (optional)
npm i -g vercel

# Deploy from command line
cd frontend
vercel --prod

# Or push to main branch for automatic deployment
```

### 3.4 Test Frontend

Visit your Vercel URL (e.g., https://k-wed.vercel.app) and verify:
- Login page loads
- Can login (use admin credentials)
- Dashboard displays

## Phase 4: Infrastructure Configuration

### 4.1 Configure CORS

Update `backend/src/main/java/com/kwed/security/SecurityConfig.java`:

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of(
        "https://k-wed.vercel.app",
        "https://your-custom-domain.com"
    ));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("*"));
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

Redeploy backend after this change.

### 4.2 Configure WhatsApp Webhook

1. Go to Meta for Developers: https://developers.facebook.com
2. Navigate to your WhatsApp app
3. Go to WhatsApp > Configuration
4. Set Callback URL: `https://k-wed-backend-xxxxx.run.app/api/webhooks/whatsapp`
5. Set Verify Token: (same as WHATSAPP_VERIFY_TOKEN env var)
6. Subscribe to webhook fields:
   - messages
   - message_status

### 4.3 Test Webhook

```bash
# Verify webhook is accessible
curl "https://k-wed-backend-xxxxx.run.app/api/webhooks/whatsapp?hub.mode=subscribe&hub.challenge=test&hub.verify_token=<your-verify-token>"

# Should return: test
```

### 4.4 Custom Domain (Optional)

**Vercel:**
1. Go to project settings > Domains
2. Add your custom domain
3. Follow DNS configuration instructions

**Cloud Run:**
```bash
# Map custom domain
gcloud run domain-mappings create \
  --service k-wed-backend \
  --domain api.yourdomain.com \
  --region us-central1
```

## Phase 5: Initial Testing

### 5.1 Create Admin User

```bash
# Connect to database
pscale shell k-wed-prod main

# Insert admin user (password: changeme123)
INSERT INTO users (name, email, phone, password_hash, role, created_at, updated_at)
VALUES (
  'Admin User',
  'admin@kwed.app',
  '+1234567890',
  '$2a$10$N9qo8uLOickgx2ZMRZoMye/IH.sQ3h7J5.oq.OGpZSNR0UxY5KQeG',
  'ADMIN',
  NOW(),
  NOW()
);
```

### 5.2 Test Login

1. Visit frontend URL
2. Login with: admin@kwed.app / changeme123
3. Verify dashboard loads

### 5.3 Test Event Creation

1. Click "Create Event" or visit Wizard
2. Fill in event details
3. Create event
4. Verify event appears in dashboard

### 5.4 Test Guest Management

1. Open an event
2. Click "Manage Guests"
3. Add a test guest
4. Verify guest appears in list

### 5.5 Test WhatsApp Integration

1. Add a guest with your phone number
2. Click "Send Message" button
3. Verify message received on WhatsApp
4. Reply with "yes", "no", or "maybe"
5. Verify guest RSVP status updates

## Monitoring and Logs

### View Backend Logs

```bash
# Stream logs
gcloud run services logs tail k-wed-backend --region us-central1

# View recent logs
gcloud run services logs read k-wed-backend --region us-central1 --limit 50
```

### View Frontend Logs

In Vercel dashboard:
1. Go to project
2. Click on deployment
3. View "Functions" tab for logs

### Database Monitoring

```bash
# View insights
pscale database insights k-wed-prod main

# View query stats
pscale database query-stats k-wed-prod main
```

## Rollback Procedure

### Backend Rollback

```bash
# List revisions
gcloud run revisions list --service k-wed-backend --region us-central1

# Rollback to previous revision
gcloud run services update-traffic k-wed-backend \
  --to-revisions <previous-revision>=100 \
  --region us-central1
```

### Frontend Rollback

In Vercel dashboard:
1. Go to Deployments
2. Find previous working deployment
3. Click "Promote to Production"

## Security Checklist

- [ ] All secrets stored as environment variables (not in code)
- [ ] HTTPS enforced on all services
- [ ] CORS configured with specific origins (no wildcards)
- [ ] Database uses SSL connections
- [ ] JWT secret is strong and randomly generated
- [ ] WhatsApp webhook signature validation enabled
- [ ] Cloud Run service has minimum required permissions
- [ ] Non-root user in Docker container
- [ ] Health checks configured
- [ ] Rate limiting enabled (if applicable)

## Cost Estimates

### PlanetScale
- Free tier: 10GB storage, 1 billion row reads/month
- Production: ~$29/month (10GB storage)

### GCP Cloud Run
- Free tier: 2 million requests/month
- Production estimate: $10-50/month (depends on traffic)

### Vercel
- Hobby: Free for personal projects
- Pro: $20/month/user

### Upstash Redis
- Free tier: 10,000 commands/day
- Production: ~$10/month

**Total estimated cost: $70-110/month**

## Troubleshooting

### Backend won't start
- Check environment variables are set correctly
- Verify database connection string
- Check logs: `gcloud run services logs tail k-wed-backend --region us-central1`

### Frontend can't connect to backend
- Verify API_URL environment variable in Vercel
- Check CORS configuration in backend
- Verify backend is publicly accessible

### WhatsApp webhook not receiving events
- Verify webhook URL is correct in Meta dashboard
- Check verify token matches
- Ensure webhook endpoint is publicly accessible
- Check backend logs for webhook errors

### Database connection issues
- Verify PlanetScale credentials
- Check if database branch is promoted to production
- Ensure SSL is enabled in connection string


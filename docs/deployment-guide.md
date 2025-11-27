# K-Wed Deployment Guide

This guide covers the deployment process for the K-Wed backend to Google Cloud Platform (GCP).

## Prerequisites

Before deploying, ensure you have the following installed:

1. **Google Cloud SDK (gcloud)**
   - Download: https://cloud.google.com/sdk/docs/install
   - Verify: `gcloud --version`

2. **Docker Desktop**
   - Download: https://www.docker.com/products/docker-desktop
   - Verify: `docker --version`

3. **Git** (for version tagging)
   - Verify: `git --version`

## Initial Setup

### Step 1: Authenticate with Google Cloud

```powershell
gcloud auth login
```

This will open a browser window for you to authenticate with your Google account.

### Step 2: Run the GCP Setup Script

Before deploying for the first time, run the setup script to configure all required GCP resources:

```powershell
.\scripts\setup-gcp.ps1
```

This script will:
- ✅ Verify your GCP project access
- ✅ Enable required APIs (Artifact Registry, Cloud Run, Cloud Build)
- ✅ Create the Artifact Registry repository if it doesn't exist
- ✅ Verify/grant necessary IAM permissions
- ✅ Configure Docker authentication

**Required IAM Roles:**
- `roles/artifactregistry.writer` - Push Docker images
- `roles/run.admin` - Deploy to Cloud Run
- `roles/iam.serviceAccountUser` - Use service accounts

If you don't have permission to grant roles, the script will display commands for your project administrator to run.

## Deployment

### Deploy Backend to Cloud Run

Once setup is complete, deploy the backend:

```powershell
.\scripts\deploy-backend.ps1
```

This script will:
1. Build the Docker image from the backend code
2. Tag the image with the git commit hash
3. Push the image to Artifact Registry
4. Deploy the image to Cloud Run
5. Test the health endpoint

### Configuration

You can customize the deployment using environment variables:

```powershell
# Set custom project ID
$env:GCP_PROJECT_ID = "my-project-id"

# Set custom region
$env:GCP_REGION = "europe-west1"

# Run deployment
.\scripts\deploy-backend.ps1
```

**Default Configuration:**
- Project ID: `k-wed-prod`
- Region: `us-central1`
- Service Name: `k-wed-backend`
- Port: `8080`
- Memory: `1Gi`
- CPU: `1`
- Min Instances: `0` (scales to zero)
- Max Instances: `10`
- Timeout: `300` seconds

## Deployment Architecture

```
┌─────────────────┐
│   Developer     │
│    Machine      │
└────────┬────────┘
         │
         │ 1. Build Docker Image
         ↓
┌─────────────────┐
│  Docker Build   │
│  (Multi-stage)  │
└────────┬────────┘
         │
         │ 2. Push Image
         ↓
┌─────────────────┐
│   Artifact      │
│   Registry      │
│  (GCP Docker)   │
└────────┬────────┘
         │
         │ 3. Deploy
         ↓
┌─────────────────┐
│   Cloud Run     │
│   (Backend)     │
└─────────────────┘
```

## Troubleshooting

### Error: Permission Denied

**Symptom:**
```
error from registry: Permission "artifactregistry.repositories.uploadArtifacts" denied
```

**Solution:**
Run the setup script to verify and grant permissions:
```powershell
.\scripts\setup-gcp.ps1
```

### Error: Project Not Found

**Symptom:**
```
WARNING: [user@gmail.com] does not have permission to access projects instance [k-wed-prod]
```

**Solution:**
1. Verify the project exists in GCP Console
2. Ensure billing is enabled on the project
3. Check that your account has access to the project
4. Set the correct project ID:
   ```powershell
   $env:GCP_PROJECT_ID = "your-actual-project-id"
   ```

### Error: API Not Enabled

**Symptom:**
```
API [artifactregistry.googleapis.com] not enabled on project
```

**Solution:**
Run the setup script which will enable all required APIs:
```powershell
.\scripts\setup-gcp.ps1
```

### Error: Docker Not Running

**Symptom:**
```
error during connect: ... Docker daemon is not running
```

**Solution:**
Start Docker Desktop and wait for it to be fully running before deploying.

## Health Check

After deployment, the script automatically tests the health endpoint:

```powershell
# Manual health check
$SERVICE_URL = gcloud run services describe k-wed-backend --region us-central1 --format 'value(status.url)'
Invoke-WebRequest -Uri "$SERVICE_URL/actuator/health"
```

Expected response:
```json
{
  "status": "UP"
}
```

## Viewing Logs

View Cloud Run logs:

```powershell
# Stream logs
gcloud run services logs tail k-wed-backend --region us-central1

# View recent logs
gcloud run services logs read k-wed-backend --region us-central1 --limit 50
```

## Rollback

To rollback to a previous version:

```powershell
# List revisions
gcloud run revisions list --service k-wed-backend --region us-central1

# Rollback to specific revision
gcloud run services update-traffic k-wed-backend `
  --to-revisions REVISION_NAME=100 `
  --region us-central1
```

## CI/CD Integration

For automated deployments, consider setting up GitHub Actions or Cloud Build:

1. Store GCP credentials as secrets
2. Run the setup script once manually
3. Use service accounts with minimal required permissions
4. Automate the deployment script in your CI/CD pipeline

## Cost Optimization

- **Scale to Zero**: Backend scales to 0 instances when not in use (default)
- **Right-sizing**: Adjust memory/CPU based on actual usage
- **Regional Deployment**: Choose closest region to users
- **Artifact Registry**: Old images are kept; consider cleanup policies

## Security Best Practices

1. **Never commit credentials** - Use environment variables or Secret Manager
2. **Use service accounts** - Don't use personal accounts in CI/CD
3. **Principle of least privilege** - Grant only required permissions
4. **Enable audit logs** - Track all deployment activities
5. **Use private networking** - Consider VPC connectors for private services

## Support

For issues or questions:
1. Check this troubleshooting guide
2. Review Cloud Run logs
3. Verify setup script ran successfully
4. Contact the development team

## Related Documentation

- [Implementation Plan](./implementation_plan.md)
- [Technical Requirements Document](./k_wed_trd.md)
- [E2E Testing Guide](./e2e-testing-guide.md)


# K-Wed Backend Deployment Script (PowerShell)
# This script builds and deploys the backend to GCP Cloud Run

$ErrorActionPreference = "Continue"

# Colors for output
function Write-Success { Write-Host $args -ForegroundColor Green }
function Write-Info { Write-Host $args -ForegroundColor Yellow }
function Write-Error { Write-Host $args -ForegroundColor Red }

Write-Success "K-Wed Backend Deployment"
Write-Host "================================"

# Check if required tools are installed
$gclouCheck = Get-Command gcloud -ErrorAction SilentlyContinue
if (-not $gclouCheck) {
    Write-Error "Error: gcloud CLI is not installed"
    Write-Host "Install from: https://cloud.google.com/sdk/docs/install"
    exit 1
}

$dockerCheck = Get-Command docker -ErrorAction SilentlyContinue
if (-not $dockerCheck) {
    Write-Error "Error: docker is not installed"
    Write-Host "Install from: https://www.docker.com/products/docker-desktop"
    exit 1
}

# Configuration
$PROJECT_ID = if ($env:GCP_PROJECT_ID) { $env:GCP_PROJECT_ID } else { "kwed-prod" }
$REGION = if ($env:GCP_REGION) { $env:GCP_REGION } else { "us-central1" }
$SERVICE_NAME = "k-wed-backend"
$REPOSITORY = "k-wed-backend"
$IMAGE_NAME = "app"

# Set GCP project
Write-Info "Setting GCP project to $PROJECT_ID"
$setProjectOutput = gcloud config set project $PROJECT_ID 2>&1
$projectExitCode = $LASTEXITCODE

if ($projectExitCode -ne 0) {
    Write-Error "Failed to set project or access denied"
    Write-Host ""
    Write-Host "Please run the setup script first:" -ForegroundColor Yellow
    Write-Host "  .\scripts\setup-gcp.ps1" -ForegroundColor Cyan
    Write-Host ""
    exit 1
}

# Configure Docker auth
Write-Info "Configuring Docker authentication"
$dockerAuthOutput = gcloud auth configure-docker "$REGION-docker.pkg.dev" 2>&1
$dockerAuthExitCode = $LASTEXITCODE

if ($dockerAuthExitCode -ne 0) { 
    Write-Error "Failed to configure Docker authentication"
    exit $dockerAuthExitCode 
}

# Navigate to backend directory
$scriptDir = Split-Path -Parent $PSCommandPath
Set-Location "$scriptDir\..\backend"

# Get git commit hash for tagging
$gitHash = "latest"
$gitOutput = git rev-parse --short HEAD 2>&1 | Out-String
$gitExitCode = $LASTEXITCODE

if ($gitExitCode -eq 0) {
    $gitHashTemp = $gitOutput.Trim()
    if (-not [string]::IsNullOrWhiteSpace($gitHashTemp) -and $gitHashTemp -notmatch "fatal") {
        $gitHash = $gitHashTemp
        Write-Info "Using git hash: $gitHash"
    } else {
        Write-Info "No git repository found, using 'latest' tag"
    }
} else {
    Write-Info "No git repository found, using 'latest' tag"
}

# Build Docker image
$IMAGE_TAG = "$REGION-docker.pkg.dev/$PROJECT_ID/$REPOSITORY/${IMAGE_NAME}:$gitHash"
$IMAGE_LATEST = "$REGION-docker.pkg.dev/$PROJECT_ID/$REPOSITORY/${IMAGE_NAME}:latest"

Write-Info "Building Docker image: $IMAGE_TAG"
docker build -t $IMAGE_TAG -t $IMAGE_LATEST .
if ($LASTEXITCODE -ne 0) {
    Write-Error "Docker build failed"
    exit $LASTEXITCODE
}

# Push Docker image
Write-Info "Pushing Docker image"
docker push $IMAGE_TAG
if ($LASTEXITCODE -ne 0) {
    Write-Error "Docker push failed"
    Write-Host ""
    Write-Host "This usually means:" -ForegroundColor Yellow
    Write-Host "  1. The Artifact Registry repository doesn't exist" -ForegroundColor Yellow
    Write-Host "  2. You don't have permission to push images" -ForegroundColor Yellow
    Write-Host ""
    Write-Host "Please run the setup script:" -ForegroundColor Yellow
    Write-Host "  .\scripts\setup-gcp.ps1" -ForegroundColor Cyan
    Write-Host ""
    exit $LASTEXITCODE
}

docker push $IMAGE_LATEST
if ($LASTEXITCODE -ne 0) {
    Write-Error "Docker push failed"
    exit $LASTEXITCODE
}

# Deploy to Cloud Run
Write-Info "Deploying to Cloud Run"
gcloud run deploy $SERVICE_NAME `
  --image $IMAGE_TAG `
  --platform managed `
  --region $REGION `
  --allow-unauthenticated `
  --port 8080 `
  --memory 1Gi `
  --cpu 1 `
  --min-instances 0 `
  --max-instances 10 `
  --timeout 300

if ($LASTEXITCODE -ne 0) {
    Write-Error "Cloud Run deployment failed"
    exit $LASTEXITCODE
}

# Get service URL
$SERVICE_URL = gcloud run services describe $SERVICE_NAME --region $REGION --format 'value(status.url)'

Write-Host ""
Write-Success "Deployment successful!"
Write-Host "Service URL: $SERVICE_URL"
Write-Host "Health check: $SERVICE_URL/actuator/health"

# Test health endpoint
Write-Host ""
Write-Info "Testing health endpoint (waiting 5 seconds for service to start)..."
Start-Sleep -Seconds 5

try {
    $response = Invoke-WebRequest -Uri "$SERVICE_URL/actuator/health" -UseBasicParsing -TimeoutSec 10
    if ($response.StatusCode -eq 200) {
        Write-Success "Health check passed!"
    } else {
        Write-Error "Health check returned status code: $($response.StatusCode)"
    }
} catch {
    Write-Error "Health check failed: $($_.Exception.Message)"
}


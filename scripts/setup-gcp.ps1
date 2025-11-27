# K-Wed GCP Setup Script (PowerShell)
# This script sets up all required GCP resources for the backend deployment

$ErrorActionPreference = "Continue"

# Colors for output
function Write-Success { Write-Host $args -ForegroundColor Green }
function Write-Info { Write-Host $args -ForegroundColor Yellow }
function Write-Error { Write-Host $args -ForegroundColor Red }

Write-Success "K-Wed GCP Setup"
Write-Host "================================"

# Check if gcloud is installed
$gclouCheck = Get-Command gcloud -ErrorAction SilentlyContinue
if (-not $gclouCheck) {
    Write-Error "Error: gcloud CLI is not installed"
    Write-Host "Install from: https://cloud.google.com/sdk/docs/install"
    exit 1
}

# Configuration
$PROJECT_ID = if ($env:GCP_PROJECT_ID) { $env:GCP_PROJECT_ID } else { "kwed-prod" }
$REGION = if ($env:GCP_REGION) { $env:GCP_REGION } else { "us-central1" }
$REPOSITORY = "k-wed-backend"
$SERVICE_ACCOUNT_EMAIL = ""

Write-Info "Project ID: $PROJECT_ID"
Write-Info "Region: $REGION"
Write-Info "Repository: $REPOSITORY"
Write-Host ""

# Get current authenticated user
Write-Info "Checking authenticated user..."
$currentAccount = gcloud auth list --filter=status:ACTIVE --format="value(account)" 2>&1 | Out-String
$currentAccount = $currentAccount.Trim()

if ([string]::IsNullOrWhiteSpace($currentAccount)) {
    Write-Error "No authenticated account found"
    Write-Host "Please run: gcloud auth login"
    exit 1
}

Write-Success "Authenticated as: $currentAccount"
Write-Host ""

# Set project
Write-Info "Setting GCP project to $PROJECT_ID"
$setProjectOutput = gcloud config set project $PROJECT_ID 2>&1
$setProjectExitCode = $LASTEXITCODE

if ($setProjectExitCode -ne 0) {
    Write-Error "Failed to set project. The project may not exist or you don't have access."
    Write-Host "Please verify the project ID and your permissions."
    exit 1
}

# Check if project exists and we have access
Write-Info "Verifying project access..."
$projectCheck = gcloud projects describe $PROJECT_ID --format="value(projectId)" 2>&1
$projectExitCode = $LASTEXITCODE

if ($projectExitCode -ne 0) {
    Write-Error "Cannot access project '$PROJECT_ID'"
    Write-Host "Please ensure:"
    Write-Host "  1. The project exists"
    Write-Host "  2. You have the necessary permissions"
    Write-Host "  3. Billing is enabled on the project"
    exit 1
}
Write-Success "Project access verified"
Write-Host ""

# Enable required APIs
Write-Info "Enabling required APIs (this may take a few minutes)..."
$requiredApis = @(
    "artifactregistry.googleapis.com",
    "run.googleapis.com",
    "cloudbuild.googleapis.com"
)

$apiEnableFailed = $false
foreach ($api in $requiredApis) {
    Write-Host "  Enabling $api..."
    $apiOutput = gcloud services enable $api --project=$PROJECT_ID 2>&1
    $apiExitCode = $LASTEXITCODE
    
    if ($apiExitCode -eq 0) {
        Write-Success "  ✓ $api enabled"
    } else {
        Write-Host "  ✗ Failed to enable $api" -ForegroundColor Red
        Write-Host "    You may need 'Service Usage Admin' role" -ForegroundColor Yellow
        $apiEnableFailed = $true
    }
}

if ($apiEnableFailed) {
    Write-Host ""
    Write-Host "Some APIs could not be enabled. You may need additional permissions." -ForegroundColor Yellow
    Write-Host "Continuing with setup..." -ForegroundColor Yellow
}
Write-Host ""

# Check if Artifact Registry repository exists
Write-Info "Checking Artifact Registry repository..."
Write-Info "gcloud artifacts repositories describe $REPOSITORY `
    --location=$REGION `
    --project=$PROJECT_ID `
    --format=value(name)" 2>&1
$repoCheck = gcloud artifacts repositories describe $REPOSITORY `
    --location=$REGION `
    --project=$PROJECT_ID `
    --format="value(name)" 2>&1
$repoCheckExitCode = $LASTEXITCODE

if ($repoCheckExitCode -ne 0) {
    Write-Info "Repository '$REPOSITORY' does not exist. Creating it..."
    
    $repoCreate = gcloud artifacts repositories create $REPOSITORY `
        --repository-format=docker `
        --location=$REGION `
        --project=$PROJECT_ID `
        --description="K-Wed Backend Docker images" 2>&1
    $repoCreateExitCode = $LASTEXITCODE
    
    if ($repoCreateExitCode -eq 0) {
        Write-Success "✓ Artifact Registry repository created"
    } else {
        Write-Error "✗ Failed to create repository"
        Write-Host "  You may need 'Artifact Registry Admin' role"
        Write-Host "  Error: $repoCreate"
        exit 1
    }
} else {
    Write-Success "✓ Artifact Registry repository exists"
}
Write-Host ""

# Check IAM permissions
Write-Info "Checking IAM permissions for $currentAccount..."
$requiredRoles = @(
    "roles/artifactregistry.writer",
    "roles/run.admin",
    "roles/iam.serviceAccountUser"
)

$missingRoles = @()

foreach ($role in $requiredRoles) {
    $hasRole = gcloud projects get-iam-policy $PROJECT_ID `
        --flatten="bindings[].members" `
        --format="table(bindings.role)" `
        --filter="bindings.members:user:$currentAccount AND bindings.role:$role" 2>&1 | Out-String
    
    if ($hasRole -match $role) {
        Write-Success "  ✓ $role"
    } else {
        Write-Host "  ✗ Missing: $role" -ForegroundColor Yellow
        $missingRoles += $role
    }
}

if ($missingRoles.Count -gt 0) {
    Write-Host ""
    Write-Host "Missing permissions detected!" -ForegroundColor Yellow
    Write-Host "To grant these permissions, have your project admin run:" -ForegroundColor Yellow
    Write-Host ""
    foreach ($role in $missingRoles) {
        Write-Host "gcloud projects add-iam-policy-binding $PROJECT_ID \``" -ForegroundColor Cyan
        Write-Host "  --member=`"user:$currentAccount`" \``" -ForegroundColor Cyan
        Write-Host "  --role=`"$role`"" -ForegroundColor Cyan
        Write-Host ""
    }
    
    # Try to grant permissions (will fail if user doesn't have permission)
    Write-Info "Attempting to grant missing permissions..."
    $grantSuccess = $true
    
    foreach ($role in $missingRoles) {
        gcloud projects add-iam-policy-binding $PROJECT_ID `
            --member="user:$currentAccount" `
            --role="$role" 2>&1 | Out-Null
        
        if ($LASTEXITCODE -eq 0) {
            Write-Success "  ✓ Granted $role"
        } else {
            Write-Host "  ✗ Could not grant $role (requires Project IAM Admin role)" -ForegroundColor Yellow
            $grantSuccess = $false
        }
    }
    
    if (-not $grantSuccess) {
        Write-Host ""
        Write-Error "Unable to grant all permissions automatically."
        Write-Host "Please contact your GCP project administrator to grant the missing roles."
        exit 1
    }
}

Write-Host ""
Write-Success "✓ All required permissions verified"
Write-Host ""

# Configure Docker authentication
Write-Info "Configuring Docker authentication..."
$dockerAuthOutput = gcloud auth configure-docker "$REGION-docker.pkg.dev" --quiet 2>&1
$dockerAuthExitCode = $LASTEXITCODE

if ($dockerAuthExitCode -eq 0) {
    Write-Success "✓ Docker authentication configured"
} else {
    Write-Error "✗ Failed to configure Docker authentication"
    Write-Host "  Error: $dockerAuthOutput"
    exit 1
}

Write-Host ""
Write-Success "================================================"
Write-Success "GCP Setup Complete!"
Write-Success "================================================"
Write-Host ""
Write-Host "You can now run the deployment script:"
Write-Host "  .\scripts\deploy-backend.ps1" -ForegroundColor Cyan
Write-Host ""


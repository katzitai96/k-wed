# K-Wed Database Setup Script (PowerShell)
# This script sets up the PlanetScale database

$ErrorActionPreference = "Stop"

# Colors for output
function Write-Success { Write-Host $args -ForegroundColor Green }
function Write-Info { Write-Host $args -ForegroundColor Yellow }
function Write-Error { Write-Host $args -ForegroundColor Red }

Write-Success "K-Wed Database Setup"
Write-Host "================================"

# Check if pscale CLI is installed
$pscaleCheck = Get-Command pscale -ErrorAction SilentlyContinue
if (-not $pscaleCheck) {
    Write-Error "Error: pscale CLI is not installed"
    Write-Host ""
    Write-Host "Install with:"
    Write-Host "  scoop bucket add pscale https://github.com/planetscale/scoop-bucket.git"
    Write-Host "  scoop install pscale mysql"
    Write-Host ""
    Write-Host "Or download from: https://github.com/planetscale/cli#installation"
    exit 1
}

# Configuration
$DB_NAME = if ($env:DB_NAME) { $env:DB_NAME } else { "k-wed-prod" }
$DB_REGION = if ($env:DB_REGION) { $env:DB_REGION } else { "us-east" }
$BRANCH_NAME = "main"

# Check if logged in
try {
    $null = pscale auth show 2>&1
    $authOk = $?
} catch {
    $authOk = $false
}

if (-not $authOk) {
    Write-Info "Please login to PlanetScale"
    pscale auth login
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Login failed"
        exit 1
    }
}

# Check if database exists
try {
    $null = pscale database show $DB_NAME 2>&1
    $dbExists = $?
} catch {
    $dbExists = $false
}

if ($dbExists) {
    Write-Info "Database $DB_NAME already exists"
} else {
    Write-Info "Creating database: $DB_NAME"
    pscale database create $DB_NAME --region $DB_REGION --cluster-size PS-10
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Failed to create database"
        exit 1
    }
}

# Check if branch exists
try {
    $null = pscale branch show $DB_NAME $BRANCH_NAME 2>&1
    $branchExists = $?
} catch {
    $branchExists = $false
}

if ($branchExists) {
    Write-Info "Branch $BRANCH_NAME already exists"
} else {
    Write-Info "Creating branch: $BRANCH_NAME"
    pscale branch create $DB_NAME $BRANCH_NAME
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Failed to create branch"
        exit 1
    }
}

# Create password
Write-Info "Creating database password"
$timestamp = [DateTimeOffset]::Now.ToUnixTimeSeconds()
$PASSWORD_NAME = "backend-$timestamp"
pscale password create $DB_NAME $BRANCH_NAME $PASSWORD_NAME --role admin

Write-Host ""
Write-Success "Database setup complete!"
Write-Host ""
Write-Info "Next steps:"
Write-Host "1. Copy the connection details from above"
Write-Host "2. Add them to your backend environment variables:"
Write-Host "   - DB_HOST=<hostname>"
Write-Host "   - DB_USERNAME=<username>"
Write-Host "   - DB_PASSWORD=<password>"
Write-Host "   - DB_NAME=$DB_NAME"
Write-Host ""
Write-Host "3. Create admin user (optional):"
Write-Host "   pscale shell $DB_NAME $BRANCH_NAME"
Write-Host "   Then run the SQL from deployment-guide.md"


# K-Wed Supabase Database Setup Script (PowerShell)
# This script helps set up Supabase database

$ErrorActionPreference = "Stop"

# Colors for output
function Write-Success { Write-Host $args -ForegroundColor Green }
function Write-Info { Write-Host $args -ForegroundColor Yellow }
function Write-Error { Write-Host $args -ForegroundColor Red }

Write-Success "K-Wed Supabase Database Setup"
Write-Host "================================"
Write-Host ""

Write-Info "Supabase Setup Instructions:"
Write-Host ""
Write-Host "1. Go to https://supabase.com and sign up (free)"
Write-Host "2. Click 'New Project'"
Write-Host "3. Fill in:"
Write-Host "   - Project Name: k-wed-prod"
Write-Host "   - Database Password: (choose a strong password)"
Write-Host "   - Region: (choose closest to you)"
Write-Host "4. Wait for project to be created (takes ~2 minutes)"
Write-Host ""
Write-Host "5. Once created, go to Project Settings > Database"
Write-Host "6. Copy the 'Connection String' (URI format)"
Write-Host ""
Write-Info "Environment Variables:"
Write-Host "Parse the connection string and set these in your backend:"
Write-Host ""
Write-Host "Example connection string:"
Write-Host "postgresql://postgres.xxxxx:password@aws-0-us-east-1.pooler.supabase.com:5432/postgres"
Write-Host ""
Write-Host "Set these environment variables:"
Write-Host "  DB_HOST=aws-0-us-east-1.pooler.supabase.com"
Write-Host "  DB_PORT=5432"
Write-Host "  DB_NAME=postgres"
Write-Host "  DB_USERNAME=postgres.xxxxx"
Write-Host "  DB_PASSWORD=your_password"
Write-Host ""
Write-Info "For GCP Cloud Run deployment:"
Write-Host "Add these to your gcloud run deploy command:"
Write-Host '  --set-env-vars "DB_HOST=your-host"'
Write-Host '  --set-env-vars "DB_PORT=5432"'
Write-Host '  --set-env-vars "DB_NAME=postgres"'
Write-Host '  --set-env-vars "DB_USERNAME=your-username"'
Write-Host '  --set-env-vars "DB_PASSWORD=your-password"'
Write-Host ""
Write-Success "Supabase Free Tier Includes:"
Write-Host "  - 500 MB database storage"
Write-Host "  - Unlimited API requests"
Write-Host "  - 2 GB file storage"
Write-Host "  - 50 MB database backup"
Write-Host "  - No credit card required!"
Write-Host ""
Write-Info "After setting up Supabase:"
Write-Host "1. Update your backend/.env or environment variables"
Write-Host "2. Run backend: cd backend && ./gradlew bootRun"
Write-Host "3. Flyway will automatically create tables on first run"
Write-Host ""
Write-Success "Setup instructions displayed!"
Write-Host "Follow the steps above to complete Supabase setup."


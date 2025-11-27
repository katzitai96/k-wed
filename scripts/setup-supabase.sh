#!/bin/bash

# K-Wed Supabase Database Setup Script
# This script helps set up Supabase database

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}K-Wed Supabase Database Setup${NC}"
echo "================================"
echo ""

echo -e "${YELLOW}Supabase Setup Instructions:${NC}"
echo ""
echo "1. Go to https://supabase.com and sign up (free)"
echo "2. Click 'New Project'"
echo "3. Fill in:"
echo "   - Project Name: k-wed-prod"
echo "   - Database Password: (choose a strong password)"
echo "   - Region: (choose closest to you)"
echo "4. Wait for project to be created (takes ~2 minutes)"
echo ""
echo "5. Once created, go to Project Settings > Database"
echo "6. Copy the 'Connection String' (URI format)"
echo ""
echo -e "${YELLOW}Environment Variables:${NC}"
echo "Parse the connection string and set these in your backend:"
echo ""
echo "Example connection string:"
echo "postgresql://postgres.xxxxx:password@aws-0-us-east-1.pooler.supabase.com:5432/postgres"
echo ""
echo "Set these environment variables:"
echo "  DB_HOST=aws-0-us-east-1.pooler.supabase.com"
echo "  DB_PORT=5432"
echo "  DB_NAME=postgres"
echo "  DB_USERNAME=postgres.xxxxx"
echo "  DB_PASSWORD=your_password"
echo ""
echo -e "${YELLOW}For GCP Cloud Run deployment:${NC}"
echo "Add these to your gcloud run deploy command:"
echo '  --set-env-vars "DB_HOST=your-host"'
echo '  --set-env-vars "DB_PORT=5432"'
echo '  --set-env-vars "DB_NAME=postgres"'
echo '  --set-env-vars "DB_USERNAME=your-username"'
echo '  --set-env-vars "DB_PASSWORD=your-password"'
echo ""
echo -e "${GREEN}Supabase Free Tier Includes:${NC}"
echo "  - 500 MB database storage"
echo "  - Unlimited API requests"
echo "  - 2 GB file storage"
echo "  - 50 MB database backup"
echo "  - No credit card required!"
echo ""
echo -e "${YELLOW}After setting up Supabase:${NC}"
echo "1. Update your backend/.env or environment variables"
echo "2. Run backend: cd backend && ./gradlew bootRun"
echo "3. Flyway will automatically create tables on first run"
echo ""
echo -e "${GREEN}Setup instructions displayed!${NC}"
echo "Follow the steps above to complete Supabase setup."


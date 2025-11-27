#!/bin/bash

# K-Wed Database Setup Script
# This script sets up the PlanetScale database

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}K-Wed Database Setup${NC}"
echo "================================"

# Check if pscale CLI is installed
command -v pscale >/dev/null 2>&1 || { 
  echo -e "${RED}Error: pscale CLI is not installed${NC}" 
  echo "Install with: brew install planetscale/tap/pscale"
  exit 1
}

# Configuration
DB_NAME=${DB_NAME:-"k-wed-prod"}
DB_REGION=${DB_REGION:-"us-east"}
BRANCH_NAME="main"

# Check if logged in
if ! pscale auth show >/dev/null 2>&1; then
  echo -e "${YELLOW}Please login to PlanetScale${NC}"
  pscale auth login
fi

# Check if database exists
if pscale database show ${DB_NAME} >/dev/null 2>&1; then
  echo -e "${YELLOW}Database ${DB_NAME} already exists${NC}"
else
  echo -e "${YELLOW}Creating database: ${DB_NAME}${NC}"
  pscale database create ${DB_NAME} --region ${DB_REGION} --cluster-size PS-10
fi

# Check if branch exists
if pscale branch show ${DB_NAME} ${BRANCH_NAME} >/dev/null 2>&1; then
  echo -e "${YELLOW}Branch ${BRANCH_NAME} already exists${NC}"
else
  echo -e "${YELLOW}Creating branch: ${BRANCH_NAME}${NC}"
  pscale branch create ${DB_NAME} ${BRANCH_NAME}
fi

# Create password
echo -e "${YELLOW}Creating database password${NC}"
PASSWORD_NAME="backend-$(date +%s)"
pscale password create ${DB_NAME} ${BRANCH_NAME} ${PASSWORD_NAME} --role admin

echo ""
echo -e "${GREEN}Database setup complete!${NC}"
echo ""
echo -e "${YELLOW}Next steps:${NC}"
echo "1. Copy the connection details from above"
echo "2. Add them to your backend environment variables:"
echo "   - DB_HOST=<hostname>"
echo "   - DB_USERNAME=<username>"
echo "   - DB_PASSWORD=<password>"
echo "   - DB_NAME=${DB_NAME}"
echo ""
echo "3. Create admin user (optional):"
echo "   pscale shell ${DB_NAME} ${BRANCH_NAME}"
echo "   Then run the SQL from deployment-guide.md"


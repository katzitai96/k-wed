#!/bin/bash

# K-Wed Backend Deployment Script
# This script builds and deploys the backend to GCP Cloud Run

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}K-Wed Backend Deployment${NC}"
echo "================================"

# Check if required tools are installed
command -v gcloud >/dev/null 2>&1 || { echo -e "${RED}Error: gcloud CLI is not installed${NC}" >&2; exit 1; }
command -v docker >/dev/null 2>&1 || { echo -e "${RED}Error: docker is not installed${NC}" >&2; exit 1; }

# Configuration
PROJECT_ID=${GCP_PROJECT_ID:-"k-wed-prod"}
REGION=${GCP_REGION:-"us-central1"}
SERVICE_NAME="k-wed-backend"
REPOSITORY="k-wed-backend"
IMAGE_NAME="app"

# Set GCP project
echo -e "${YELLOW}Setting GCP project to ${PROJECT_ID}${NC}"
gcloud config set project ${PROJECT_ID}

# Configure Docker auth
echo -e "${YELLOW}Configuring Docker authentication${NC}"
gcloud auth configure-docker ${REGION}-docker.pkg.dev

# Navigate to backend directory
cd "$(dirname "$0")/../backend"

# Build Docker image
IMAGE_TAG="${REGION}-docker.pkg.dev/${PROJECT_ID}/${REPOSITORY}/${IMAGE_NAME}:$(git rev-parse --short HEAD)"
IMAGE_LATEST="${REGION}-docker.pkg.dev/${PROJECT_ID}/${REPOSITORY}/${IMAGE_NAME}:latest"

echo -e "${YELLOW}Building Docker image: ${IMAGE_TAG}${NC}"
docker build -t ${IMAGE_TAG} -t ${IMAGE_LATEST} .

# Push Docker image
echo -e "${YELLOW}Pushing Docker image${NC}"
docker push ${IMAGE_TAG}
docker push ${IMAGE_LATEST}

# Deploy to Cloud Run
echo -e "${YELLOW}Deploying to Cloud Run${NC}"
gcloud run deploy ${SERVICE_NAME} \
  --image ${IMAGE_TAG} \
  --platform managed \
  --region ${REGION} \
  --allow-unauthenticated \
  --port 8080 \
  --memory 1Gi \
  --cpu 1 \
  --min-instances 0 \
  --max-instances 10 \
  --timeout 300

# Get service URL
SERVICE_URL=$(gcloud run services describe ${SERVICE_NAME} --region ${REGION} --format 'value(status.url)')

echo ""
echo -e "${GREEN}Deployment successful!${NC}"
echo -e "Service URL: ${SERVICE_URL}"
echo -e "Health check: ${SERVICE_URL}/actuator/health"

# Test health endpoint
echo ""
echo -e "${YELLOW}Testing health endpoint${NC}"
sleep 5
curl -f ${SERVICE_URL}/actuator/health && echo -e "\n${GREEN}Health check passed!${NC}" || echo -e "\n${RED}Health check failed!${NC}"


# K-Wed Scripts

This directory contains deployment and utility scripts for K-Wed.

## Deployment Scripts

All scripts are available in both bash (Unix/Linux/macOS) and PowerShell (Windows) versions.

### `deploy-backend.sh` / `deploy-backend.ps1`
Builds and deploys the backend to GCP Cloud Run.

**Prerequisites:**
- `gcloud` CLI installed and configured
- `docker` installed
- Appropriate GCP permissions

**Environment Variables:**
- `GCP_PROJECT_ID` (default: k-wed-prod)
- `GCP_REGION` (default: us-central1)

**Usage:**

Unix/Linux/macOS:
```bash
./scripts/deploy-backend.sh
```

Windows PowerShell:
```powershell
.\scripts\deploy-backend.ps1
```

### `setup-database.sh` / `setup-database.ps1`
Sets up the PlanetScale database and creates necessary branches.

**Prerequisites:**
- `pscale` CLI installed
- PlanetScale account

**PlanetScale CLI Installation:**
- **Windows**: 
  ```powershell
  scoop bucket add pscale https://github.com/planetscale/scoop-bucket.git
  scoop install pscale mysql
  ```
- **macOS**: `brew install planetscale/tap/pscale`
- **Linux**: Download from https://github.com/planetscale/cli

**Environment Variables:**
- `DB_NAME` (default: k-wed-prod)
- `DB_REGION` (default: us-east)

**Usage:**

Unix/Linux/macOS:
```bash
./scripts/setup-database.sh
```

Windows PowerShell:
```powershell
.\scripts\setup-database.ps1
```

## Utility Scripts

Additional utility scripts can be added here for:
- Data migrations
- Database backups
- Local development setup
- Test data generation
- Performance testing

## Notes

- All scripts should be idempotent (safe to run multiple times)
- Scripts should include error handling with `set -e`
- Use colored output for better visibility
- Document all required environment variables
- Include prerequisite checks at script start

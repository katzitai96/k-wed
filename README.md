# K-Wed Monorepo

This repository contains the K-Wed MVP (Phase 1) implementation per `docs/k_wed_trd.md` and `docs/k_wed_prd.md`.

## Structure

- `frontend/` – Angular SPA (Vercel)
- `backend/` – Spring Boot API (Cloud Run)
- `infra/` – IaC, env examples, deployment notes
- `docs/` – PRD/TRD and technical notes
- `scripts/` – Deployment and helper scripts
- `.github/` – GitHub configuration

## Project Status

🎉 **Phase 1 (MVP) - Phases 1-8 Complete**

Current state:
- ✅ Backend API fully implemented (Phases 1-5)
- ✅ Frontend application complete (Phases 6-7)
- ✅ Deployment configurations ready (Phase 8)
- ⏳ Ready for deployment and E2E testing

See [Implementation Plan](docs/implementation_plan.md) for detailed progress.

## Features Implemented

### Backend
- JWT-based authentication
- Event CRUD operations
- Guest management (CRUD, import CSV)
- WhatsApp Cloud API integration
- Interactive button messages
- Webhook handling with signature validation
- RSVP processing via WhatsApp
- Message scheduling (basic)
- Dashboard statistics endpoint

### Frontend
- Login page with form validation
- Dashboard with event cards and RSVP stats
- Event detail view
- Guest management interface
- CSV import functionality
- Onboarding wizard for new events
- Responsive design (mobile-friendly)
- JWT token management with interceptors

## Getting Started

### Local Development

**Backend:**
```bash
cd backend
./gradlew bootRun
# Runs on http://localhost:8080
```

**Frontend:**
```bash
cd frontend
npm install
npm start
# Runs on http://localhost:4200
```

### Documentation

- [Backend README](backend/README.md) - Backend development guide
- [Frontend README](frontend/README.md) - Frontend development guide  
- [Deployment Guide](infra/deployment-guide.md) - Production deployment
- [E2E Testing Guide](docs/e2e-testing-guide.md) - End-to-end testing
- [Implementation Plan](docs/implementation_plan.md) - Development roadmap

### Deployment

Follow the [Deployment Guide](infra/deployment-guide.md) for production deployment to:
- **Backend**: GCP Cloud Run
- **Frontend**: Vercel
- **Database**: Supabase (PostgreSQL)
- **Redis**: Upstash (for Phase 9)

Quick deployment:

**Unix/Linux/macOS:**
```bash
# Setup database (shows Supabase setup instructions)
./scripts/setup-supabase.sh

# Deploy backend
./scripts/deploy-backend.sh

# Deploy frontend (via Vercel CLI or GitHub integration)
cd frontend && vercel --prod
```

**Windows PowerShell:**
```powershell
# Setup database (shows Supabase setup instructions)
.\scripts\setup-supabase.ps1

# Deploy backend
.\scripts\deploy-backend.ps1

# Deploy frontend (via Vercel CLI or GitHub integration)
cd frontend
vercel --prod
```

## Architecture

```
┌─────────────┐      HTTPS      ┌──────────────┐
│   Browser   │ ◄──────────────► │   Vercel     │
│  (Angular)  │                  │  (Frontend)  │
└─────────────┘                  └──────────────┘
                                        │
                                        │ API
                                        ▼
                                 ┌──────────────┐
                                 │  Cloud Run   │
                                 │  (Backend)   │
                                 └──────────────┘
                                        │
                    ┌───────────────────┼───────────────────┐
                    │                   │                   │
                    ▼                   ▼                   ▼
              ┌──────────┐       ┌──────────┐       ┌──────────┐
              │ Supabase │       │ WhatsApp │       │  Upstash │
              │(Postgres)│       │ Cloud API│       │  (Redis) │
              └──────────┘       └──────────┘       └──────────┘
```

## Tech Stack

### Backend
- Java 21
- Spring Boot 3.3.4
- Gradle
- PostgreSQL (via Supabase)
- Flyway (migrations)
- JWT authentication
- WhatsApp Cloud API

### Frontend
- Angular 17 (standalone components)
- TypeScript 5.2
- SCSS
- RxJS
- Jasmine/Karma (testing)

### Infrastructure
- GCP Cloud Run (backend)
- Vercel (frontend)
- PlanetScale (database)
- Upstash Redis (message queue - Phase 9)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

## License

See [LICENSE](LICENSE) for license information.

## Support

For issues and questions, please open a GitHub issue.

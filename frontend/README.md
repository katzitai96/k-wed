# K-Wed Frontend

Angular SPA to manage events, guests, and RSVP flows. Deployed on Vercel.

## Tech Stack

- Angular 17 (standalone components)
- TypeScript 5.2
- SCSS for styling
- Jasmine/Karma for testing

## Project Structure

```
src/
├── app/
│   ├── core/                   # Core services, guards, interceptors
│   │   ├── guards/
│   │   │   └── auth.guard.ts
│   │   ├── interceptors/
│   │   │   └── auth.interceptor.ts
│   │   ├── models/             # Data models and interfaces
│   │   │   ├── auth.model.ts
│   │   │   ├── event.model.ts
│   │   │   ├── guest.model.ts
│   │   │   ├── dashboard.model.ts
│   │   │   └── message.model.ts
│   │   └── services/           # API services
│   │       ├── api.service.ts
│   │       ├── auth.service.ts
│   │       ├── event.service.ts
│   │       ├── guest.service.ts
│   │       ├── dashboard.service.ts
│   │       └── message.service.ts
│   ├── features/               # Feature modules
│   │   ├── auth/
│   │   │   └── login/
│   │   ├── dashboard/
│   │   ├── events/
│   │   │   ├── event-detail/
│   │   │   └── guests/
│   │   │       └── guest-import/
│   │   └── wizard/
│   ├── shared/                 # Shared components
│   │   └── components/
│   ├── app.component.ts
│   ├── app.config.ts
│   └── app.routes.ts
├── environments/
│   ├── environment.ts
│   └── environment.prod.ts
└── styles.scss
```

## Features

### Implemented
- **Authentication**: Login with JWT token management
- **Dashboard**: View all events with RSVP statistics
- **Event Management**: View event details and statistics
- **Guest Management**: CRUD operations for guests
- **Guest Import**: CSV file import for bulk guest addition
- **Onboarding Wizard**: Guided event creation flow
- **Responsive Design**: Mobile-friendly UI

### Module Structure
- **AuthModule**: Login and authentication
- **DashboardModule**: Event overview and statistics
- **EventsModule**: Event management (lazy-loaded)
- **GuestsModule**: Guest CRUD and import (part of EventsModule)
- **WizardModule**: Onboarding flow
- **SharedModule**: Shared components

## Getting Started

### Prerequisites
- Node.js 18+ and npm

### Installation
```bash
cd frontend
npm install
```

### Development
```bash
npm start
# Navigate to http://localhost:4200
```

### Build
```bash
npm run build
# Production build in dist/
```

### Testing
```bash
npm test
# Run unit tests with Karma
```

### Linting
```bash
npm run lint
```

## Environment Variables

Configure the API base URL in `src/environments/`:

- `environment.ts` - Development (points to localhost:8080)
- `environment.prod.ts` - Production (set via build process)

## Deployment

This application is configured for deployment on Vercel:

1. Connect your GitHub repository to Vercel
2. Set environment variables in Vercel dashboard
3. Deploy automatically on push to main branch

## API Integration

All API calls go through the `ApiService` which:
- Adds authentication headers via `AuthInterceptor`
- Handles HTTP operations (GET, POST, PUT, DELETE)
- Provides type-safe responses using TypeScript models

## Routing

- `/login` - Public login page
- `/dashboard` - Protected dashboard (default route)
- `/events/:id` - Event details
- `/events/:id/guests` - Guest management
- `/events/:id/guests/import` - CSV import
- `/wizard` - Onboarding wizard

All routes except `/login` are protected by `authGuard`.


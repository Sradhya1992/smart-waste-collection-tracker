# Smart Waste Collection Tracker

Full-stack assignment project using React, Java Spring Boot, PostgreSQL, a microservice-style backend, and an API gateway.

## Problem Statement

Residents often face unclear waste pickup schedules, missed collections, and limited visibility into recycling efforts. This application lets residents schedule waste pickups and report missed collections, while municipal admins plan routes, collectors update status, and dashboards show recycling/general waste analytics.

## Tech Stack

- Frontend: React + Vite
- Backend: Java 17 + Spring Boot
- Database: PostgreSQL, with H2 fallback for quick local service testing
- Architecture: API Gateway + User, Pickup, Notification, and Analytics services

## Services

| Service | Port | Responsibility |
| --- | --- | --- |
| API Gateway | 8080 | Single entry point for frontend |
| User Service | 8081 | Signup, login, roles |
| Pickup Service | 8082 | Pickup CRUD, route assignment, status updates |
| Notification Service | 8083 | In-app notifications |
| Analytics Service | 8084 | Recycling and area analytics |
| React Frontend | 5173 | User interface |

## Demo Accounts

| Role | Email | Password |
| --- | --- | --- |
| Resident | `resident@demo.com` | `password` |
| Collector | `collector@demo.com` | `password` |
| Admin | `admin@demo.com` | `password` |

## Run Backend Locally

Each service defaults to an in-memory H2 database, so you can start services without PostgreSQL for a quick demo.

```powershell
gradle :user-service:bootRun
gradle :pickup-service:bootRun
gradle :notification-service:bootRun
gradle :analytics-service:bootRun
gradle :api-gateway:bootRun
```

## Run With PostgreSQL

```powershell
docker compose up --build
```

## Run Frontend

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Assignment Deliverables

- Source code: complete project in this repository.
- API documentation: `docs/api-documentation.md` and Swagger UI.
- DB schema: `docs/schema.sql`.
- Architecture: `docs/architecture.md`.
- AI usage log/reflection: `docs/ai-usage-log.md`.
- Demo video suggestion: record login as each role, schedule a pickup, assign route, complete pickup, report missed pickup, and show analytics updating.

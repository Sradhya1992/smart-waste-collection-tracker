# Architecture

## Overview

Smart Waste Collection Tracker is designed as a microservice-based full-stack web application.

```mermaid
flowchart LR
    React["React Frontend"] --> Gateway["API Gateway :8080"]
    Gateway --> User["User Service :8081"]
    Gateway --> Pickup["Pickup Service :8082"]
    Gateway --> Notify["Notification Service :8083"]
    Gateway --> Analytics["Analytics Service :8084"]
    Analytics --> Pickup
    User --> DB[("PostgreSQL")]
    Pickup --> DB
    Notify --> DB
```

## Services

- `api-gateway`: intermediary layer that exposes a single frontend-facing API and forwards requests to the correct backend service.
- `user-service`: manages signup, simulated login, resident/admin/collector roles, and user profiles.
- `pickup-service`: manages pickup scheduling, route assignment, status changes, missed pickup reporting, and waste type records.
- `notification-service`: stores in-app notifications for pickup status and route updates.
- `analytics-service`: computes recycling/general waste analytics and area-wise pickup counts using pickup service data.

## Frontend Screens

- Demo login with resident, collector, and admin roles.
- Resident scheduling form and missed pickup reporting.
- Admin route assignment and area planning dashboard.
- Collector queue and status update controls.
- Analytics dashboard for recycling vs general waste and missed pickup rate.

## Assumptions

- Authentication uses a simulated token because the assignment allows simple token-based login.
- Real SMS/email notifications are represented as in-app notifications.
- GPS tracking is out of scope; route planning is simulated through area and route assignment fields.
- Each service can run with local H2 by default or PostgreSQL through Docker Compose environment variables.

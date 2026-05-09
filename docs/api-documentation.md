# API Documentation

Base URL through API Gateway: `http://localhost:8080`

Swagger UI is also available per service:

- User Service: `http://localhost:8081/swagger-ui.html`
- Pickup Service: `http://localhost:8082/swagger-ui.html`
- Notification Service: `http://localhost:8083/swagger-ui.html`
- Analytics Service: `http://localhost:8084/swagger-ui.html`

## Authentication and Users

### POST `/api/users/signup`
Creates a resident, collector, or admin user.

```json
{
  "name": "Riya Sharma",
  "email": "riya@example.com",
  "password": "password",
  "area": "Green Park",
  "phone": "9876543210",
  "role": "RESIDENT"
}
```

### POST `/api/users/login`
Simulated token login for assignment demonstration.

```json
{
  "email": "resident@demo.com",
  "password": "password"
}
```

### GET `/api/users`
Lists users for admin review.

## Pickup Requests

### GET `/api/pickups`
Lists all pickup requests. Optional query filters: `residentId`, `area`, `status`, `date`.

### POST `/api/pickups`
Schedules a pickup.

```json
{
  "residentId": 1,
  "residentName": "Riya Sharma",
  "address": "House 24, Green Park",
  "area": "Green Park",
  "wasteType": "RECYCLABLE",
  "scheduledDate": "2026-05-12",
  "timeSlot": "08:00-10:00",
  "estimatedWeightKg": 4,
  "notes": "Keep separate from general waste"
}
```

### PUT `/api/pickups/{id}/assign`
Admin assigns a route and collector.

```json
{
  "assignedRoute": "Green Park Morning Route",
  "assignedCollector": "Amit Collector"
}
```

### PUT `/api/pickups/{id}/status`
Collector or resident updates status.

```json
{
  "status": "COLLECTED",
  "notes": "Collected at gate"
}
```

## Notifications

### GET `/api/notifications/user/{userId}`
Lists notifications for a user.

### POST `/api/notifications`
Creates an in-app notification.

```json
{
  "userId": 1,
  "title": "Pickup scheduled",
  "message": "Your recyclable waste pickup is scheduled."
}
```

## Analytics

### GET `/api/analytics/summary`
Returns totals for pickup count, missed pickups, recycling/general/organic counts, and estimated waste weight.

### GET `/api/analytics/area`
Returns area-wise pickup counts for route planning.

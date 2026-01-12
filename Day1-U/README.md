# Lead Management System

A simple backend system to manage leads (potential customers) for car dealerships.

## What Does This Do?

- Stores customer information (name, email, phone, vehicle interest)
- Tracks which car they're interested in
- Scores leads based on how likely they are to buy
- Sends notifications (email, SMS, push)
- Keeps data separate for each dealership (multi-tenant)

## How to Run

1. Make sure you have Java 17+ and Maven installed
2. Open terminal in this folder
3. Run:
```bash
mvn spring-boot:run
```
4. Open browser: http://localhost:8080

## How to Test

```bash
mvn test
```

All 115 tests should pass.

## Project Structure

```
src/main/java/com/tekion/leadmanagement/
├── domain/           → Core business logic (pure Java, no frameworks)
│   ├── entity/       → Lead entity
│   ├── valueobject/  → Email, Phone, VehicleInterest
│   ├── enums/        → LeadState, LeadSource, NotificationType
│   ├── service/      → Scoring engine, notification router
│   └── port/         → Interfaces for external systems
├── application/      → Use cases (LeadApplicationService)
└── infrastructure/   → Controllers, adapters, config
    ├── web/          → REST controllers and DTOs
    └── adapter/      → Repository, notification adapters
```

## Technologies Used

- Java 17
- Spring Boot 3.2
- Maven
- JUnit 5 (for testing)

## API Endpoints

| Method | URL | What it does |
|--------|-----|--------------|
| GET | `/api/dealers/{dealerId}/leads` | Get all leads for a dealer |
| POST | `/api/dealers/{dealerId}/leads` | Create a new lead |
| GET | `/api/dealers/{dealerId}/leads/{leadId}` | Get one lead |
| DELETE | `/api/dealers/{dealerId}/leads/{leadId}` | Delete a lead |
| PUT | `/api/dealers/{dealerId}/leads/{leadId}/state` | Change lead state |
| GET | `/api/dealers/{dealerId}/leads/{leadId}/score` | Score a lead |
| POST | `/api/dealers/{dealerId}/leads/{leadId}/notify` | Send notification |

## Lead States

A lead goes through these states:

```
NEW → CONTACTED → QUALIFIED → NEGOTIATION → WON
                      ↓              ↓
                    LOST          LOST
```

## Scoring System

Leads are scored 0-100 based on:
- Source quality (website leads score higher than cold calls)
- Vehicle age preference (older vehicles = more urgent buyer)
- Trade-in value
- Engagement level
- How recently they were contacted

## Architecture

This project follows **Hexagonal Architecture** (also called Ports & Adapters):

- **Domain Layer**: Pure business logic, no external dependencies
- **Application Layer**: Orchestrates use cases
- **Infrastructure Layer**: Handles web requests, databases, external services

The benefit? The core logic doesn't depend on Spring or any framework. You could swap Spring for something else without touching the domain code.


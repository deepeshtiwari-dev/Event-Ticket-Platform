# EventEase — Event & Ticket Booking Platform

A backend-first event management and ticket booking REST API built with Java and Spring Boot.

**Maintainer:** Deepesh Tiwari  
**Stack:** Java 21 · Spring Boot 4.0.1 · Spring Data JPA · Hibernate · MySQL · Redis · Jedis · Bucket4j · Spring Security · JWT · Maven

---

## About this repository

EventEase is my personal working adaptation of the Event Ticket Platform originally published by [Raghav893](https://github.com/Raghav893/EventTicketPlatform). I am using this codebase to build, configure, test, understand, and extend an event-ticketing backend.

The upstream project is credited below. This repository should not be read as a claim that the entire original codebase was written from scratch by me.

### Work completed in this adaptation

- Configured the application to connect to a Redis-compatible service through an environment-provided URL (tested with Upstash Redis).
- Corrected the JWT token expiry calculation to use a one-hour validity period.
- Moved the database password out of the tracked YAML configuration and into an environment variable.
- Set up the project locally with MySQL and Redis and manually exercised the registration, login, event creation, and ticket-type creation APIs using Postman.

Further implementation and learning notes will be added as the project is extended.

## Features in the current codebase

- **Role-based access:** ORGANIZER, ATTENDEE, and STAFF roles.
- **JWT authentication:** stateless authentication through /auth/login.
- **Event management:** organizers can create, view, update, and delete their own events.
- **Ticket categories:** organizers can add, update, and remove ticket types for events.
- **Ticket purchase:** attendees can purchase an available ticket type.
- **Ticket code:** a UUID is assigned to each purchased ticket.
- **Ticket validation:** staff can validate a ticket code; a ticket moves from UNUSED to VALIDATED.
- **Rate limiting:** Bucket4j uses a Jedis-backed Redis connection for distributed rate-limit storage.
- **Relational persistence:** Spring Data JPA/Hibernate stores users, events, ticket types, tickets, and validation records in MySQL.

> **Current behaviour:** newly created events are saved with DRAFT status by the service, even if a different status is supplied in the create request. An organizer can update an event status through the event update endpoint.

## Technology

| Area | Technology |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot 4.0.1, Spring Web MVC |
| Persistence | Spring Data JPA, Hibernate |
| Database | MySQL |
| Rate limiting store | Redis via Jedis and Bucket4j |
| Security | Spring Security, JWT (JJWT) |
| Build | Maven Wrapper |
| API testing | Postman collection included in the repository |

## Architecture

The project follows a layered Spring Boot structure:

- **Controller** — HTTP routes and request/response handling
- **Service** — application rules and business operations
- **Repo** — Spring Data repository interfaces
- **Entity** — JPA entities and enums
- **DTO** — request/response data transfer objects
- **Config** — Spring Security and Redis configuration
- **Filter** — JWT and request rate-limiting filters

Typical request flow:

Postman / API client → Filter chain → Controller → Service → Repository → MySQL

Redis is used by the rate-limiting component through the configured Jedis connection.

## Roles

| Role | Main responsibility |
|---|---|
| ORGANIZER | Creates events and manages ticket types for owned events |
| ATTENDEE | Purchases tickets and views their tickets |
| STAFF | Validates tickets at an event |

Use separate accounts when testing role-protected flows. For example, the ticket purchase endpoint requires an ATTENDEE token, not an ORGANIZER token.

## API quick reference

Base URL for local development: http://localhost:8080

All routes below are implemented in the current controllers. Protected routes require an Authorization header containing a Bearer JWT.

### Authentication

| Method | Endpoint | Access |
|---|---|---|
| POST | /auth/register | Public |
| POST | /auth/login | Public |

Example registration body:

    {
      "username": "attendee1",
      "password": "ChangeThisPassword",
      "role": "ATTENDEE"
    }

Supported role values: ORGANIZER, ATTENDEE, STAFF.

Example login body:

    {
      "username": "attendee1",
      "password": "ChangeThisPassword"
    }

The login response is a JWT string. Copy it into the Bearer Token field in Postman.

### Events

| Method | Endpoint | Access |
|---|---|---|
| POST | /events/create | ORGANIZER |
| GET | /events | Authenticated |
| GET | /events/{id} | Authenticated; returns published events |
| GET | /events/my-events | ORGANIZER |
| GET | /events/my-events/{status} | ORGANIZER |
| PUT | /events/{id} | Owning ORGANIZER |
| DELETE | /events/{id} | Owning ORGANIZER |

Example create-event body:

    {
      "title": "EventEase Tech Fest",
      "description": "An annual technology gathering",
      "location": "Delhi",
      "dateTime": "2027-01-15T09:00:00",
      "status": "PUBLISHED"
    }

The current service assigns DRAFT during event creation. Use the update endpoint to change the status after creation.

### Ticket types and purchase

| Method | Endpoint | Access |
|---|---|---|
| POST | /events/{eventId}/ticket-types | Owning ORGANIZER |
| PUT | /events/{eventId}/ticket-types/{ticketTypeId} | Owning ORGANIZER |
| DELETE | /events/{eventId}/ticket-types/{ticketTypeId} | Owning ORGANIZER |
| POST | /events/{eventId}/ticket-types/{ticketTypeId}/purchase | ATTENDEE |
| GET | /my-tickets | ATTENDEE |

Example ticket-type body:

    {
      "name": "General Admission",
      "ticketQuantity": 100
    }

The purchase route takes its event and ticket-type IDs from the URL and does not declare a request body in the controller.

### Ticket validation and lookup

| Method | Endpoint | Access |
|---|---|---|
| POST | /tickets/{ticketCode}/validate | STAFF |
| GET | /ticket/{ticketCode} | Staff, owning organizer, or ticket owner |
| GET | /events/{eventId}/validated-tickets | Owning ORGANIZER |

The ticketCode is the UUID returned when a ticket is purchased. The validation controller changes an UNUSED ticket to VALIDATED and records the staff member and validation time.

## Run locally (Windows)

### Prerequisites

- JDK 21 recommended
- MySQL running locally
- A Redis-compatible endpoint (the current configuration supports a Redis URL; Upstash with TLS was used during local setup)
- Internet access on the first Maven build to download dependencies

### 1. Create the database

In MySQL Workbench or the MySQL client, run:

    CREATE DATABASE event_ticket_management;

### 2. Set environment variables

Open a CMD terminal in the project folder. Set these variables in the same terminal session that will start Spring Boot:

    set "DB_URL=jdbc:mysql://localhost:3306/event_ticket_management?allowPublicKeyRetrieval=true&useSSL=false"
    set "DB_USERNAME=root"
    set "DB_PASSWORD=YOUR_NEW_MYSQL_PASSWORD"
    set "UPSTASH_REDIS_URL=rediss://default:YOUR_UPSTASH_TOKEN@YOUR_UPSTASH_HOST:6379"

Replace the placeholders locally. Do not paste passwords, Redis tokens, or JWTs into source files, screenshots, issues, or commits.

UPSTASH_REDIS_URL must be a Redis connection URL supplied by your Redis provider. For local Redis, use the appropriate local Redis URL instead.

### 3. Build and run

    .\mvnw.cmd clean package -DskipTests
    .\mvnw.cmd spring-boot:run

Keep that terminal open while testing. A successful startup includes a log similar to:

    Started EventTicketPlatformApplication

The API is then available at http://localhost:8080.

### 4. Test with Postman

Import the Postman collection file included at the repository root. A useful role-aware test order is:

1. Register an organizer, an attendee, and a staff account.
2. Log in as organizer and copy the JWT.
3. Create an event and a ticket type.
4. Log in as attendee and purchase a ticket.
5. Log in as staff and validate the returned ticket UUID.
6. Log in as organizer to review validated tickets for the owned event.

The registration, login, event creation, and ticket-type creation requests have been manually exercised during this adaptation. Complete the attendee-purchase and staff-validation flows with their respective role accounts.

## Configuration and security notes

- Database credentials are read from DB_URL, DB_USERNAME, and DB_PASSWORD.
- Redis credentials are read from UPSTASH_REDIS_URL.
- Do not commit local .env files or real credentials.
- The current JWT service generates its signing key when the application starts. Tokens issued before an application restart will no longer validate after that restart; log in again.
- The current registration controller returns the user entity. Review the response DTO so password hashes are not included in API responses before treating this as production-ready.
- ddl-auto: update is intended for development, not as a production database migration strategy.

## Current limitations / next improvements

- No frontend is included; the application is currently backend/API focused.
- No real payment gateway is integrated.
- Ticket UUID validation is implemented, but a production QR image/scanner client is outside the current backend scope.
- Add automated integration tests for role access, overselling under concurrent requests, ticket validation, and error cases.
- Use a stable externally configured JWT signing secret and a dedicated response DTO for registration before production deployment.

## Upstream acknowledgement

The starting codebase and original project structure are based on **[Raghav893/EventTicketPlatform](https://github.com/Raghav893/EventTicketPlatform)**. Credit for the upstream implementation belongs to its original author. This repository documents my personal configuration, testing, learning, and future changes on top of that starting point.

No LICENSE file was present in the upstream repository when checked. This adaptation does not add a new license or claim additional reuse rights; confirm permission from the original author before redistributing upstream-derived code.

---

*Maintained by Deepesh Tiwari — personal learning and portfolio adaptation.*

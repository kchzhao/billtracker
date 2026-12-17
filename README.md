# Bill Tracker

![CI](https://github.com/kchzhao/billtracker/actions/workflows/ci.yml/badge.svg)

## Live demo

**https://billtracker-q5zj.onrender.com**

This demo runs on a free plan, so it sleeps after 15 minutes without visitors and the first visit after that can take a minute or more to wake up. It's a demo: please use sample data, not real financial information.

API documentation: https://billtracker-q5zj.onrender.com/swagger-ui.html

<p>
  <img src="docs/bills.png" alt="Bills list" width="280">
  <img src="docs/add-bill.png" alt="Add a bill" width="280">
</p>

A mobile-friendly web app and REST API for tracking recurring bills. Add a bill once, mark it paid, and it moves itself to the next due date, with a full payment history.

## Features

- Register and log in (passwords hashed with BCrypt, login via signed JWT tokens)
- Every user sees only their own bills
- Repeat schedules: weekly, monthly, every 3 months, yearly, or one time
- Month-end handling: a bill due on the 31st goes Jan 31, Feb 28, Mar 31 (it does not drift to the 28th)
- "Paid" records a payment and moves the bill to its next due date
- Status labels: overdue, due today, due soon (within 7 days), upcoming
- Mobile-first interface with dark mode, which can be added to a phone's Home Screen

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 (Web, Data JPA, Validation, Security) |
| Auth | Spring Security as an OAuth2 resource server, JWT (HS256), BCrypt |
| Database | PostgreSQL 16, schema managed with Flyway migrations |
| Tests | JUnit 5, Testcontainers (a real PostgreSQL in Docker) |
| Tooling | Maven, Docker Compose, GitHub Actions |
| Frontend | Plain HTML, CSS and JavaScript, served by the Spring Boot app |

## Run it locally

You need JDK 21 and Docker.

```bash
docker compose up -d        # starts PostgreSQL
./mvnw spring-boot:run      # starts the app
```

Open http://localhost:8080, register an account, and add a bill.

API documentation (Swagger UI): http://localhost:8080/swagger-ui.html

The login-token secret has a development default in `application.properties`. For anything beyond local use, set your own with the `JWT_SECRET` environment variable (at least 32 characters).

## Run the tests

```bash
./mvnw clean verify
```

Docker must be running: the integration tests start a throwaway PostgreSQL with Testcontainers. There are 21 tests: unit tests for the date and status logic, and integration tests for bills, ownership rules, registration and login.

## API

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | no | Create an account |
| POST | `/api/auth/login` | no | Log in and receive a token |
| GET | `/api/bills` | yes | List your active bills, soonest first |
| POST | `/api/bills` | yes | Create a bill |
| GET | `/api/bills/{id}` | yes | Get one bill |
| PUT | `/api/bills/{id}` | yes | Update a bill |
| DELETE | `/api/bills/{id}` | yes | Delete a bill and its payments |
| POST | `/api/bills/{id}/pay` | yes | Record a payment and advance the due date |
| GET | `/api/bills/{id}/payments` | yes | Payment history |

Authenticated requests send `Authorization: Bearer <token>`.

## Design decisions

- **Layers:** controller (HTTP), service (business rules, transactions), repository (database). Controllers never touch the database.
- **Money** is `BigDecimal` in Java and `NUMERIC(12,2)` in PostgreSQL, never `double`.
- **Month-end dates:** each bill remembers its original day of month (`anchorDay`), so short months don't permanently change the due day. This logic lives in a plain class (`Schedule`) with its own unit tests.
- **Other users' bills return 404, not 403**, so nobody can discover which bill ids exist.
- **DTOs:** the API never exposes JPA entities, so database changes don't break clients.
- **Testable time:** services use an injected `Clock` instead of calling `LocalDate.now()` directly.
- **Flyway owns the schema.** Hibernate only validates (`ddl-auto=validate`), so a mismatch fails at startup instead of corrupting data.
- **Real database in tests:** Testcontainers runs integration tests against PostgreSQL, the same database as production.

## Roadmap

- [x] Bills, schedules, payment history
- [x] Accounts, JWT login, per-user data
- [x] Mobile-friendly web interface
- [x] Continuous integration with GitHub Actions
- [x] API documentation (OpenAPI / Swagger)
- [x] Docker image and online deployment over HTTPS
- [ ] Email reminders before due dates
- [ ] Income tracking and a "safe to spend" number
# Bill Tracker

![CI](https://github.com/kchzhao/billtracker/actions/workflows/ci.yml/badge.svg)

## Live demo

**https://billtracker-q5zj.onrender.com**

API documentation: https://billtracker-q5zj.onrender.com/swagger-ui.html

This demo runs on a free plan, so it sleeps after 15 minutes without visitors and the first visit after that can take a minute or more to wake up. It's a demo: please use sample data, not real financial information.

<p>
  <img src="docs/bills.png" alt="Bills list with the safe-to-spend card" width="280">
  <img src="docs/add-bill.png" alt="Add a bill" width="280">
</p>

A mobile-friendly web app and REST API for tracking recurring bills. Add a bill once, mark it paid, and it moves itself to the next due date. Add your pay schedule and balance, and the app shows how much is safe to spend until your next payday.

## Features

- Register and log in (passwords hashed with BCrypt, login with signed JWT tokens)
- Every user sees only their own data
- Bills with repeat schedules: weekly, every 2 weeks, monthly, every 3 months, yearly, or one time
- Month-end handling: a bill due on the 31st goes Jan 31, Feb 28, Mar 31 (it does not drift to the 28th)
- "Paid" records a payment, moves the bill to its next due date, and takes the amount out of your balance
- Status labels: overdue, due today, due soon (within 7 days), upcoming
- Pay schedules (weekly, every 2 weeks, monthly) and a balance you update by hand
- **Safe to spend until payday**: your balance minus the bills due before your next paycheck
- Mobile-first interface with dark mode, which can be added to a phone's Home Screen

### How "safe to spend" works

| Rule | Why |
|---|---|
| Bills due **before** the next payday are subtracted from your balance | That money is already spoken for |
| A bill due **on** payday is not counted | The paycheck arrives that day |
| Overdue bills are counted | They still have to be paid |
| A repeating bill counts every time it falls before payday | A weekly bill can count several times |
| If today is payday, the following payday is used | The paycheck is assumed to be in the balance already (the cautious choice) |

The calculation is plain Java with no framework (`SafeToSpend`), so each rule has its own unit test.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4 (Web, Data JPA, Validation, Security) |
| Auth | Spring Security as an OAuth2 resource server, JWT (HS256), BCrypt |
| Database | PostgreSQL 16, schema managed with Flyway migrations |
| API docs | OpenAPI / Swagger UI (springdoc) |
| Tests | JUnit 5, Testcontainers (a real PostgreSQL in Docker) |
| Tooling | Maven, Docker, GitHub Actions |
| Hosting | Render (free web service) and Neon (free PostgreSQL) |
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

Docker must be running: the integration tests start a throwaway PostgreSQL with Testcontainers. There are 37 tests: unit tests for the date, status and safe-to-spend logic, and integration tests for bills, ownership rules, income, registration and login. They also run on every push in GitHub Actions.

## API

Authenticated requests send `Authorization: Bearer <token>`. The full, interactive list is in Swagger UI.

| Method | Path | Auth | Description |
|---|---|---|---|
| POST | `/api/auth/register` | no | Create an account |
| POST | `/api/auth/login` | no | Log in and receive a token |
| GET | `/api/bills` | yes | List your active bills, soonest first |
| POST | `/api/bills` | yes | Create a bill |
| GET | `/api/bills/{id}` | yes | Get one bill |
| PUT | `/api/bills/{id}` | yes | Update a bill |
| DELETE | `/api/bills/{id}` | yes | Delete a bill and its payments |
| POST | `/api/bills/{id}/pay` | yes | Record a payment, lower the balance, advance the due date |
| GET | `/api/bills/{id}/payments` | yes | Payment history |
| GET | `/api/incomes` | yes | List your pay schedules |
| POST | `/api/incomes` | yes | Add a pay schedule |
| DELETE | `/api/incomes/{id}` | yes | Delete a pay schedule |
| PUT | `/api/balance` | yes | Set the money you have available now |
| GET | `/api/summary` | yes | Balance, next payday, and safe to spend |

## Design decisions

- **Layers:** controller (HTTP), service (business rules, transactions), repository (database). Controllers never touch the database.
- **Money** is `BigDecimal` in Java and `NUMERIC(12,2)` in PostgreSQL, never `double`. The page adds up amounts in whole cents.
- **Month-end dates:** each schedule remembers its original day of month (`anchorDay`), so short months don't permanently change the due day. This logic lives in a plain class (`Schedule`) with its own unit tests.
- **Other users' data returns 404, not 403**, so nobody can discover which ids exist.
- **DTOs:** the API never exposes JPA entities, so database changes don't break clients.
- **Testable time:** services use an injected `Clock` instead of calling `LocalDate.now()` directly.
- **Flyway owns the schema.** Hibernate only validates (`ddl-auto=validate`), so a mismatch fails at startup instead of corrupting data.
- **Real database in tests:** Testcontainers runs integration tests against PostgreSQL, the same database as production.
- **Safe defaults for secrets:** the `prod` profile has no default for `JWT_SECRET`, so the app refuses to start online with the public development secret.
- **No framework in the core rules:** date schedules and the safe-to-spend calculation are plain Java, which keeps them fast to test.

## Deployment

The app is packaged as a Docker image (multi-stage `Dockerfile`) and deployed to Render as a free web service, with a free Neon PostgreSQL database. Render redeploys automatically on every push to `main`. The online version is configured only through environment variables: `SPRING_PROFILES_ACTIVE=prod`, `JWT_SECRET`, and `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD`. No secret is stored in the repository.

## Known limitations

- **Free hosting:** the demo sleeps when idle, so the first request after a pause is slow.
- **Balance is entered by hand.** There is no bank connection. Marking a bill as paid lowers the balance, and it can be corrected at any time.
- **No email verification or password reset.** Anyone can register with any address, and a forgotten password cannot be recovered.
- **Token storage:** the login token is kept in the browser's `localStorage`, which is simple but readable by any script on the page. The page never inserts user text as HTML to avoid that risk. An httpOnly cookie would be the stricter option.
- **No login rate limiting.**
- **One currency** (USD), set in a constant in the frontend.
- **No bill editing screen yet.** The API supports it (`PUT /api/bills/{id}`), the interface does not.

## Ideas for later

- Email reminders before bills are due
- Email verification and password reset
- A payment history screen and a "received" button that adds a paycheck to the balance
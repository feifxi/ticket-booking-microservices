# Ticket booking microservices

A ticket booking platform that starts as a modular monolith and is split into microservices step by step.
The current work is described in [docs/stage-1.md](docs/stage-1.md).

## Run it

You need Java 25 and a running Docker.

| Command | What it does |
|---|---|
| `./mvnw test` | Unit and module boundary tests, without Docker |
| `./mvnw verify` | Everything, including integration tests against a real PostgreSQL |
| `./mvnw spring-boot:run` | Starts the app on port 8080, and its database through `compose.yaml` |

## Structure

```
com.ticketing
├── catalog         Public API of the Catalog module (the only part Booking may use)
│   ├── domain        Entities, business rules, repositories
│   ├── application   Use cases and transactions
│   └── web           HTTP
└── booking         Same layout
```

`ModularityTests` fails the build if a module uses another module's internals. It also writes module diagrams
to `target/spring-modulith-docs`.

## API

| Request | Result |
|---|---|
| `POST /api/events` | Schedule an event with its seats |
| `GET /api/events` | Upcoming events |
| `GET /api/events/{id}` | One event |
| `GET /api/events/{id}/seats` | Its seats and prices |
| `POST /api/bookings` | Hold seats for 10 minutes |
| `GET /api/bookings/{id}` | One booking |
| `POST /api/bookings/{id}/confirm` | Confirm a hold (replaced by a payment in stage 2) |

The booking requests return an error until you complete the tasks in stage 1.

## Jenkins

Jenkins builds your **committed** branches from this folder, so commit at least once first.

1. Copy `infra/jenkins/.env.example` to `infra/jenkins/.env` and set a password.
2. Run `docker compose -f infra/jenkins/compose.yaml up -d --build`.
3. Open http://localhost:8090 and sign in as `admin`. New commits are picked up about once a minute.

Stop it with `docker compose -f infra/jenkins/compose.yaml stop` to free memory.

This setup is for your own machine only: it has access to your Docker engine.

## Decisions

Important choices are recorded in [docs/adr](docs/adr).

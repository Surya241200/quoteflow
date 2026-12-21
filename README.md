# QuoteFlow

A quote & inquiry workflow application — create quotes with line items, move them
through an approval lifecycle, and publish status-change events for downstream
services.

This is a personal portfolio project by **Surya Palanisamy**, a Java Full Stack
Developer with 5 years of experience. It is original code written to demonstrate
the stack I work with professionally: Java 21, Spring Boot, React + TypeScript,
PostgreSQL, and Kafka. It is not affiliated with, and contains no code from, any
employer.

## What it does

- Create a quote for a customer with multiple line items (description, quantity, unit price)
- Totals are always calculated **server-side** — the client never sets the price of record
- Quotes move through a guarded workflow; illegal transitions are rejected:

```text
DRAFT ──► SENT ──► APPROVED
  │         ├────► REJECTED
  │         └────► EXPIRED
  └──────────────► EXPIRED
```

- Every status change publishes a `QuoteStatusChanged` event (Kafka when the
  `kafka` profile is active, structured logging otherwise)
- Errors follow [RFC 9457 problem details](https://www.rfc-editor.org/rfc/rfc9457)
  (`application/problem+json`) with field-level validation messages

## Architecture

```mermaid
flowchart LR
    subgraph Client
        FE["React + TypeScript<br/>(Vite)"]
    end
    subgraph Backend["Spring Boot 3 (Java 21)"]
        API["REST API<br/>/api/quotes"]
        SVC["QuoteService<br/>workflow rules"]
        DOM["Domain model<br/>Quote / QuoteItem"]
        PUB["QuoteEventPublisher<br/>(port)"]
        API --> SVC --> DOM
        SVC --> PUB
    end
    DB[("PostgreSQL<br/>(H2 in dev)")]
    KAFKA[["Kafka topic<br/>quote-status-changed"]]
    DOWN["Downstream services<br/>notifications · reporting · CRM"]

    FE -- "JSON / REST" --> API
    DOM -- "JPA" --> DB
    PUB -- "kafka profile" --> KAFKA --> DOWN
```

## Tech stack

| Layer    | Technology                                             |
|----------|--------------------------------------------------------|
| Backend  | Java 21, Spring Boot 3.3, Spring Data JPA, Bean Validation |
| Database | PostgreSQL (prod profile), H2 (zero-setup dev profile) |
| Events   | Apache Kafka via Spring Kafka (opt-in profile)         |
| Frontend | React 18, TypeScript, Vite — plain CSS, no UI framework |
| Tests    | JUnit 5, Mockito, MockMvc                              |
| Infra    | Docker Compose for PostgreSQL + Kafka                  |

## Running it

### Backend only (fastest — H2, no Docker needed)

Requires JDK 21 and Maven.

```bash
cd backend
mvn spring-boot:run
# API on http://localhost:8080  ·  H2 console at /h2-console
```

### Frontend

Requires Node 18+.

```bash
cd frontend
npm install
npm run dev
# UI on http://localhost:5173
```

The frontend talks to `http://localhost:8080` by default; override with
`VITE_API_URL` (see `frontend/.env.example`).

### Full stack (PostgreSQL + Kafka)

```bash
docker compose up -d
cd backend
mvn spring-boot:run -Dspring-boot.run.profiles=prod,kafka
```

### Tests

```bash
cd backend
mvn test
```

## API

| Method | Endpoint                    | Description                                  |
|--------|-----------------------------|----------------------------------------------|
| POST   | `/api/quotes`               | Create a draft quote with line items         |
| GET    | `/api/quotes`               | List quotes (newest first)                   |
| GET    | `/api/quotes?status=SENT`   | List quotes filtered by status               |
| GET    | `/api/quotes/{id}`          | Get one quote                                |
| PATCH  | `/api/quotes/{id}/status`   | Move a quote through the workflow            |

Example:

```bash
curl -X POST http://localhost:8080/api/quotes \
  -H 'Content-Type: application/json' \
  -d '{
        "customerName": "Acme Traders",
        "customerEmail": "buyer@acme.example",
        "items": [
          { "description": "Steel brackets", "quantity": 10, "unitPrice": 250.00 },
          { "description": "Installation", "quantity": 1, "unitPrice": 4999.50 }
        ]
      }'

curl -X PATCH http://localhost:8080/api/quotes/1/status \
  -H 'Content-Type: application/json' \
  -d '{ "status": "SENT" }'
```

An illegal move (e.g. `DRAFT -> APPROVED`) returns `409 Conflict` as problem
details, including the transitions that *are* allowed.

## Design decisions & trade-offs

- **Workflow rules live in the domain, not the controller.** `QuoteStatus`
  knows its allowed transitions and `Quote.transitionTo()` enforces them, so
  no entry point can bypass the lifecycle.
- **Money is `BigDecimal`, totals are server-side.** Line totals round to 2dp
  (HALF_UP); the API ignores any client-supplied total.
- **Events behind a port.** `QuoteEventPublisher` is an interface; the default
  profile logs events so the app runs anywhere, and the `kafka` profile swaps
  in real publishing (keyed by quote ID for per-quote ordering) with zero
  service-layer changes.
- **DTOs at the boundary.** JPA entities never leave the backend; request
  records carry Bean Validation, responses are explicit shapes.
- **Optimistic locking** (`@Version`) on quotes, so concurrent edits fail loudly
  instead of silently overwriting.
- **Problem details for every error** — one consistent shape for validation,
  not-found, and workflow conflicts.
- **Plain CSS on the frontend.** Deliberately no UI framework: the point is to
  show component/state design, not library configuration.
- **Schema via Hibernate `ddl-auto: update`** for demo convenience. A real
  deployment would use Flyway/Liquibase migrations with `validate` (see roadmap).

## Roadmap

Planned next steps, roughly in order — see [docs/roadmap.md](docs/roadmap.md)
for the issue-style breakdown:

- [ ] Authentication & authorization (Spring Security + JWT, role-based transitions)
- [ ] Pagination & sorting on the quote list
- [ ] Edit draft quotes (update line items before sending)
- [ ] Flyway migrations, `ddl-auto: validate` in prod
- [ ] Integration tests with Testcontainers (PostgreSQL + Kafka)
- [ ] GitHub Actions CI (backend tests + frontend build)
- [ ] Quote expiry job (auto-expire stale SENT quotes) + consumer example
- [ ] OpenAPI/Swagger documentation
- [ ] Frontend tests (Vitest + React Testing Library)

## License

[MIT](LICENSE) © Surya Palanisamy

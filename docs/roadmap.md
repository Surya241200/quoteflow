# Roadmap / next issues

Small, shippable steps — each one is a good standalone commit or PR.

## Backend
1. **AuthN/AuthZ** — Spring Security + JWT; roles: `SALES` (create/send),
   `APPROVER` (approve/reject), `ADMIN`. Reject transitions the caller's role
   cannot perform with a problem-details 403.
2. **Pagination & sorting** — `Pageable` on `GET /api/quotes`, return page
   metadata; keep status filter composable.
3. **Edit drafts** — `PUT /api/quotes/{id}` allowed only in `DRAFT`, with
   optimistic-lock version check surfaced as 409.
4. **Flyway migrations** — baseline schema from entities, switch prod to
   `ddl-auto: validate`.
5. **Expiry job** — scheduled task expiring `SENT` quotes older than N days,
   publishing the same status-changed event.
6. **Kafka consumer example** — small notification listener module with
   idempotent handling and a dead-letter topic.
7. **Testcontainers integration tests** — repository + full API flow against
   real PostgreSQL; Kafka publishing test with an embedded/container broker.
8. **OpenAPI** — springdoc-openapi, annotate endpoints and problem responses.

## Frontend
9. **Edit draft UI** — reuse the create form for DRAFT quotes.
10. **Pagination controls + search** by customer name.
11. **Vitest + React Testing Library** — form total calculation, transition
    buttons per status, error banner rendering.
12. **Quote PDF/print view** — printable quote document from the detail view.

## Platform
13. **GitHub Actions CI** — `mvn test` + `npm run build` on push/PR, badge in README.
14. **Dockerfiles** — multi-stage builds for backend and frontend; add both to
    docker-compose for a one-command full stack.
15. **Seed data profile** — a few sample quotes for demo/screenshots.

# Warehouse Inventory Reservation System

Challenge 1 solution — a working Spring Boot 3 service that lets multiple clients
reserve warehouse inventory concurrently without ever overselling.

---

## 1. Which challenge & why

**Challenge 1 — Warehouse Inventory Reservation System.**

It is the more interesting *systems* problem of the two: correctness under
concurrent load is a hard requirement, not a nice-to-have. Demonstrating
pessimistic locking, deterministic lock ordering, transactional rollback and
a real concurrency integration test (two simultaneous requests, exactly one
must win) showcases skills that matter in production: race-condition
reasoning, database-level isolation, and end-to-end test design.

---

## 2. Architecture overview

The code follows a **Hexagonal / Clean Architecture** layout with clear DDD
flavouring. Dependencies point inward only — the domain knows nothing about
Spring, JPA, or HTTP.

```
com.sotatek.warehouse
├── domain/                  ← pure Java, no framework
│   ├── model/               Reservation, Inventory, ReservationItem, ReservationStatus
│   ├── state/               State Pattern (Pending/Confirmed/Cancelled)
│   ├── factory/             ReservationFactory (Factory Pattern)
│   └── exception/           DomainException + subclasses
│
├── application/             ← use-case orchestration
│   ├── port/out/            InventoryRepositoryPort, ReservationRepositoryPort
│   └── service/             ReservationService, InventoryService
│
├── infrastructure/          ← adapters
│   └── persistence/
│       ├── entity/          JPA entities
│       ├── repository/      Spring Data JPA repos
│       └── adapter/         port → JPA bridges
│
├── interfaces/rest/         ← HTTP delivery layer
│   ├── ReservationController, InventoryController
│   ├── dto/                 request / response / envelope
│   └── GlobalExceptionHandler
│
└── config/                  DomainConfig (clock, factory)
```

**Why this shape**

- The **domain** is framework-free, so business rules can be unit-tested with
  plain Mockito and no Spring context.
- **Ports & adapters** make persistence swappable: the service depends on
  `InventoryRepositoryPort`, not on `JpaInventoryRepository`.
- HTTP, DB and business rules each live behind an explicit boundary — the
  textbook Clean Architecture promise.

---

## 3. Design patterns used (with code locations)

| Pattern | Where | Why |
|---|---|---|
| **State Pattern** | [src/main/java/com/sotatek/warehouse/domain/state/](src/main/java/com/sotatek/warehouse/domain/state/) — `ReservationState`, `PendingState`, `ConfirmedState`, `CancelledState`, `ReservationStateRegistry` | The lifecycle `PENDING → CONFIRMED / CANCELLED` and the rule that `CONFIRMED` is terminal are encoded as polymorphic state objects. `Reservation.confirm()` and `Reservation.cancel()` delegate to the current state. Adding a new state (e.g. `EXPIRED`) means adding one class, not editing a `switch`. |
| **Factory Pattern** | [src/main/java/com/sotatek/warehouse/domain/factory/ReservationFactory.java](src/main/java/com/sotatek/warehouse/domain/factory/ReservationFactory.java) | Centralises creation of the `Reservation` aggregate: id generation, timestamping (via injected `Clock`), initial status, and merging of duplicate SKUs in the same request. Callers never invoke `new Reservation(...)` directly. |

Supporting structural patterns worth noting:

- **Hexagonal / Ports & Adapters** — `application/port/out/*` interfaces with
  `infrastructure/persistence/adapter/*` implementations.
- **Repository Pattern** — `InventoryRepositoryPort`, `ReservationRepositoryPort`.

---

## 4. SOLID principles

- **S — Single Responsibility.** `ReservationService` orchestrates use cases;
  `ReservationFactory` builds aggregates; each `*State` class encodes the
  rules of exactly one status; `GlobalExceptionHandler` maps exceptions to
  HTTP. No class does two jobs.
- **O — Open/Closed.** Lifecycle is extended by adding a new `ReservationState`
  implementation; the registry is the only edit point. Existing state
  classes stay untouched.
- **L — Liskov Substitution.** Every `ReservationState` implementation honours
  the same contract: return the new status or throw
  `InvalidStateTransitionException`. `Reservation` works with any of them.
- **I — Interface Segregation.** Outbound ports are tiny and use-case shaped:
  `InventoryRepositoryPort` exposes only `findBySku`, `lockBySkus`, `save` —
  not a fat "generic repository".
- **D — Dependency Inversion.** `ReservationService` depends on the
  `*Port` interfaces in `application/port/out`; the JPA adapters depend on
  those same interfaces. The domain points outward to nothing.

---

## 5. Database design decisions

Schema lives in `src/main/resources/db/changelog/changes/*.sql` (SQL changesets,
as required).

- **`products` keyed by `sku`** — SKU is a stable natural key already used by
  clients, so a surrogate id would only add joins.
- **`inventory` is a *separate* table keyed by SKU**, with three columns:
  `total_stock`, `available_stock`, `reserved_stock`, plus a
  CHECK constraint `total_stock = available_stock + reserved_stock`. This
  makes the invariant a database-level guarantee, not just code discipline.
- **`reservations.id` is a UUID** so clients (and other services) can generate
  ids without a round-trip; UUIDs are also safer to expose in URLs than
  sequential ints.
- **`reservation_items` has `UNIQUE(reservation_id, sku)`**, matching the
  Factory’s SKU-merging behaviour and preventing duplicate lines per
  reservation.
- **`@Version` column on `inventory`** as a belt-and-braces guard against
  lost updates even if pessimistic locking is ever relaxed.
- Indexes on `reservations(order_id)`, `reservations(status)`,
  `reservation_items(sku)` cover the obvious lookup paths.
- All migrations are **forward-only** Liquibase SQL changesets — easy for an
  ops team to diff and audit.

---

## 6. How to run the system

```bash
docker compose up --build
```

That single command builds the image, starts PostgreSQL, waits for it to be
healthy, applies Liquibase migrations, seeds three demo SKUs (`A100`, `B200`,
`C300`) and exposes the API on `http://localhost:8080`.

Smoke test:

```bash
# check stock
curl http://localhost:8080/api/v1/inventory/A100

# reserve
curl -X POST http://localhost:8080/api/v1/reservations \
  -H 'Content-Type: application/json' \
  -d '{"orderId":"ORD-1001","items":[{"sku":"A100","quantity":5}]}'

# confirm / cancel using the returned id
curl -X POST http://localhost:8080/api/v1/reservations/<id>/confirm
curl -X POST http://localhost:8080/api/v1/reservations/<id>/cancel
```

All responses use the required envelope `{ "data": ..., "error": ... }`.

---

## 7. How to run the tests

```bash
# Unit tests only (no Docker required)
mvn -q test

# Everything — unit + Testcontainers integration tests
mvn -q verify
```

Integration tests require a working Docker daemon (Testcontainers spins up a
real Postgres). The key test
[ReservationConcurrencyIT](src/test/java/com/sotatek/warehouse/integration/ReservationConcurrencyIT.java)
fires two simultaneous requests for 70 units against a 100-unit stock and
asserts that exactly one succeeds.

Service-layer unit tests
([ReservationServiceTest](src/test/java/com/sotatek/warehouse/application/service/ReservationServiceTest.java))
mock the ports and never load a Spring context — fast feedback, true unit
isolation.

---

## 8. Trade-offs & what I would improve with more time

- **Pessimistic over optimistic locking.** I chose `SELECT … FOR UPDATE` with
  deterministic SKU ordering. It guarantees no oversell with zero retry
  logic and matches the assignment’s “must not both succeed if stock is
  insufficient” wording. The cost is reduced throughput on hot SKUs. With
  more time I’d add a hybrid: optimistic `@Version` fast path with a fallback
  to pessimistic lock after the first conflict.
- **No reservation expiry.** A real warehouse would auto-cancel `PENDING`
  reservations after, say, 15 minutes. I’d add a scheduled job +
  `expires_at` column.
- **No idempotency keys.** Reposting the same `orderId` would create a second
  reservation. I’d add a `UNIQUE(order_id)` constraint plus an idempotency
  header.
- **Single-row inventory.** Adequate for the brief, but a real system would
  split per-warehouse rows (`sku`, `warehouse_id`) and an event log for
  audit.
- **Observability.** I’d add Micrometer metrics for reservation
  success/reject counts and lock wait times, plus structured request logging.
- **OpenAPI doc.** I’d add `springdoc-openapi` for a live Swagger UI.

---

## 9. What breaks at scale & how to fix it

| Bottleneck | Why it breaks | Fix |
|---|---|---|
| **Row-level lock on hot SKUs** | A single popular SKU serialises every reservation through one Postgres row → tail latency spikes during flash sales. | Shard the SKU into N "buckets" (one row per `sku × bucket`); reserve from a random bucket and rebalance asynchronously. For extreme cases, move the available counter into Redis with a Lua-script CAS and reconcile with Postgres. |
| **Single Postgres primary** | Every reservation is a write; one node = vertical scaling ceiling. | Read replicas for `GET` endpoints; partition by warehouse; introduce a write-through cache for read-mostly product/inventory lookups. |
| **Long-running transactions hold locks** | Slow downstream calls inside `@Transactional` keep `FOR UPDATE` locks open and block everyone else. | Keep transactions short — never call external services inside them. Use the outbox pattern for any post-reservation side effects (email, event publishing). |
| **No backpressure** | Tomcat thread pool gets exhausted under burst load; clients see 503s and retry, amplifying the storm. | Add a bulkhead in front of the reservation endpoint (Resilience4j semaphore), rate limit per client, and surface a 429 with retry-after instead of 503. |
| **Stateful single-instance assumptions** | The current service is stateless (good), but timer-based features (expiry, scheduled cancels) would race if naively duplicated across pods. | Use ShedLock or a leader-election library so scheduled jobs run on exactly one node. |
| **Hot-shard deadlocks if lock order is dropped** | If a future change loads SKUs in request order instead of sorted order, two requests touching the same set in opposite orders will deadlock. | The current `JpaInventoryRepository.lockBySkus` uses `ORDER BY sku ASC`. Keep that — and pin it with an integration test that fires reversed-SKU requests. |
| **Database connection saturation** | Pessimistic locks hold connections; at high QPS the Hikari pool empties. | Tune pool size to (cores × 2 + spindle count), add PgBouncer in transaction-pooling mode, and move read traffic off the primary. |
| **Audit/event loss** | Today, a reservation creation is invisible to other systems. | Implement the **transactional outbox** pattern — write an `outbox_events` row in the same transaction, ship to Kafka via Debezium. |

# Stock Sync Service

A Spring Boot microservice that periodically synchronizes product stock levels
from two vendors, persists them, detects when a product goes out of stock,
and exposes the current stock via a REST endpoint.

## Requirements

- Java 17+
- Maven 3.9+ (or use the included Dockerfile — no local Maven needed)

## Running locally

```bash
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:stocksync`, user `sa`, empty password)
- `GET /products`: current stock for all products

On startup the app seeds a sample CSV at `C:\tmp\vendor-b\stock.csv` (if one
doesn't already exist) and runs one sync cycle immediately, so `/products`
returns data right away instead of waiting for the first scheduled run.

## Running with Docker

```bash
docker build -t stock-sync-service .
docker run -p 8080:8080 stock-sync-service
```

## How Vendor A and Vendor B are simulated

- **Vendor A (REST API):** `VendorAMockController` exposes
  `GET /vendor-a-mock/products`, returning a fixed JSON payload matching the
  shape from the challenge FAQ. `VendorAClient` calls this over HTTP using
  Spring's `RestClient`, exactly as it would call a real vendor — only the
  `stock-sync.vendor-a.base-url` property would need to change to point at a
  real endpoint.
- **Vendor B (CSV drop):** `VendorBCsvReader` reads a CSV file from
  `stock-sync.vendor-b.csv-path` (default `/tmp/vendor-b/stock.csv`), parsed
  with Apache Commons CSV. This simulates an FTP/SFTP drop landing a file on
  disk on a schedule, which is a common integration pattern for vendors
  without an API.

Both are implemented behind a common `VendorClient` interface so
`StockSyncService` doesn't know or care how a vendor's data arrives.

## Design decisions & assumptions

- **Product identity is `sku + vendor`**, not `sku` alone (per FAQ #3 — the
  same SKU can legitimately exist under different vendors as separate
  inventory records). This is enforced with a unique constraint on the
  `products` table.
- **Each sync is a full refresh**, not incremental (per FAQ #5): every cycle
  fetches the complete product list from each vendor and upserts it.
- **Zero-stock transitions are logged**, not persisted to a separate table
  (per FAQ #4 / the "log only" option) — a `WARN`-level SLF4J log line is
  emitted when a product's stock goes from `> 0` to `0`. This was the
  faster option for the scope of this exercise; if the business needed to
  query historical stock-out events, that's a straightforward addition
  (a `StockEvent` entity written in the same transaction as the product
  upsert).
- **One vendor's failure doesn't block the other.** `syncAllVendors()` syncs
  each `VendorClient` independently and catches `VendorIntegrationException`
  per-vendor, so a Vendor A outage still lets Vendor B's CSV sync through
  (and vice versa).
- **Resilience:** `VendorAClient` retries transient HTTP failures 3 times
  with exponential backoff (Spring Retry) before giving up on that cycle.
  Malformed rows in Vendor B's CSV are logged and skipped rather than
  failing the whole file.
- **Scheduling:** the sync runs every 5 minutes via `@Scheduled(cron = ...)`,
  configurable through `stock-sync.scheduler.cron`. An initial sync also
  runs once at application startup for convenience (see `StartupInitializer`).
- **Database:** H2 in-memory, per the challenge's suggestion. Swapping to a
  real relational DB is a `application.yml` datasource change — the JPA
  layer doesn't change.

## Trade-offs / what I'd add with more time

- Delta/incremental sync (only touch products that actually changed).
- A `StockEvent` table as an alternative/addition to the log line, with a
  history endpoint (`GET /products/{sku}/events`).
- Pagination and filtering on `GET /products` (by vendor, by out-of-stock
  status).
- Idempotency/locking around concurrent sync runs if the cron interval is
  shortened below the time a sync cycle takes.
- Contract tests against a real Vendor A API once one exists, instead of the
  mock controller.

## Project structure

```
src/main/java/com/example/stocksync/
├── controller/        # ProductController (GET /products)
├── service/            
│   ├── StockSyncService.java     # orchestration + zero-stock detection
│   └── vendor/         # VendorClient interface + Vendor A/B implementations
├── repository/         # Spring Data JPA repository
├── model/              # Product entity
├── dto/                # VendorProduct, VendorAProductResponse
├── config/              # StockSyncProperties, StartupInitializer
└── exception/           # VendorIntegrationException, GlobalExceptionHandler
```

## Tests

```bash
mvn test
```

- `StockSyncServiceTest` — unit tests for the upsert + zero-stock detection
  logic, and for one vendor's failure not blocking another's sync.
- `VendorBCsvReaderTest` — CSV parsing, malformed-row handling, missing-file
  handling.
- `ProductControllerIntegrationTest` — full Spring context, real H2 DB, a
  temp CSV standing in for Vendor B, verifying `GET /products` reflects data
  from both vendors after a sync.

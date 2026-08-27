# PharmaStock — Enterprise Pharmaceutical Stock and Inventory Management System

Working scaffold generated from the project abstract (DSE & Distributed Backend
Development, Sec 05 / Team 12). Covers the core modules end-to-end: medicine
registration, batch/expiry tracing, supplier management, stock in/out, purchase
orders with goods receipt, expiry & low-stock alerting, and a full audit trail —
secured with JWT and wired for Kafka event-driven notifications.

## Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA |
| Auth | JWT (primary) + OAuth2 client scaffolding for an external IdP |
| Database | MySQL 8 |
| Messaging | Apache Kafka (stock-events, alert-events topics) |
| Frontend | React 18 (CRA), React Router, Axios |
| Infra | Docker Compose (MySQL + Kafka + Zookeeper) |

## Project layout

```
pharma-stock-system/
├── backend/                  Spring Boot API (Maven)
│   └── src/main/java/com/klh/pharma/
│       ├── entity/           JPA entities (Medicine, Batch, Supplier, PurchaseOrder, ...)
│       ├── repository/       Spring Data repositories
│       ├── service/          Business logic (stock workflow engine, PO receiving, etc.)
│       ├── controller/       REST endpoints
│       ├── security/         JWT filter, util, UserDetailsService
│       ├── config/           Security, Kafka producer/consumer config
│       ├── kafka/            Event message + producer + consumer
│       ├── scheduler/        Daily expiry / low-stock alert job
│       └── exception/        Global error handling
├── frontend/                 React dashboard (CRA)
└── docker-compose.yml        MySQL + Kafka + Zookeeper for local dev
```

## Running it locally

### 1. Start infrastructure
```bash
docker compose up -d
```
This starts MySQL on `3306` and Kafka on `9092`.

### 2. Run the backend
```bash
cd backend
mvn spring-boot:run
```
(If you'd rather not install Maven locally, generate the wrapper once with
`mvn -N wrapper:wrapper` and use `./mvnw spring-boot:run` afterwards.)
The API listens on `http://localhost:8080`. Tables are auto-created via
`spring.jpa.hibernate.ddl-auto=update`.

Environment variables you'll likely want to override in production
(`application.yml` already reads them):
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- `KAFKA_BOOTSTRAP_SERVERS`
- `JWT_SECRET` (**must** be changed from the placeholder), `JWT_EXPIRATION_MS`

### 3. Run the frontend
```bash
cd frontend
npm install
npm start
```
Opens on `http://localhost:3000` and talks to the API at
`http://localhost:8080/api` (override with `REACT_APP_API_BASE_URL`).

### 4. First login
Register a user from the UI (or `POST /api/auth/register`) — pick `ADMIN` as
the role for full access, then create warehouses, suppliers, and medicines
before registering batches.

## Role-based access (RBAC)

| Role | Access |
|---|---|
| ADMIN | Everything |
| PHARMACIST | Medicines, batches, stock movements |
| INVENTORY_CLERK | Medicines, batches, stock movements |
| PROCUREMENT_OFFICER | Medicines, batches, suppliers, purchase orders |
| AUDITOR | Medicines, batches (read), audit trail, alerts |

Enforced in `SecurityConfig` via `hasAnyRole(...)` per endpoint group, and via
`@PreAuthorize` if you extend individual controller methods further
(`@EnableMethodSecurity` is already on).

## How the modules connect

- **Stock workflow engine** (`StockTransactionService`) is the single place
  that mutates batch quantities. Every movement (`STOCK_IN`, `STOCK_OUT`,
  `TRANSFER`, `RETURN`, `DISPOSAL`, `ADJUSTMENT`) writes an immutable
  transaction row, an audit log entry, and publishes a Kafka event.
- **Purchase → Stock loop**: `PurchaseOrderService.receiveItem(...)` creates a
  new `Batch` directly from a received PO line item and fires a `PO_RECEIVED`
  Kafka event — this is the procurement-to-inventory handoff described in the
  abstract.
- **Auto-replenishment signal**: `AlertScheduler` runs daily (plus once at
  startup for local testing) and publishes `LOW_STOCK_ALERT` /
  `EXPIRY_ALERT` / `EXPIRED` events to the `alert-events` Kafka topic. It flags
  what needs reordering rather than silently placing orders — procurement
  staff (or an automation you add later) acts on the alert.
- **Kafka consumers** (`StockEventConsumer`) are logging stubs by design —
  swap them for real email/SMS/websocket dispatch when you're ready; the
  event contracts are already in place.

## Extending auth with an external IdP (OAuth2)

`SecurityConfig` and `pom.xml` already include
`spring-boot-starter-oauth2-client`. To turn on OAuth2 login (Okta, Azure AD,
Google Workspace, etc.), uncomment the `spring.security.oauth2.client`
block in `application.yml`, supply your provider's client id/secret and
issuer URI, and uncomment `http.oauth2Login(...)` in `SecurityConfig`. JWT
issuance for downstream API calls can then be wired into a success handler so
the rest of the app is unaffected.

## What's intentionally left as an extension point

This is a scaffold, not a finished production system — the following are
straightforward next steps once the core loop is validated:
- Pagination/filtering on list endpoints
- Refresh tokens and token revocation
- Real notification dispatch (email/SMS) from the Kafka consumers
- Automatic PO drafting from `LOW_STOCK_ALERT` events
- Dockerfile + CI pipeline for the backend/frontend
- Unit/integration tests (Spring Boot Test + Testcontainers for MySQL/Kafka)

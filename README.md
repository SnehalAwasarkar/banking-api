# banking-api

Phase 0 of the banking project plan: bare-minimum scaffold to prove clean generation — `Customer` and `Account` with full CRUD and a single FK relation. No RBAC, no capabilities, no search. Later phases (KYC fields, transactions, RBAC, status workflows, companion services, reporting) build on top of this.

## Domain model

- **Customer** — firstName, lastName, email (unique), phone, status (`ACTIVE` / `INACTIVE` / `SUSPENDED`, defaults to `ACTIVE`)
- **Account** — belongs to a Customer; accountNumber (unique), type (`SAVINGS` / `CURRENT`), balance, status (`PENDING_VERIFICATION` / `VERIFIED` / `ACTIVE` / `BLOCKED`, defaults to `PENDING_VERIFICATION` — the full enum is already here so Phase 2 can add transition validation without reshaping the field)
- **Beneficiary** — belongs to a Customer; name, accountNumber, bankCode, relationshipType (`FAMILY` / `FRIEND` / `BUSINESS` / `OTHER`), status (`ACTIVE` / `INACTIVE`, defaults to `ACTIVE`). On DELETE, Beneficiary is soft-deleted by setting status to `INACTIVE`.

Status isn't writable through the API yet in Phase 0 — it's just tracked. Phase 2 is expected to add the transition capability on top.

## Run

Uses a local Postgres.app instance on port 5432 (see `food-delivery-api`'s README in this same folder for why, if you hit port conflicts). One-time setup:


psql -h localhost -p 5432 -U "$(whoami)" -d postgres -c "CREATE ROLE banking WITH LOGIN PASSWORD 'banking';"
psql -h localhost -p 5432 -U "$(whoami)" -d postgres -c "CREATE DATABASE banking OWNER banking;"


Then run:


mvn spring-boot:run


Listens on `http://localhost:4005`.

## Tests


mvn test


Tests run against an in-memory H2 database (`src/test/resources/application.properties`), so they don't need Postgres running.

## Endpoints

### Customers
- `POST /api/customers` — `{ "firstName", "lastName", "email", "phone" }`
- `GET /api/customers` — list all
- `GET /api/customers/{id}` — get one
- `PUT /api/customers/{id}` — update firstName/lastName/email/phone
- `DELETE /api/customers/{id}`

### Accounts
- `POST /api/accounts` — `{ "customerId", "accountNumber", "type": "SAVINGS"|"CURRENT", "balance" }`
- `GET /api/accounts` — list all
- `GET /api/accounts/{id}` — get one
- `PUT /api/accounts/{id}` — update customerId/accountNumber/type/balance
- `DELETE /api/accounts/{id}`

### Beneficiaries

Nested under customers:
- `POST /api/customers/{customerId}/beneficiaries` — `{ "name", "accountNumber", "bankCode", "relationshipType": "FAMILY"|"FRIEND"|"BUSINESS"|"OTHER" }`
- `GET /api/customers/{customerId}/beneficiaries` — list all
- `GET /api/customers/{customerId}/beneficiaries/{id}` — get one
- `PUT /api/customers/{customerId}/beneficiaries/{id}` — update name/accountNumber/bankCode/relationshipType
- `DELETE /api/customers/{customerId}/beneficiaries/{id}` — soft delete (sets status to INACTIVE)

# RestaurantIQ backend MVP v1

RestaurantIQ is a Java 21, Spring Boot 3 modular monolith for restaurant operations. It uses PostgreSQL, Spring Data JPA, Flyway, request validation, and stateless JWT authentication. Spring Boot 3.5.16 is selected from the current stable 3.x line and requires Java 17 or newer; this project targets Java 21. [Spring Boot reference](https://docs.spring.io/spring-boot/reference/)

## Modules

- `identity`: organization registration, branches, users, role assignment, password hashing, login, and JWT.
- `catalog`: branch-scoped menu categories and items.
- `orders`: transactional order creation using current server-side menu prices.
- `payments`: payment recording, partial payments, and paid status updates.
- `analytics`: daily branch overview with order and payment totals.
- `shared`: tenant principal, API errors, and optional demo data.

Every authenticated token contains one organization and branch. Queries and writes use both IDs, including lookups of menu items, orders, payment records, and users. Branch and user creation is organization-scoped; the owner can create branches, and owners/managers can create manager or cashier accounts. Prices are taken from the menu inside the order transaction; client-supplied amounts are not accepted.

## Run with Docker Compose

1. Copy `.env.example` to `.env` and set a private `JWT_SECRET` of at least 32 bytes. The checked-in Compose defaults are only for local development.
2. Start PostgreSQL and the API:

   ```sh
   docker compose up --build
   ```

3. The API listens at `http://localhost:8080`. Flyway applies migrations at startup. Set `DEMO_DATA=true` to create a sample workspace on a clean database.

Demo login (when demo data is enabled): `owner@demo.restaurantiq.local` / `ChangeMe123!`. Retrieve its organization UUID with `docker compose exec db psql -U restaurantiq -d restaurantiq -c "select id, name from organizations;"`, then pass that ID to `/api/v1/auth/login`. Demo credentials are for local development only.

### Add repeatable sample records to an existing local workspace

The optional bulk seeder adds four sample menu categories, 18 menu items, and up to 30 sample orders (including unpaid, partially paid, fully paid, and split-payment examples). It targets an explicit organization and branch, and uses a dedicated internal sample user so restarts can detect its existing orders. It does not delete or rewrite your records. Increase `DEMO_ORDER_COUNT` to generate more orders, up to 500.

Find both IDs in the **same database that the API uses**. For the Docker database:

```powershell
docker compose exec db psql -U restaurantiq -d restaurantiq -c "select o.id as organization_id, b.id as branch_id, b.name from organizations o join branches b on b.organization_id = o.id;"
```

For a PostgreSQL server running directly on Windows, use its local connection instead (replace `postgres` with the database username you configured):

```powershell
psql -h localhost -U postgres -d restaurantiq -c "select o.id as organization_id, b.id as branch_id, b.name from organizations o join branches b on b.organization_id = o.id;"
```

For the Maven-run API, keep your existing `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `JWT_SECRET` PowerShell settings, then set the IDs and enable the seeder before starting Spring Boot:

```powershell
$env:DEMO_DATA = "true"
$env:DEMO_ORGANIZATION_ID = "<organization-uuid>"
$env:DEMO_BRANCH_ID = "<branch-uuid>"
$env:DEMO_ORDER_COUNT = "30"
mvn spring-boot:run
```

The seeder runs at API startup. Re-running it fills up to the target order count without duplicating its sample items or orders. For Docker Compose, put the same four `DEMO_*` values in the root `.env` file and run `docker compose up --build api`. Only use this local-development option with a local database; the flag must stay off in production.

## Run locally

Install JDK 21 and Maven 3.6.3 or later, create a local PostgreSQL database, then set `DB_URL`, `DB_USER`, `DB_PASSWORD`, and `JWT_SECRET`. Run:

```sh
mvn spring-boot:run
mvn test
mvn package
```

## Frontend dashboard

The Next.js App Router frontend is in [`frontend/`](frontend/README.md). It uses a same-origin server proxy to connect to this API and keeps the login JWT in an HttpOnly cookie.

The app defaults to `jdbc:postgresql://localhost:5432/restaurantiq`, user/password `restaurantiq`, and demo data disabled. Configuration is in `src/main/resources/application.yml`; environment variables are documented in `.env.example`.

## API outline

All endpoints use JSON. Except registration and login, send `Authorization: Bearer <accessToken>`.

| Method   | Path                                                                     | Purpose                                              |
| -------- | ------------------------------------------------------------------------ | ---------------------------------------------------- |
| POST     | `/api/v1/auth/register`                                                  | Create an organization, first branch, and OWNER user |
| POST     | `/api/v1/auth/login`                                                     | Login with `organizationId`, email, and password     |
| GET      | `/api/v1/workspace/branches`                                             | Owner/manager lists organization branches            |
| GET      | `/api/v1/workspace/users`                                                | Owner/manager lists organization staff               |
| POST     | `/api/v1/workspace/branches`                                             | Owner creates an organization branch                 |
| POST     | `/api/v1/workspace/users`                                                | Owner/manager provisions a MANAGER or CASHIER        |
| GET/POST | `/api/v1/menu/categories`                                                | List/create categories for token branch              |
| GET/POST | `/api/v1/menu/items`                                                     | List/create items for token branch                   |
| PUT      | `/api/v1/menu/items/{itemId}`                                            | Owner/manager edits an item in token branch          |
| DELETE   | `/api/v1/menu/items/{itemId}`                                            | Owner/manager archives an item (soft removal)        |
| GET/POST | `/api/v1/orders`                                                         | List recent orders / create priced order             |
| POST     | `/api/v1/orders/{orderId}/payments`                                      | Record a full or partial payment                     |
| GET      | `/api/v1/analytics/daily-overview?date=2026-11-02&timezone=Asia/Kolkata` | Daily branch metrics                                 |

Order request example:

```json
{
  "taxRate": 5,
  "items": [{ "menuItemId": "<menu-item-uuid>", "quantity": 2 }]
}
```

Tax rate is a percentage. A payment may be split across multiple records; an order becomes `PAID` when recorded payments equal its total. Cashiers can view menu/orders and use order, payment, and analytics features; menu and workspace administration are limited to owners and managers, while branch creation is owner-only. Menu item deletion is a soft archive that sets `available=false`, preserving past order history. The current MVP has no AI forecasting or natural-language analytics, refunds, discounts, inventory, online payment gateway, refresh tokens, staff invitation flow, or pagination beyond the latest 100 orders.

## Database and security notes

Hibernate schema generation is set to `validate`; Flyway owns schema changes. API errors use a stable JSON shape. Passwords use BCrypt. JWT signing requires a secret with at least 32 UTF-8 bytes. JWT lifetime defaults to 12 hours and can be changed with `JWT_EXPIRATION_MINUTES`. Use a secret manager and TLS outside local development.

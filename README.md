# Chapathi Order and Delivery Management System

An initial modular monolith for a chapathi business: Angular web client, Java 17 / Spring Boot 3 REST API, Spring Data JPA, PostgreSQL, and Flyway migrations.

## Features included

- Customer registration with admin approval; an approved account can be linked to a new or existing shop, so multiple logins can share one shop.
- Role based customer, administrator, and delivery staff access with BCrypt password hashes and signed JWT access tokens.
- Admin product and price management; order items keep a price/name snapshot from the time the order is placed.
- 10 PM default cutoff in `Asia/Kolkata`, checked by the API, with next-calendar-day scheduling and configurable non-delivery weekdays and dates.
- Customer order history and cancellation before confirmation; admin status management and cancellation before dispatch.
- Delivery assignment/reassignment, route views, delivery start, failed and partial attempts, and cancellation of the unfulfilled remainder.
- Multiple cash/UPI payment entries per order, with partial collections and overpayment protection.
- Responsive Angular UI for registration/login, customer ordering, admin operations, and delivery staff.

Phone verification / delivery OTP, delivery proof, refunds, stock management, and external online UPI processing are intentionally left for a later phase. UPI here records a payment collected outside this app.

## Project structure

```text
backend/src/main/java/com/easyroute/chapathidelivery/
  catalog/       product entity, repository, service, controller
  common/        API DTOs, exceptions, current-user lookup
  config/        security, bootstrap administrator
  delivery/      assignment, attempts, payment entries
  orders/        orders, line snapshots, status history
  security/      JWT token service and user lookup
  settings/      cutoff and non-delivery calendar
  user/          login, registration, shop link, delivery staff
backend/src/main/resources/db/migration/V1__initial_schema.sql
frontend/src/app/  Angular views, HTTP bearer interceptor
database/setup.sql
scripts/start-backend.ps1
```

## Local setup (Windows PowerShell)

Requirements: JDK 17, Maven 3.9+, Node.js/npm compatible with Angular 22, and PostgreSQL 18. The configured database URL defaults to PostgreSQL on `localhost:5433`.

### 1. Create the PostgreSQL application role and database

From the project root, run the setup script and enter the PostgreSQL administrator password when `psql` asks:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\setup-database.ps1
```

The script calls the PostgreSQL 18 client directly from its installed path, connects to port 5433, creates the application role and database if they are missing, and asks you to set the `chapathi_app` password (do not put the password in SQL or source control).

The SQL statements are in [database/setup.sql](database/setup.sql). Use a strong application password.

### 2. Start the backend and create the first administrator

From the project root:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\start-backend.ps1
```

The script asks for the database password, first administrator email, and a temporary administrator password (minimum 12 characters) without echoing those passwords. It generates a random JWT signing secret the first time and keeps it in the ignored local `.jwt-secret` file so restarting the backend does not invalidate existing browser sessions. The initial admin is created only when no admin account exists; later starts use the existing administrator. Keep this PowerShell window open while using the API. Flyway creates the application schema on first start.

Backend: `http://localhost:8081`; API entry point: `http://localhost:8081/api/v1/ordering-info`. Set `SERVER_PORT` to override the default port if needed.

### 3. Start the Angular app

Open a second PowerShell window:

```powershell
Set-Location "C:\Users\sharu\OneDrive\Documents\Easy Route\frontend"
npm install
npm start
```

Open `http://localhost:4200`. The API URL is set in `frontend/src/app/environment.ts`.

### Forgot the administrator password?

Passwords are stored as BCrypt hashes, so the current password cannot be displayed. To reset an existing active administrator password, run `scripts/reset-admin-password.ps1` in PowerShell. It prompts for the admin email, database password, and new password without echoing passwords. It only updates an existing active `ADMIN` account; it does not create accounts or expose a reset endpoint over the web.

## API map

All endpoints use the `/api/v1` prefix. Except customer registration, login, and public ordering information, send `Authorization: Bearer <token>`.

| Area | Endpoints |
|---|---|
| Authentication | `POST /auth/register`, `POST /auth/login`, `GET /auth/me` |
| Products | `GET /products`; admin `GET /products/admin`, `POST /products`, `PUT /products/{id}`, `DELETE /products/{id}` (soft-deactivate) |
| Customer orders | `POST /orders`, `GET /orders`, `GET /orders/{id}`, `POST /orders/{id}/cancel`, `POST /orders/{id}/cancel-remainder` |
| Admin orders/users | `GET /admin/orders`, `PATCH /admin/orders/{id}/status`, `GET /admin/users/pending`, `POST /admin/users/{id}/approve`, `POST /admin/users/{id}/reject`, `/admin/users/shops`, `/admin/users/delivery-staff` |
| Delivery | `POST /admin/orders/{id}/delivery`, `PUT /admin/orders/{id}/delivery`, admin `GET /admin/deliveries`, staff `GET /delivery/assignments`, `POST /delivery/orders/{id}/start`, `POST /delivery/orders/{id}/attempts` |
| Payments | `GET /orders/{id}/payments`; admins and the assigned delivery worker can `POST` payment entries |
| Business calendar | `GET /ordering-info`; admin `GET/PUT /admin/settings`, plus closed weekdays and dates under `/admin/settings` |

Use the included [Postman collection](postman/Chapathi-Order-Delivery.postman_collection.json); set `baseUrl`, login, then copy the token to the `token` collection variable.

For a walkthrough of the Java layers, key annotations, and business workflows, see the [learning guide](docs/LEARNING_GUIDE.md).
The [database schema guide](docs/DATABASE_SCHEMA.md) explains the tables and foreign-key relationships created by Flyway.

## Business rules currently applied

- The backend clock uses the configured IANA time zone. Orders at or after the cutoff are rejected. Before cutoff, the next open calendar date is selected; closed weekdays and dates are skipped.
- The initial default cutoff is 22:00. Only the administrator can change product pricing or cutoff/calendar settings.
- Order totals are the sum of packet quantities times the unit prices captured on each order item. No tax or delivery charge is added.
- Customer cancellation is available only while `PLACED`. Admin cancellation is available before the delivery has started. Remaining quantities after a partial/failed delivery can be cancelled by the customer.
- Delivery failures require a reason. Partial quantities are validated against remaining quantities. Payment entries cannot exceed the order balance.

## Security and deployment notes

Passwords are hashed with BCrypt and never returned by APIs. JWT tokens are stored in browser session storage and expire after 60 minutes by default. Change the token lifetime and use HTTPS, secure deployment secrets, database backups, and a production CORS origin before deploying to a public environment. Never commit real passwords or signing keys.

## Public demo deployment

See [DEPLOYMENT_GUIDE.md](docs/DEPLOYMENT_GUIDE.md) for the Docker, Render, Neon Postgres, and GitHub auto-deploy setup, environment variables, first-admin bootstrap, CI/CD workflow, free-tier limitations, and custom-domain steps.

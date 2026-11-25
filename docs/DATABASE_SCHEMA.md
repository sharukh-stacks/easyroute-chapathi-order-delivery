# PostgreSQL schema map

The executable definition is the Flyway migration sequence: [V1__initial_schema.sql](../backend/src/main/resources/db/migration/V1__initial_schema.sql) creates the schema and [V2__weekday_column_integer.sql](../backend/src/main/resources/db/migration/V2__weekday_column_integer.sql) aligns the ISO weekday column with the JPA `int` field. PostgreSQL uses identity `BIGINT` keys for business rows, `NUMERIC(12,2)` for INR values, timestamps with time zone for events, and check constraints for roles, statuses, payment methods, and non-negative quantities/prices.

```mermaid
erDiagram
    CUSTOMERS ||--o{ USERS : "shop logins"
    CUSTOMERS ||--o{ ORDERS : receives
    USERS ||--o{ ORDERS : places
    PRODUCTS ||--o{ ORDER_ITEMS : referenced_by
    ORDERS ||--|{ ORDER_ITEMS : contains
    ORDERS ||--o{ ORDER_STATUS_HISTORY : records
    ORDERS ||--o| DELIVERIES : assigned
    DELIVERY_STAFF ||--o{ DELIVERIES : handles
    DELIVERIES ||--o{ DELIVERY_ATTEMPTS : has
    DELIVERY_ATTEMPTS ||--o{ DELIVERY_ATTEMPT_ITEMS : records
    ORDER_ITEMS ||--o{ DELIVERY_ATTEMPT_ITEMS : fulfilled_by
    ORDERS ||--o{ PAYMENTS : collected_in_parts
    USERS ||--o| DELIVERY_STAFF : profile
```

## Tables

| Table | Purpose and key relationships |
|---|---|
| `users` | Login identity, BCrypt password hash, one of `CUSTOMER`, `ADMIN`, `DELIVERY_STAFF`, account status, and optional link to a shared shop. Pending users keep requested shop/address data until approval. Email is unique case-insensitively. |
| `customers` | Shop-level name, delivery address, primary contact and phone. Multiple user logins may point to one row. |
| `delivery_staff` | Delivery profile for a staff login, with active flag. |
| `products` | Unique code, name, packet description, current INR price, and active flag. Price edits do not modify old order rows. |
| `orders` | Unique readable order number, customer and placing user foreign keys, timestamps, expected delivery date, status, shop/address snapshot, subtotal and total. A snapshot preserves the delivery details for that order. |
| `order_items` | One row per selected product: product reference, product text snapshot, ordered/delivered/cancelled quantities, unit price at order time, and original line total. The quantity check prevents over-delivery or over-cancellation. |
| `order_status_history` | Append-only status transitions, actor, time and optional note. |
| `deliveries` | At most one current assignment per order, with delivery staff, assigning admin and assignment time. Reassignment updates the current assignment; past attempts remain in the attempt tables. |
| `delivery_attempts` | Each delivery attempt, attempt number, staff, result, failure reason, notes and start/completion times. |
| `delivery_attempt_items` | Item-level quantity delivered in a particular attempt. |
| `payments` | Any number of cash or UPI collection records per order, with collector, amount, collection time, reference and notes. |
| `business_settings` | Singleton row (`id = 1`) for daily cutoff, business time zone and the admin who last updated the settings. Migration seeds 22:00 and `Asia/Kolkata`. |
| `business_non_delivery_weekdays` | ISO weekdays the business does not deliver (Monday = 1, Sunday = 7). |
| `business_non_delivery_dates` | One-off closed dates, such as a holiday. |

Orders retain the original order total for the historical record. When a customer cancels the undelivered remainder after a partial or failed delivery, the payment service's current payable amount is calculated from the quantities already delivered. Refund processing is not part of this initial version.

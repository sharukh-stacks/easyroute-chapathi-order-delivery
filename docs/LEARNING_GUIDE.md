# Learning guide: how the application is wired

## Request flow

An HTTP request reaches a feature `Controller`, is validated and converted into a DTO, then enters the feature `Service` interface and its `service.impl` implementation. The implementation applies business rules and coordinates repositories. A Spring Data `Repository` reads and writes JPA `Entity` objects in PostgreSQL. Controllers map the result into response DTOs; entities are not sent directly to the browser.

```text
Angular page → REST Controller → Service / ServiceImpl → Repository → JPA Entity → PostgreSQL
                    DTO validation          business rules         Flyway schema
```

## Important backend classes and annotations

- `ChapathiOrderDeliveryApplication` has `@SpringBootApplication`. This starts component scanning, Spring auto-configuration, and the embedded web server.
- `SecurityConfig` defines a stateless security filter chain, BCrypt password encoding, CORS policy, and JWT encoder/decoder. `@EnableMethodSecurity` turns on method rules such as `@PreAuthorize("hasRole('ADMIN')")`. The JWT `role` claim is converted to Spring's `ROLE_ADMIN`, `ROLE_CUSTOMER`, or `ROLE_DELIVERY_STAFF` authority.
- `User` is an `@Entity` mapped to `users` and implements Spring Security's `UserDetails`. Its `isEnabled()` blocks pending/rejected/disabled accounts at authentication time. `Customer` represents a shared shop; several users can reference the same customer row.
- `Product`, `CustomerOrder`, `OrderItem`, `Delivery`, `DeliveryAttempt`, `Payment`, and business settings are `@Entity` classes. `@ManyToOne` and `@OneToOne` describe foreign-key relationships. `@Enumerated(EnumType.STRING)` stores readable enum names. `@Version` provides optimistic locking for catalog and order rows.
- `ApiModels` defines request/response `record`s. Annotations such as `@NotBlank`, `@Email`, `@Min`, `@Max`, `@DecimalMin`, and `@Size` validate input when controllers use `@Valid`. This keeps untrusted request data separate from database entities.
- `AuthServiceImpl`, `ProductServiceImpl`, `OrderServiceImpl`, `DeliveryServiceImpl`, `PaymentServiceImpl`, and `BusinessSettingsServiceImpl` hold business behavior. `@Service` registers a service bean. `@Transactional` groups database changes into one transaction; if an exception is thrown, the transaction rolls back.
- Repositories extend `JpaRepository<Entity, IdType>`. Spring Data builds queries from names such as `findByCustomerIdOrderByPlacedAtDesc`; `@Query` is used for the collected-payment sum.
- `GlobalExceptionHandler` turns known application errors into consistent JSON responses. Validation errors are HTTP 400, missing resources are HTTP 404, authorization failures are HTTP 403, business conflicts are HTTP 409, and unexpected errors do not expose internal stack traces.
- `V1__initial_schema.sql` is a Flyway migration. On startup Flyway applies it once and Hibernate is configured with `ddl-auto: validate`, so Hibernate checks the mapping against the migration rather than altering the schema.

## Business logic to follow while learning

1. **Registration and roles:** `AuthController.register()` accepts customer details. `AuthServiceImpl.register()` hashes the password and forces the role to `CUSTOMER` with `PENDING_APPROVAL`. `AdminUserServiceImpl.approve()` either creates a shop or links the login to an existing shop. There is no public admin registration endpoint.
2. **Authentication:** `AuthController.login()` delegates to `AuthenticationManager`. Spring loads the user through `ApplicationUserDetailsService`; BCrypt verifies the hash and `User.isEnabled()` rejects inactive accounts. `JwtService` then issues a signed token. `CurrentUserService` resolves its subject back to a database user for authorized business operations.
3. **Order creation:** `OrderServiceImpl.place()` verifies that the account is an approved customer, rejects requests at/after cutoff, calculates the next non-closed calendar date, loads active products, and uses the server-side prices. It stores copied product and price values on `OrderItem`. Later product edits therefore cannot rewrite an old order.
4. **Status changes:** `OrderServiceImpl` validates allowed transitions and records each change in `order_status_history`. Delivery assignment and delivery attempts have their own service methods so an order cannot become assigned or delivered without the corresponding assignment/attempt data.
5. **Delivery quantities:** `DeliveryServiceImpl.attempt()` checks staff ownership, order item membership, and each quantity against the remaining packets. Failed attempts require a reason. Partial deliveries retain an outstanding balance; a customer can cancel that remainder and the order becomes `REMAINING_CANCELLED`.
6. **Payments:** each successful collection adds a `Payment` row, so an order may have multiple cash or UPI collections. The service prevents collections above the current payable balance. After a remainder cancellation, payable value is recalculated from delivered quantities. UPI is recorded as an external collection; this project does not contact a payment provider.
7. **Cutoff and calendar:** `BusinessSettingsServiceImpl` uses the saved time zone and cutoff and skips configured weekdays and dates. Both the public ordering information and order submission use the stored settings; the backend remains authoritative if the browser clock differs.

## Frontend wiring

`App` contains role-specific views and calls REST endpoints. `app.config.ts` provides Angular's `HttpClient`; `auth.interceptor.ts` attaches the current session token only to the configured API origin. The login token is kept in `sessionStorage` and is removed on sign-out. The API address is centralized in `environment.ts`.

The Angular app is deliberately a small starter client in one standalone component to keep the first run simple. As the codebase grows, move the customer, admin, and delivery panels into standalone feature components and move HTTP methods into typed injectable services.

# Flash Sale Module

A flash sale system built with **Spring Boot 4**, **Java 25**, **Spring Modulith**, **Spring Data Redis**, and **Spring Data JDBC**.

---

## Why This Approach?

- **Package-by-Feature (Spring Modulith):**
  Keeps high-demand domains (`cart`, `flashsale`, `order`) decoupled into clean boundaries with package-private internals, verified architecture rules, and event-driven communication via Spring Application Events.
- **Redis for Fast Access & Counter:**
  Direct database transactions under peak flash sale traffic cause row locking and thread starvation. Redis handles high-speed API reads and atomic inventory decrements (`INCRBY`/`DECRBY`/Lua) in memory without database lock contention.
- **Cart with TTL:**
  Reserves stock temporarily in Redis using key TTLs. If the user does not complete checkout within the window, the reservation expires automatically and stock is returned to the pool.
- **Scheduled Background Sync (Redis ➔ PostgreSQL):**
  Decouples the hot purchase path from relational persistence. Redis handles instantaneous stock checks, while a Spring `@Scheduled` task flushes and synchronizes state back into PostgreSQL via Spring Data JDBC.
- **Spring Data JDBC:**
  Provides lightweight, predictable SQL execution without the hidden overhead, dirty checking, or lazy-loading complexity of JPA/Hibernate.
- **TSID by Vlad Mihalcea:**
  Generates 64-bit, time-sorted unique identifiers directly in-memory, avoiding database sequence bottlenecks while maintaining sequential B-tree indexing efficiency.

---

## Package Structure

```text
<root-package>/
├── <common-package>/          # TSID generator, shared configs
├── <cart-package>/            # Cart endpoints, Redis TTL reservation logic
├── <flashsale-package>/       # Flash sale endpoints, Redis inventory counters, scheduled PG sync
└── <order-package>/           # Order endpoints, checkout flow, events
```

---

## Endpoints

### Cart
- `GET /api/v1/cart/{cartId}` — Get cart details and remaining TTL
- `POST /api/v1/cart` — Add item to cart with reservation TTL

### Flash Sale
- `GET /api/v1/flashsale` — List flash sales
- `GET /api/v1/flashsale/{id}` — Get flash sale details and stock
- `POST /api/v1/flashsale` — Create flash sale
- `PUT /api/v1/flashsale/{id}` — Update flash sale
- `PUT /api/v1/flashsale/{flashSaleId}` — Update specific flash sale
- `DELETE /api/v1/flashsale/{id}` — Delete flash sale

### Order
- `GET /api/v1/order/{orderId}` — Get order details
- `POST /api/v1/{flashSaleId}/user/{userId}/order` — Place order
- `PUT /api/v1/order/{orderId}/cancel` — Cancel order and release stock

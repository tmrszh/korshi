# Körshi

*Көрші* — the Kazakh word for "neighbor."

On the steppe, neighbors weren't a convenience — they were infrastructure.
A household's *köрші* lent you a horse, watched your herd, or fed your
family in winter, and you did the same for them when it was their turn.
That norm had a name — **ауыз-бірлік**, communal solidarity — and it had a
mark: a **tamga** (таңба), the seal a family pressed into its livestock and
belongings. The tamga didn't say "mine, keep out" — it said "mine, and you
know whose to return." Körshi's logo is built from that idea: a circular
seal containing two mirrored yurt-roof silhouettes that fold into the
letter **K**.

Körshi takes that historical norm — mutual aid between neighbors as the
default, not the exception — and turns it into a small marketplace: borrow
the drill three houses down instead of buying one you'll use twice a year.

This is also a Java capstone project demonstrating Servlets, Spring Core,
Spring MVC, and plain JDBC with a layered (Controller → Service → DAO) + MVC
architecture.

## Roles

- **Renter** — browses the catalog, books items, pays (simulated), reviews.
- **Owner** — lists items with one or more physical copies, approves/declines
  bookings, marks returns.
- **Admin** — manages users (block/unblock), views the dashboard and catalog.

## Architecture

```
controller/   Spring MVC controllers (web layer)
service/      Business logic, interfaces + impl, Javadoc on public methods
dao/          DAO interfaces + JDBC implementations, custom connection pool
model/        Plain domain objects + enums
config/       Spring Java config (root context, web context, initializer)
web/          Cross-cutting web helpers (auth interceptor, CSRF/duplicate-submit token)
util/         Shared utilities (input sanitization)
exception/    Domain exceptions, handled centrally by GlobalExceptionHandler
```

### Why this structure

- **Layered + MVC**: controllers never talk to DAOs directly; all business
  rules and transaction boundaries live in the service layer.
- **DAO pattern**: each entity has a JDBC implementation using
  `PreparedStatement` exclusively — no ORM, no string-concatenated SQL.
- **Custom connection pool** (`dao/pool/CustomConnectionPool`, behind the
  `ConnectionPool` interface): a hand-written thread-safe pool using a
  `BlockingQueue<Connection>` and a dynamic proxy (`PooledConnection`) so
  callers use ordinary try-with-resources and `close()` simply returns the
  connection to the pool.
- **Transactions**: booking creation (`BookingServiceImpl.createBooking`)
  locks an available item copy with `SELECT ... FOR UPDATE`, inserts the
  booking and the simulated payment, and commits/rolls back manually via
  `Connection#commit()` / `rollback()` — the standard JDBC transaction
  mechanism, as required.

## Design patterns

- **Builder** (`model/Booking.Builder`) — Booking has several required
  fields plus derived ones (`status` defaults to `PENDING`); the builder
  validates invariants (e.g. `endDate >= startDate`) at construction time
  instead of allowing a half-built object to exist.
- **Strategy** (`service/pricing/PricingStrategy`) — pricing rules
  (`DailyPricingStrategy`, `WeeklyDiscountPricingStrategy`) are swappable
  without touching `BookingService`; the active strategy is wired as a
  Spring bean in `AppConfig`.

## Database

PostgreSQL, 7 tables in 3NF (see `src/main/resources/db/schema.sql`):

- `users` (key entity)
- `categories` (key entity)
- `items` (key entity, FK → users, categories)
- `item_copies` (weak entity, identified by item_id + inventory_number)
- `bookings` (associative entity resolving renter ↔ item_copy, M:N via dates)
- `payments` (weak entity, 1:1 with bookings, simulated)
- `reviews` (associative entity, 1:1 with bookings)

Run `schema.sql` then `data.sql` to initialize and seed the database. See
`docs/er-diagram.md` for the full entity/attribute breakdown.

## Running locally

1. Create a PostgreSQL database named `korshi` and run the scripts in
   `src/main/resources/db/`.
2. Update `src/main/resources/application.properties` with your DB
   credentials if different from the defaults.
3. Build and run tests:
   ```
   mvn clean test
   ```
4. Package and deploy the WAR to any Servlet 6 / Jakarta EE 10 container
   (e.g. Tomcat 10.1+):
   ```
   mvn clean package
   ```
5. Demo accounts (password `password123` for all): `admin@korshi.local`,
   `owner@korshi.local`, `renter@korshi.local`.

## Optional features implemented

- **Reviews & ratings** — renters rate completed (returned) rentals 1–5
  stars with a comment; item pages show the average rating and review list
  (`ReviewService`, `items/view.html`).
- **Search** — title search combined with category filtering
  (`ItemDao.search`, the search bar on the catalog page).
- **Admin dashboard** — live counts (users, items, bookings) and a
  "most requested items" leaderboard computed from booking history
  (`AdminController#dashboard`).
- **Item photos** — owners upload a real JPG/PNG/WEBP when listing an item
  (`util/ImageStorageService`: extension + MIME + size validation, stored
  outside the deployed WAR under `~/korshi-uploads` and served via
  `/uploads/**`, so files survive redeploys).

## Security & validation

- Passwords hashed with BCrypt (never stored in plain text).
- All SQL access uses `PreparedStatement`.
- HTML-encoding of free-text input (`util/InputSanitizer`) to mitigate XSS.
- One-time form tokens (`web/FormTokenUtil`) prevent duplicate booking
  submissions on refresh/double-click.
- Centralized exception handling (`controller/GlobalExceptionHandler`) and
  logging via SLF4J + Log4j2.

## Internationalization

UI strings are externalized in `src/main/resources/i18n/messages_en.properties`,
`messages_ru.properties`, and `messages_kk.properties` (Kazakh — a fitting
third language given the project's namesake); users switch locale via the
`?lang=en|ru|kk` links in the navbar (backed by `CookieLocaleResolver`).

## Tests

`mvn test` runs JUnit 5 + Mockito unit tests for the service layer
(`UserServiceImplTest`, `ItemServiceImplTest`, `BookingServiceImplTest`),
the DAO layer (`JdbcUserDaoTest`, `JdbcItemDaoTest`, `JdbcItemCopyDaoTest`,
`JdbcBookingDaoTest`, mocking `Connection`/`PreparedStatement`/`ResultSet`),
the pricing strategies, and the `Booking` builder invariants — 42 tests in
total. JaCoCo reports actual coverage under `target/site/jacoco/index.html`:
**52% instruction coverage on the DAO layer, 66% on the service layer**,
both above the required 50% threshold.

Note: Mockito's inline mock maker does not yet support brand-new JDK
releases (verified failing on JDK 26); run `mvn test` on a JDK 21 LTS
toolchain (`JAVA_HOME` pointed at an `openjdk@21` install) for clean results.

## Possible extensions

- Delivery between neighbors, deposits held via a real payment provider.
- Trust score surfaced on a user's profile, built from review history.
- Push/email reminders before a rental period ends.

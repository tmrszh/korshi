# Körshi — ER Diagram

Renders on GitHub directly (Mermaid). For a polished diagram, paste this into
[dbdiagram.io](https://dbdiagram.io) or draw.io and export an image for the
portfolio/presentation.

```mermaid
erDiagram
    USERS {
        bigint user_id PK
        varchar email "unique"
        varchar password_hash
        varchar full_name
        varchar phone
        varchar role "RENTER|OWNER|ADMIN"
        varchar locale
        boolean is_blocked
        timestamp created_at
    }

    CATEGORIES {
        bigint category_id PK
        varchar name "unique"
    }

    ITEMS {
        bigint item_id PK
        bigint owner_id FK
        bigint category_id FK
        varchar title
        text description
        numeric price_per_day
        numeric deposit_amount
        timestamp created_at
    }

    ITEM_COPIES {
        bigint copy_id PK
        bigint item_id FK
        varchar inventory_number "unique per item, weak key"
        varchar status "AVAILABLE|RESERVED|RENTED"
    }

    BOOKINGS {
        bigint booking_id PK
        bigint renter_id FK
        bigint copy_id FK
        date start_date
        date end_date
        varchar status
        numeric total_price "derived: price_per_day * days"
        timestamp created_at
    }

    PAYMENTS {
        bigint payment_id PK
        bigint booking_id FK "unique, 1:1"
        numeric amount
        varchar status
        timestamp paid_at
    }

    REVIEWS {
        bigint review_id PK
        bigint booking_id FK "unique, 1:1"
        bigint renter_id FK
        bigint item_id FK
        smallint rating
        text comment
        timestamp created_at
    }

    USERS ||--o{ ITEMS : "owns"
    CATEGORIES ||--o{ ITEMS : "classifies"
    ITEMS ||--o{ ITEM_COPIES : "has copies"
    USERS ||--o{ BOOKINGS : "places"
    ITEM_COPIES ||--o{ BOOKINGS : "is booked in"
    BOOKINGS ||--|| PAYMENTS : "is paid via"
    BOOKINGS ||--|| REVIEWS : "is reviewed in"
    USERS ||--o{ REVIEWS : "writes"
    ITEMS ||--o{ REVIEWS : "receives"
```

## Entity classification

| Entity        | Type        | Notes |
|---------------|-------------|-------|
| `users`       | Key (strong)| Independent existence, surrogate PK |
| `categories`  | Key (strong)| Independent, referenced by items |
| `items`       | Key (strong)| Owned by a user, but has its own identity |
| `item_copies` | **Weak**    | Identified only together with its owning `item_id`; `inventory_number` is a weak key unique per item |
| `bookings`    | **Associative**| Resolves the many-to-many relationship between renters (`users`) and `item_copies` over a date range |
| `payments`    | Weak (1:1 dependent)| Cannot exist without a `booking` |
| `reviews`     | Associative | Links a renter, an item, and the booking that justifies the review |

## Attribute types

- **Key**: `user_id`, `category_id`, `item_id`, `booking_id`, `payment_id`, `review_id` (surrogate PKs); `email` (candidate key on `users`).
- **Weak key**: `inventory_number` on `item_copies` (unique only within an `item_id`).
- **Derived**: `bookings.total_price` (computed from `price_per_day × days`, persisted for historical/audit purposes).
- **Multivalued** (modeled via a separate table rather than a repeating column, per 1NF): an item's copies (`item_copies`), and a user's bookings/reviews.

-- Körshi database schema (PostgreSQL, 3NF)

DROP TABLE IF EXISTS reviews CASCADE;
DROP TABLE IF EXISTS payments CASCADE;
DROP TABLE IF EXISTS bookings CASCADE;
DROP TABLE IF EXISTS item_copies CASCADE;
DROP TABLE IF EXISTS items CASCADE;
DROP TABLE IF EXISTS categories CASCADE;
DROP TABLE IF EXISTS users CASCADE;

-- Key entity
CREATE TABLE users (
    user_id         BIGSERIAL PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(150) NOT NULL,
    phone           VARCHAR(30),
    role            VARCHAR(20)  NOT NULL CHECK (role IN ('RENTER', 'OWNER', 'ADMIN')),
    locale          VARCHAR(5)   NOT NULL DEFAULT 'en',
    is_blocked      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- Key entity
CREATE TABLE categories (
    category_id     BIGSERIAL PRIMARY KEY,
    name             VARCHAR(100) NOT NULL UNIQUE
);

-- Key entity, owner_id is FK to users (weak dependency on owner)
CREATE TABLE items (
    item_id          BIGSERIAL PRIMARY KEY,
    owner_id         BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    category_id      BIGINT NOT NULL REFERENCES categories(category_id),
    title            VARCHAR(150) NOT NULL,
    description      TEXT,
    price_per_day    NUMERIC(10,2) NOT NULL CHECK (price_per_day >= 0),
    deposit_amount   NUMERIC(10,2) NOT NULL DEFAULT 0,
    image_path       VARCHAR(500),
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Weak entity: identified only via owning item, unique inventory number per item
CREATE TABLE item_copies (
    copy_id          BIGSERIAL PRIMARY KEY,
    item_id          BIGINT NOT NULL REFERENCES items(item_id) ON DELETE CASCADE,
    inventory_number VARCHAR(50) NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
                        CHECK (status IN ('AVAILABLE', 'RESERVED', 'RENTED')),
    UNIQUE (item_id, inventory_number)
);

-- Associative entity between users (renter), item_copies, resolving the booking relationship
CREATE TABLE bookings (
    booking_id       BIGSERIAL PRIMARY KEY,
    renter_id        BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    copy_id          BIGINT NOT NULL REFERENCES item_copies(copy_id) ON DELETE CASCADE,
    start_date       DATE NOT NULL,
    end_date         DATE NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING', 'APPROVED', 'ACTIVE', 'RETURNED', 'CANCELLED')),
    total_price      NUMERIC(10,2) NOT NULL,  -- derived: price_per_day * days, stored for history
    created_at       TIMESTAMP NOT NULL DEFAULT NOW(),
    CHECK (end_date >= start_date)
);

-- Weak entity dependent on bookings (1:1 simulated payment per booking)
CREATE TABLE payments (
    payment_id       BIGSERIAL PRIMARY KEY,
    booking_id       BIGINT NOT NULL UNIQUE REFERENCES bookings(booking_id) ON DELETE CASCADE,
    amount           NUMERIC(10,2) NOT NULL,
    status           VARCHAR(20) NOT NULL DEFAULT 'PENDING'
                        CHECK (status IN ('PENDING', 'PAID', 'REFUNDED')),
    paid_at          TIMESTAMP
);

-- Associative entity between users (renter) and items, derived rating
CREATE TABLE reviews (
    review_id        BIGSERIAL PRIMARY KEY,
    booking_id       BIGINT NOT NULL UNIQUE REFERENCES bookings(booking_id) ON DELETE CASCADE,
    renter_id        BIGINT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    item_id          BIGINT NOT NULL REFERENCES items(item_id) ON DELETE CASCADE,
    rating           SMALLINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment          TEXT,
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_items_category ON items(category_id);
CREATE INDEX idx_items_owner ON items(owner_id);
CREATE INDEX idx_bookings_renter ON bookings(renter_id);
CREATE INDEX idx_bookings_copy ON bookings(copy_id);
CREATE INDEX idx_item_copies_item ON item_copies(item_id);

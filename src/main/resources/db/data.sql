-- Seed data for Körshi

INSERT INTO categories (name) VALUES
    ('Tools'), ('Sports'), ('Electronics'), ('Camping'), ('Kitchen');

-- password for all demo users: "password123" (BCrypt hash, generated offline)
INSERT INTO users (email, password_hash, full_name, phone, role, locale) VALUES
    ('admin@korshi.local', '$2a$10$auTv.N23RvTBvmsTgscd.uxRD6A03trajAMDFKJ50PL.PZMvEj1Cy', 'Admin User', '+10000000000', 'ADMIN', 'en'),
    ('owner@korshi.local', '$2a$10$auTv.N23RvTBvmsTgscd.uxRD6A03trajAMDFKJ50PL.PZMvEj1Cy', 'Olga Owner', '+10000000001', 'OWNER', 'en'),
    ('renter@korshi.local', '$2a$10$auTv.N23RvTBvmsTgscd.uxRD6A03trajAMDFKJ50PL.PZMvEj1Cy', 'Roman Renter', '+10000000002', 'RENTER', 'ru');

INSERT INTO items (owner_id, category_id, title, description, price_per_day, deposit_amount, image_path) VALUES
    (2, 1, 'Electric Drill', 'Bosch electric drill with bits set', 5.00, 20.00, 'https://images.unsplash.com/photo-1572981779307-38b8cabb2407?w=600&h=400&fit=crop'),
    (2, 4, 'Camping Tent (4-person)', 'Waterproof tent, easy setup', 8.00, 30.00, 'https://images.unsplash.com/photo-1504280390367-361c6d9f38f4?w=600&h=400&fit=crop'),
    (2, 2, 'Mountain Bike', 'Trek mountain bike, size M', 12.00, 50.00, 'https://images.unsplash.com/photo-1485965120184-e220f721d03e?w=600&h=400&fit=crop');

INSERT INTO item_copies (item_id, inventory_number, status) VALUES
    (1, 'DRL-001', 'AVAILABLE'),
    (2, 'TNT-001', 'AVAILABLE'),
    (3, 'BIK-001', 'AVAILABLE');

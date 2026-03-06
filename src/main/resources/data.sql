-- Hotel Room Data Seed
-- Inserts sample rooms into the room table on application startup

-- Seed roles (required for user registration)
INSERT IGNORE INTO role (id, name) VALUES
(1, 'ROLE_USER'),
(2, 'ROLE_ADMIN');

-- Seed rooms
INSERT IGNORE INTO room (id, room_type, room_price, is_booked, photo) VALUES
(1,  'Single Room', 1500.00, false, NULL),
(2,  'Single Room', 1500.00, false, NULL),
(3,  'Double Room', 2500.00, false, NULL),
(4,  'Double Room', 2500.00, false, NULL),
(5,  'Deluxe Room', 3500.00, false, NULL),
(6,  'Deluxe Room', 3500.00, false, NULL),
(7,  'Suite',       5000.00, false, NULL),
(8,  'Suite',       5000.00, false, NULL),
(9,  'Family Room', 4000.00, false, NULL),
(10, 'Family Room', 4000.00, false, NULL);


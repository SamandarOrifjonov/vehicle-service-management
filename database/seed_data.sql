-- ============================================================
--  Seed Data — Default users and service types
--  NOTE: Passwords are BCrypt hashed (plain: admin123 / mechanic123)
--  These are auto-inserted by DataInitializer on first startup.
--  This file is for reference only.
-- ============================================================

INSERT INTO users (full_name, email, password, role, active) VALUES
('System Administrator',          'admin@vehicle.uz',       '$2a$10$placeholder_admin_hash',    'ADMIN',    TRUE),
('Akmal Oil Specialist',          'moy@vehicle.uz',         '$2a$10$placeholder_mechanic_hash', 'MECHANIC', TRUE),
('Bobur Brake Specialist',        'tormoz@vehicle.uz',      '$2a$10$placeholder_mechanic_hash', 'MECHANIC', TRUE),
('Davron Diagnostics Specialist', 'diag@vehicle.uz',        '$2a$10$placeholder_mechanic_hash', 'MECHANIC', TRUE),
('Eldor Wheel Specialist',        'gildirak@vehicle.uz',    '$2a$10$placeholder_mechanic_hash', 'MECHANIC', TRUE),
('Farrux AC Specialist',          'kond@vehicle.uz',        '$2a$10$placeholder_mechanic_hash', 'MECHANIC', TRUE)
ON CONFLICT (email) DO NOTHING;

INSERT INTO service_types (name, description, base_price, default_mechanic_id) VALUES
('Oil Change',           'Engine oil and filter replacement',          250000, (SELECT id FROM users WHERE email='moy@vehicle.uz')),
('Brake System Repair',  'Brake pad and disc inspection/replacement',  500000, (SELECT id FROM users WHERE email='tormoz@vehicle.uz')),
('Computer Diagnostics', 'Full electronic diagnostics',                150000, (SELECT id FROM users WHERE email='diag@vehicle.uz')),
('Wheel Balancing',      'Balancing all 4 wheels',                     120000, (SELECT id FROM users WHERE email='gildirak@vehicle.uz')),
('AC Recharge',          'Freon refill and system inspection',         300000, (SELECT id FROM users WHERE email='kond@vehicle.uz'))
ON CONFLICT (name) DO NOTHING;

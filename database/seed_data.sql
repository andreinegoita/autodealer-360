-- Optional sample seed data for PostgreSQL (execute in pgAdmin after first app startup creates tables)

INSERT INTO car_features (code, name, category, extra_price) VALUES
    ('PANORAMIC_ROOF', 'Panoramic Glass Sunroof', 'COMFORT', 1850.00),
    ('ADAPTIVE_CRUISE', 'Adaptive Cruise Control & Lane Assist', 'SAFETY', 1200.00),
    ('PREMIUM_AUDIO', 'Harman Kardon Surround Sound', 'TECHNOLOGY', 950.00),
    ('SPORT_EXHAUST', 'Active Valve Performance Exhaust', 'PERFORMANCE', 2100.00)
ON CONFLICT (code) DO NOTHING;

INSERT INTO car_listings (vin, brand, model, manufacture_year, mileage_km, fuel_type, transmission, horse_power, price, status, created_at) VALUES
    ('WBA3A5C55DF358219', 'BMW', '330e xDrive', 2024, 11200, 'PLUG_IN_HYBRID', 'AUTOMATIC', 292, 47900.00, 'AVAILABLE', NOW()),
    ('WAUZZZF49NA012345', 'Audi', 'A4 Avant 40 TFSI', 2023, 24500, 'PETROL', 'AUTOMATIC', 204, 36500.00, 'AVAILABLE', NOW()),
    ('WP0ZZZ99ZTS123456', 'Porsche', 'Taycan 4S', 2025, 3200, 'ELECTRIC', 'AUTOMATIC', 598, 112000.00, 'AVAILABLE', NOW()),
    ('W1K2060461F012345', 'Mercedes-Benz', 'C 300d AMG Line', 2024, 15800, 'DIESEL', 'AUTOMATIC', 265, 53400.00, 'AVAILABLE', NOW())
ON CONFLICT (vin) DO NOTHING;

INSERT INTO customers (first_name, last_name, email, phone, driver_license_number, created_at) VALUES
    ('Andrei', 'Popescu', 'andrei.popescu@example.ro', '+40722111222', 'RO-1234567', NOW()),
    ('Elena', 'Marinescu', 'elena.marinescu@example.ro', '+40744333444', 'B00987654', NOW())
ON CONFLICT (email) DO NOTHING;

INSERT INTO sales_advisors (full_name, employee_code, email, department, commission_rate, active) VALUES
    ('Mihai Ionescu', 'ADV-001', 'mihai.ionescu@autodealer360.ro', 'LUXURY', 3.50, true),
    ('Cristina Dumitrescu', 'ADV-002', 'cristina.dumitrescu@autodealer360.ro', 'ELECTRIC', 4.00, true)
ON CONFLICT (employee_code) DO NOTHING;

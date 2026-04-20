INSERT INTO users (id, first_name, last_name, email, password_hash, role, created_at, updated_at)
SELECT
    '11111111-1111-1111-1111-111111111111',
    'Demo',
    'User',
    'demo.user@example.com',
    '$2y$12$QjKlvpheCi52c6Fy1ZjVcOPtGEwSKzDDuHlz30cdt4IJhdYQtNZfa',
    'USER',
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE LOWER(email) = LOWER('demo.user@example.com')
);

INSERT INTO users (id, first_name, last_name, email, password_hash, role, created_at, updated_at)
SELECT
    '22222222-2222-2222-2222-222222222222',
    'Admin',
    'User',
    'admin@example.com',
    '$2y$12$qJjP6LVMMjpOkinEmR6CneiuKODx8C5iPIM5W8v0JxGeEBwi1/uuO',
    'ADMIN',
    NOW(),
    NOW()
WHERE NOT EXISTS (
    SELECT 1 FROM users WHERE LOWER(email) = LOWER('admin@example.com')
);

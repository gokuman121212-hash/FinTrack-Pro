INSERT INTO usuarios_sistema (username, password_hash, rol, activo)
SELECT 'admin@fintrack.io', '$2a$10$zRjZhnvAQkVPFs6MUosL6uyA7XE0G38jMt5nxRUfEq68WutbwOfrW', 'ADMIN', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuarios_sistema WHERE username = 'admin@fintrack.io');

INSERT INTO usuarios_sistema (username, password_hash, rol, activo)
SELECT 'finanzas@fintrack.io', '$2a$10$TKaKufAU/Hxu9OZUgN4x1eJ96vn0COY.U9izRoT9hnK41akWnyLz2', 'FINANCIERO', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuarios_sistema WHERE username = 'finanzas@fintrack.io');

INSERT INTO usuarios_sistema (username, password_hash, rol, activo)
SELECT 'empleado@fintrack.io', '$2a$10$KKb8GHie4inejyiiTADltOCpFREjNomM0qKQ7oorzLuit1bhQrL8G', 'EMPLEADO', TRUE
WHERE NOT EXISTS (SELECT 1 FROM usuarios_sistema WHERE username = 'empleado@fintrack.io');

INSERT INTO usuarios_cuenta (email, nombre, password_hash, rol, proveedor, creado_en)
SELECT 'admin@fintrack.io', 'Cristhian Flores (Admin)', '$2a$10$zRjZhnvAQkVPFs6MUosL6uyA7XE0G38jMt5nxRUfEq68WutbwOfrW', 'ADMIN', 'LOCAL', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM usuarios_cuenta WHERE LOWER(email) = 'admin@fintrack.io');

INSERT INTO usuarios_cuenta (email, nombre, password_hash, rol, proveedor, creado_en)
SELECT 'finanzas@fintrack.io', 'Analista Financiero', '$2a$10$TKaKufAU/Hxu9OZUgN4x1eJ96vn0COY.U9izRoT9hnK41akWnyLz2', 'FINANCIERO', 'LOCAL', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM usuarios_cuenta WHERE LOWER(email) = 'finanzas@fintrack.io');

INSERT INTO usuarios_cuenta (email, nombre, password_hash, rol, proveedor, creado_en)
SELECT 'empleado@fintrack.io', 'Colaborador Operaciones', '$2a$10$KKb8GHie4inejyiiTADltOCpFREjNomM0qKQ7oorzLuit1bhQrL8G', 'EMPLEADO', 'LOCAL', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM usuarios_cuenta WHERE LOWER(email) = 'empleado@fintrack.io');
-- Script de inicialización para SuperMarkets Nova
-- Ejecutar después de que Hibernate cree las tablas

-- Limpiar datos existentes (opcional)
-- TRUNCATE TABLE sale_details, sales, products, branches RESTART IDENTITY CASCADE;

-- Insertar sucursales
INSERT INTO branches (name, address, phone, active) VALUES
('Sucursal Zona 10', 'Blvd. Los Próceres 15-20, Zona 10', '2234-5678', true),
('Sucursal Carretera', 'Calzada Roosevelt 25-30, Zona 11', '2345-6789', true),
('Sucursal Centro', 'Av. Elena 10-50, Zona 1', '2456-7890', true);

-- Insertar productos
INSERT INTO products (name, price, category, barcode, active) VALUES
('Leche Entera 1L', 12.50, 'Lácteos', '7501234567890', true),
('Pan Blanco', 8.00, 'Panadería', '7501234567891', true),
('Arroz 1kg', 15.00, 'Granos', '7501234567892', true),
('Frijol Negro 1kg', 18.00, 'Granos', '7501234567893', true),
('Aceite Vegetal 1L', 25.00, 'Aceites', '7501234567894', true),
('Azúcar 1kg', 10.00, 'Endulzantes', '7501234567895', true),
('Huevos 12 unidades', 22.00, 'Lácteos', '7501234567896', true),
('Pasta 500g', 12.00, 'Granos', '7501234567897', true),
('Tomate 1kg', 8.50, 'Verduras', '7501234567898', true),
('Cebolla 1kg', 7.00, 'Verduras', '7501234567899', true);

-- Nota: Las ventas se deben crear a través de la API para que se calculen correctamente los totales

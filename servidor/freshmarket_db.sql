-- =========================================================
-- FreshMarket - Base de datos MySQL
-- Importar este archivo desde phpMyAdmin (XAMPP)
-- =========================================================

CREATE DATABASE IF NOT EXISTS freshmarket_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE freshmarket_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS lineas_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS productos;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. Catalogo de productos
CREATE TABLE productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    categoria VARCHAR(50) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    imagen_url VARCHAR(255),
    CONSTRAINT chk_productos_precio CHECK (precio >= 0),
    CONSTRAINT chk_productos_stock CHECK (stock >= 0)
) ENGINE=InnoDB;

-- 2. Cabecera de pedidos
CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_nombre VARCHAR(100) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    fecha_pedido DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_pedidos_total CHECK (total >= 0)
) ENGINE=InnoDB;

-- 3. Lineas/detalle de cada pedido
CREATE TABLE lineas_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pedido_id INT NOT NULL,
    producto_id INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_lineas_pedido_pedido
        FOREIGN KEY (pedido_id) REFERENCES pedidos(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_lineas_pedido_producto
        FOREIGN KEY (producto_id) REFERENCES productos(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_lineas_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_lineas_precio CHECK (precio_unitario >= 0)
) ENGINE=InnoDB;

CREATE INDEX idx_lineas_pedido_pedido_id ON lineas_pedido(pedido_id);
CREATE INDEX idx_lineas_pedido_producto_id ON lineas_pedido(producto_id);
CREATE INDEX idx_pedidos_fecha ON pedidos(fecha_pedido);

-- Productos de ejemplo (15 articulos)
INSERT INTO productos (nombre, descripcion, categoria, precio, stock, imagen_url) VALUES
('Leche entera 1 L', 'Leche entera UHT.', 'Lacteos', 1.15, 42, 'https://images.unsplash.com/photo-1563636619-e9143da7973b?w=600'),
('Leche semidesnatada 1 L', 'Leche semidesnatada UHT.', 'Lacteos', 1.09, 35, 'https://images.unsplash.com/photo-1563636619-e9143da7973b?w=600'),
('Yogur natural pack 4', 'Pack de cuatro yogures naturales.', 'Lacteos', 1.49, 28, 'https://images.unsplash.com/photo-1488477181946-6428a0291777?w=600'),
('Queso curado 250 g', 'Queso curado en porciones.', 'Lacteos', 3.25, 16, 'https://images.unsplash.com/photo-1486297678162-eb2a19b0a32d?w=600'),
('Manzanas rojas 1 kg', 'Manzanas rojas frescas.', 'Fruteria', 2.10, 30, 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=600'),
('Platanos 1 kg', 'Platanos de temporada.', 'Fruteria', 1.79, 24, 'https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=600'),
('Aguacate Hass unidad', 'Aguacate Hass listo para consumir.', 'Fruteria', 1.35, 18, 'https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=600'),
('Tomates 1 kg', 'Tomates frescos para ensalada.', 'Fruteria', 2.25, 22, 'https://images.unsplash.com/photo-1546094096-0df4bcaaa337?w=600'),
('Barra de pan', 'Barra de pan de trigo.', 'Panaderia', 0.85, 50, 'https://images.unsplash.com/photo-1509440159596-0249088772ff?w=600'),
('Croissant unidad', 'Croissant de mantequilla.', 'Panaderia', 1.10, 20, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=600'),
('Agua mineral 1.5 L', 'Agua mineral natural.', 'Bebidas', 0.65, 60, 'https://images.unsplash.com/photo-1602143407151-7111542de6e8?w=600'),
('Zumo de naranja 1 L', 'Zumo de naranja.', 'Bebidas', 2.05, 19, 'https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=600'),
('Arroz redondo 1 kg', 'Arroz redondo de grano medio.', 'Despensa', 1.45, 40, 'https://images.unsplash.com/photo-1586201375761-83865001e31c?w=600'),
('Pasta espagueti 500 g', 'Pasta de trigo duro.', 'Despensa', 1.20, 33, 'https://images.unsplash.com/photo-1551462147-ff29053bfc14?w=600'),
('Aceite de oliva 1 L', 'Aceite de oliva.', 'Despensa', 8.90, 12, 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=600');

-- Nota: pedidos y lineas_pedido empiezan vacias.
-- Se rellenaran cuando la app envie pedidos a crear_pedido.php.

-- ============================================================
-- SISTEMA DE GESTIÓN - Nicolas Kennedy
-- Base de Datos MySQL
-- ============================================================

CREATE DATABASE IF NOT EXISTS gestion_nk CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE gestion_nk;

-- ── USUARIOS / ROLES ──────────────────────────────────────
CREATE TABLE roles (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  nombre    VARCHAR(50) NOT NULL UNIQUE,
  descripcion VARCHAR(200)
);

CREATE TABLE usuarios (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  nombre       VARCHAR(100) NOT NULL,
  email        VARCHAR(150) NOT NULL UNIQUE,
  password     VARCHAR(255) NOT NULL,   -- BCrypt hash
  rol_id       INT NOT NULL DEFAULT 2,
  activo       TINYINT(1) DEFAULT 1,
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (rol_id) REFERENCES roles(id)
);

-- ── CLIENTES ──────────────────────────────────────────────
CREATE TABLE clientes (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  nombre       VARCHAR(150) NOT NULL,
  email        VARCHAR(150),
  telefono     VARCHAR(30),
  direccion    TEXT,
  activo       TINYINT(1) DEFAULT 1,
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ── INVENTARIO ────────────────────────────────────────────
CREATE TABLE categorias (
  id     INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE productos (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  nombre       VARCHAR(200) NOT NULL,
  descripcion  TEXT,
  categoria_id INT,
  precio       DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  stock        INT NOT NULL DEFAULT 0,
  stock_minimo INT NOT NULL DEFAULT 5,
  activo       TINYINT(1) DEFAULT 1,
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (categoria_id) REFERENCES categorias(id)
);

-- ── VENTAS ────────────────────────────────────────────────
CREATE TABLE ventas (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  cliente_id   INT,
  usuario_id   INT,
  total        DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  estado       ENUM('pendiente','completada','anulada') DEFAULT 'completada',
  observacion  TEXT,
  created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (cliente_id) REFERENCES clientes(id),
  FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE venta_detalle (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  venta_id    INT NOT NULL,
  producto_id INT NOT NULL,
  cantidad    INT NOT NULL,
  precio_unit DECIMAL(10,2) NOT NULL,
  subtotal    DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (venta_id)    REFERENCES ventas(id) ON DELETE CASCADE,
  FOREIGN KEY (producto_id) REFERENCES productos(id)
);

-- ── DATOS INICIALES ───────────────────────────────────────
INSERT INTO roles (nombre, descripcion) VALUES
  ('admin',    'Acceso total al sistema'),
  ('empleado', 'Acceso limitado a ventas e inventario');

-- Password: admin123 (BCrypt)
INSERT INTO usuarios (nombre, email, password, rol_id) VALUES
  ('Nicolas Kennedy', 'admin@gestion.com',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhy1', 1),
  ('Empleado Demo',   'empleado@gestion.com',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhy1', 2);

INSERT INTO categorias (nombre) VALUES
  ('Electrónica'), ('Ropa'), ('Alimentos'), ('Herramientas'), ('Otros');

INSERT INTO clientes (nombre, email, telefono, direccion) VALUES
  ('Juan Pérez',    'juan@email.com',   '300-111-2222', 'Cali, Colombia'),
  ('María López',   'maria@email.com',  '310-333-4444', 'Bogotá, Colombia'),
  ('Carlos Ruiz',   'carlos@email.com', '320-555-6666', 'Medellín, Colombia');

INSERT INTO productos (nombre, descripcion, categoria_id, precio, stock, stock_minimo) VALUES
  ('Laptop HP 15"',      'Laptop HP Core i5, 8GB RAM, 256GB SSD',  1,  1800000, 10, 3),
  ('Mouse Inalámbrico',  'Mouse óptico inalámbrico USB',            1,    45000, 30, 5),
  ('Teclado Mecánico',   'Teclado mecánico RGB USB',                1,   120000, 15, 3),
  ('Camiseta Polo',      'Camiseta polo talla M',                   2,    35000, 50, 10),
  ('Pantalón Jean',      'Jean slim fit talla 32',                  2,    85000, 20, 5),
  ('Arroz 1kg',          'Arroz blanco premium 1 kilogramo',        3,     3500, 100,20),
  ('Aceite 1L',          'Aceite vegetal 1 litro',                  3,     8000, 80, 15),
  ('Destornillador Set', 'Set 12 destornilladores',                 4,    22000, 25, 5);

INSERT INTO ventas (cliente_id, usuario_id, total, estado) VALUES
  (1, 1, 1845000, 'completada'),
  (2, 2,   85000, 'completada'),
  (3, 1,   11500, 'completada');

INSERT INTO venta_detalle (venta_id, producto_id, cantidad, precio_unit, subtotal) VALUES
  (1, 1, 1, 1800000, 1800000),
  (1, 2, 1,   45000,   45000),
  (2, 5, 1,   85000,   85000),
  (3, 6, 2,    3500,    7000),
  (3, 7, 1,    8000,    8000);

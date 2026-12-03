-- =============================================================
-- MODELO FÍSICO MYSQL 8.0 - SISTEMA ECOMMERCE PRO
-- Adaptado del Informe de Análisis y Diseño de Sistemas (3er Avance)
-- =============================================================

CREATE DATABASE IF NOT EXISTS ecommerce_pro
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE ecommerce_pro;

-- 1. Tabla: clientes
CREATE TABLE IF NOT EXISTS clientes (
    id_cliente      BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(120) NOT NULL,
    email           VARCHAR(160) NOT NULL UNIQUE,
    telefono        VARCHAR(40),
    fecha_registro  DATE NOT NULL DEFAULT (CURRENT_DATE)
) ENGINE=InnoDB;

-- 2. Tabla: roles
CREATE TABLE IF NOT EXISTS roles (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre  VARCHAR(40) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- 3. Tabla: usuarios
CREATE TABLE IF NOT EXISTS usuarios (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario  VARCHAR(80) NOT NULL UNIQUE,
    contrasena      VARCHAR(255) NOT NULL,
    habilitado      BOOLEAN NOT NULL DEFAULT TRUE,
    cliente_id      BIGINT UNIQUE,
    CONSTRAINT fk_usuarios_cliente FOREIGN KEY (cliente_id)
        REFERENCES clientes(id_cliente) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 4. Tabla intermedia: usuarios_roles (N:M)
CREATE TABLE IF NOT EXISTS usuarios_roles (
    usuario_id  BIGINT NOT NULL,
    rol_id      BIGINT NOT NULL,
    PRIMARY KEY (usuario_id, rol_id),
    CONSTRAINT fk_ur_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios(id) ON DELETE CASCADE,
    CONSTRAINT fk_ur_rol FOREIGN KEY (rol_id)
        REFERENCES roles(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. Tabla: productos
CREATE TABLE IF NOT EXISTS productos (
    id_producto     BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(140) NOT NULL,
    descripcion     VARCHAR(500),
    categoria       VARCHAR(100) NOT NULL,
    precio          DECIMAL(12, 2) NOT NULL CHECK (precio >= 0.01),
    stock           INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    stock_minimo    INT NOT NULL DEFAULT 5 CHECK (stock_minimo >= 0),
    imagen_url      TEXT
) ENGINE=InnoDB;

-- 6. Tabla: pedidos
CREATE TABLE IF NOT EXISTS pedidos (
    id_pedido       BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente      BIGINT NOT NULL,
    fecha_pedido    DATE NOT NULL DEFAULT (CURRENT_DATE),
    estado          VARCHAR(30) NOT NULL DEFAULT 'CONFIRMADO',
    total           DECIMAL(14, 2) NOT NULL DEFAULT 0.00,
    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 7. Tabla: detalle_pedido
CREATE TABLE IF NOT EXISTS detalle_pedido (
    id_detalle      BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pedido       BIGINT NOT NULL,
    id_producto     BIGINT NOT NULL,
    cantidad        INT NOT NULL CHECK (cantidad >= 1 AND cantidad <= 9999),
    subtotal        DECIMAL(14, 2) NOT NULL CHECK (subtotal >= 0),
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido)
        REFERENCES pedidos(id_pedido) ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
        REFERENCES productos(id_producto) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 8. Tabla: clientes_info (Preferencias del cliente)
CREATE TABLE IF NOT EXISTS clientes_info (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_cliente          BIGINT NOT NULL UNIQUE,
    idioma              VARCHAR(40) DEFAULT 'Español',
    metodo_pago         VARCHAR(60) DEFAULT 'Tarjeta de Crédito',
    notif_email         BOOLEAN NOT NULL DEFAULT TRUE,
    notif_sms           BOOLEAN NOT NULL DEFAULT FALSE,
    notif_promociones   BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_cliente_info_cliente FOREIGN KEY (id_cliente)
        REFERENCES clientes(id_cliente) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. Tabla: comentarios (Reseñas y comentarios del cliente)
CREATE TABLE IF NOT EXISTS comentarios (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    cliente_info_id     BIGINT NOT NULL,
    texto               VARCHAR(600) NOT NULL,
    fecha               DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comentario_cliente_info FOREIGN KEY (cliente_info_id)
        REFERENCES clientes_info(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- Índices para optimización de consultas frecuentes
CREATE INDEX idx_pedidos_cliente ON pedidos(id_cliente);
CREATE INDEX idx_detalle_pedido ON detalle_pedido(id_pedido);
CREATE INDEX idx_detalle_producto ON detalle_pedido(id_producto);
CREATE INDEX idx_usuarios_username ON usuarios(nombre_usuario);
CREATE INDEX idx_productos_categoria ON productos(categoria);

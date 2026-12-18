-- =====================================================================
-- Kiosko El Paradero - Base de datos (MySQL 8 / XAMPP)
-- Crea la base de datos kiosko, sus tablas y datos iniciales ficticios.
-- =====================================================================

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS kiosko;
CREATE DATABASE kiosko CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE kiosko;

-- Catálogo de tipos de producto
CREATE TABLE tipo_producto (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_producto PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_producto_descripcion UNIQUE (descripcion)
);

-- Proveedores (un proveedor entrega muchos productos)
CREATE TABLE proveedor (
    rut       VARCHAR(10)  NOT NULL,
    nombre    VARCHAR(80)  NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    CONSTRAINT pk_proveedor PRIMARY KEY (rut)
);

-- Productos.
-- volumen_ml y envase se usan solo para Bebida;
-- peso_gramos y categoria solo para Golosina; subtipo solo para Lácteo;
-- fecha_vencimiento para Golosina y Lácteo.
CREATE TABLE producto (
    codigo             CHAR(8)      NOT NULL,
    id_tipo            INT          NOT NULL,
    nombre             VARCHAR(80)  NOT NULL,
    marca              VARCHAR(60)  NOT NULL,
    costo              INT          NOT NULL,
    stock              INT          NOT NULL,
    estado             VARCHAR(10)  NOT NULL,
    rut_proveedor      VARCHAR(10)  NOT NULL,
    volumen_ml         INT          NULL,
    envase             VARCHAR(20)  NULL,
    peso_gramos        INT          NULL,
    categoria          VARCHAR(10)  NULL,
    subtipo            VARCHAR(10)  NULL,
    fecha_vencimiento  DATE         NULL,
    CONSTRAINT pk_producto PRIMARY KEY (codigo),
    CONSTRAINT fk_producto_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_producto (id_tipo),
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (rut_proveedor) REFERENCES proveedor (rut),
    CONSTRAINT ck_producto_costo CHECK (costo BETWEEN 100 AND 20000),
    CONSTRAINT ck_producto_stock CHECK (stock BETWEEN 0 AND 500),
    CONSTRAINT ck_producto_estado CHECK (estado IN ('Pedido', 'Recibido', 'En venta', 'Agotado')),
    CONSTRAINT ck_producto_volumen CHECK (volumen_ml BETWEEN 200 AND 3000),
    CONSTRAINT ck_producto_peso CHECK (peso_gramos BETWEEN 10 AND 1000)
);

-- Datos iniciales
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (1, 'Bebida');
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (2, 'Golosina');
INSERT INTO tipo_producto (id_tipo, descripcion) VALUES (3, 'Lácteo');

INSERT INTO proveedor (rut, nombre, telefono) VALUES ('76123456-7', 'Distribuidora Los Aromos', '912345678');
INSERT INTO proveedor (rut, nombre, telefono) VALUES ('77654321-K', 'Comercial Río Claro', '987654321');
INSERT INTO proveedor (rut, nombre, telefono) VALUES ('78111222-3', 'Lácteos del Sur', '955566677');

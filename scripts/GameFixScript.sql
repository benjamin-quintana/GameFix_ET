-- =====================================================================
-- GameFix - Base de datos (MySQL 8)
-- Modelo relacional con tablas catálogo e herencia en tabla única.
-- =====================================================================

DROP DATABASE IF EXISTS gamefix;
CREATE DATABASE gamefix CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE gamefix;

-- 1. Tabla de clientes (entidad relacionada 1 a N)
CREATE TABLE cliente (
    rut       VARCHAR(12)  NOT NULL,
    nombre    VARCHAR(60)  NOT NULL,
    telefono  CHAR(9)      NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut)
);

-- 2. Catálogo de tipos de dispositivo (coincide con los IDs del enum TipoDispositivo)
CREATE TABLE tipo_dispositivo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_tipo_dispositivo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_dispositivo_desc UNIQUE (descripcion)
);

-- 3. Catálogo de estados de reparación (coincide con los IDs del enum EstadoReparacion)
CREATE TABLE estado_reparacion (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(30)  NOT NULL,
    CONSTRAINT pk_estado_reparacion PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_reparacion_desc UNIQUE (descripcion)
);

-- 4. Tabla principal de dispositivos (datos comunes + columnas propias por subclase)
CREATE TABLE dispositivo (
    codigo               VARCHAR(9)    NOT NULL,
    id_tipo              INT           NOT NULL,
    id_estado            INT           NOT NULL,
    rut_cliente          VARCHAR(12)   NOT NULL,
    marca                VARCHAR(30)   NOT NULL,
    modelo               VARCHAR(40)   NOT NULL,
    anio_fabricacion     INT           NOT NULL,
    peso                 DECIMAL(5,2)  NOT NULL,
    cobertura_adicional  TINYINT(1)    NOT NULL DEFAULT 0,
    garantia_extendida   TINYINT(1)    NOT NULL DEFAULT 0,
    -- Columnas propias de Consola
    almacenamiento_gb    INT           NULL,
    control_original     TINYINT(1)    NULL,
    -- Columnas propias de PCGamer
    ram_gb               INT           NULL,
    gpu_ram_gb           INT           NULL,
    CONSTRAINT pk_dispositivo PRIMARY KEY (codigo),
    CONSTRAINT fk_dispositivo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_dispositivo (id_tipo),
    CONSTRAINT fk_dispositivo_estado FOREIGN KEY (id_estado) REFERENCES estado_reparacion (id_estado),
    CONSTRAINT fk_dispositivo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT ck_dispositivo_anio CHECK (anio_fabricacion >= 2000),
    CONSTRAINT ck_dispositivo_peso CHECK (peso > 0 AND peso <= 30),
    CONSTRAINT ck_dispositivo_almacenamiento CHECK (almacenamiento_gb IS NULL OR almacenamiento_gb BETWEEN 256 AND 2000),
    CONSTRAINT ck_dispositivo_ram CHECK (ram_gb IS NULL OR ram_gb BETWEEN 8 AND 128),
    CONSTRAINT ck_dispositivo_gpu CHECK (gpu_ram_gb IS NULL OR gpu_ram_gb BETWEEN 2 AND 24)
);

-- Carga inicial de catálogos
INSERT INTO tipo_dispositivo (id_tipo, descripcion) VALUES
    (1, 'Consola'),
    (2, 'PC Gamer');

INSERT INTO estado_reparacion (id_estado, descripcion) VALUES
    (1, 'Recibido'),
    (2, 'Diagnosticado'),
    (3, 'En reparación'),
    (4, 'Reparado'),
    (5, 'Entregado');

-- Datos ficticios de prueba (según caso C8)
INSERT INTO cliente (rut, nombre, telefono) VALUES
    ('12345678-9', 'Carlos Ramírez', '912345678'),
    ('11111111-1', 'Diego Morales', '923456789');

INSERT INTO dispositivo (
    codigo, id_tipo, id_estado, rut_cliente, marca, modelo,
    anio_fabricacion, peso, cobertura_adicional, garantia_extendida,
    almacenamiento_gb, control_original, ram_gb, gpu_ram_gb
) VALUES
    ('GF-C-0001', 1, 1, '12345678-9', 'Sony', 'PlayStation 5', 2023, 4.50, 1, 0, 825, 1, NULL, NULL),
    ('GF-P-0001', 2, 1, '11111111-1', 'ASUS', 'ROG Strix G16', 2025, 2.50, 1, 0, NULL, NULL, 32, 8);
-- ---------------------------------------------------------------------------
-- Biblioteca Digital - Script de base de datos (MySQL 8)
-- Evidencia GA7-220501096-AA2-EV01: Codificación de módulos del software.
--
-- Las tablas siguen el diagrama de clases (GA4-220501095-AA2-EV04):
--   Libro   -> tabla libro   (isbn, titulo, autor, estado)
--   Usuario -> tabla usuario (hereda id, nombre, email de Persona;
--                             tipoMembresia, maxPrestamos)
-- Se agregan los datos que ya usa el sitio web (colores de portada,
-- valoración) y la contraseña cifrada que pide la pantalla de Registro.
--
-- Ejecutar completo en MySQL Workbench (rayo) o con:
--     mysql -u root -p < sql/biblioteca_digital.sql
-- ---------------------------------------------------------------------------

DROP DATABASE IF EXISTS biblioteca_digital;
CREATE DATABASE biblioteca_digital
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_spanish_ci;

USE biblioteca_digital;

-- Catálogo de libros.
CREATE TABLE libro (
    id_libro        INT          NOT NULL AUTO_INCREMENT,
    isbn            VARCHAR(17)  NULL,
    titulo          VARCHAR(150) NOT NULL,
    autor           VARCHAR(100) NOT NULL,
    estado          VARCHAR(15)  NOT NULL DEFAULT 'Disponible',
    color_portada_a CHAR(7)      NOT NULL DEFAULT '#555555',
    color_portada_b CHAR(7)      NOT NULL DEFAULT '#777777',
    valoracion      TINYINT      NOT NULL DEFAULT 3,
    fecha_registro  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_libro PRIMARY KEY (id_libro),
    CONSTRAINT uq_libro_isbn UNIQUE (isbn),
    CONSTRAINT ck_libro_estado CHECK (estado IN ('Disponible', 'Prestado', 'No disponible')),
    CONSTRAINT ck_libro_valoracion CHECK (valoracion BETWEEN 1 AND 5)
);

-- Lectores registrados. La contraseña nunca se guarda en texto plano:
-- se guarda su resumen SHA-256 con una sal aleatoria.
CREATE TABLE usuario (
    id_usuario     INT          NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    email          VARCHAR(120) NOT NULL,
    tipo_membresia VARCHAR(10)  NOT NULL DEFAULT 'Básica',
    max_prestamos  TINYINT      NOT NULL DEFAULT 3,
    clave_hash     CHAR(64)     NOT NULL,
    clave_sal      CHAR(32)     NOT NULL,
    fecha_registro TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_usuario PRIMARY KEY (id_usuario),
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_membresia CHECK (tipo_membresia IN ('Básica', 'Premium')),
    CONSTRAINT ck_usuario_max_prestamos CHECK (max_prestamos BETWEEN 0 AND 20)
);

-- Datos iniciales: los mismos 10 libros del sitio publicado. El ISBN
-- queda vacío porque son obras de dominio público con muchas ediciones.
INSERT INTO libro (titulo, autor, color_portada_a, color_portada_b, valoracion) VALUES
    ('Don Quijote de la Mancha',  'Miguel de Cervantes',    '#7A4A22', '#A66F35', 5),
    ('La Metamorfosis',           'Franz Kafka',            '#3B3B3B', '#5C5C5C', 5),
    ('Orgullo y prejuicio',       'Jane Austen',            '#6B3F52', '#93607B', 5),
    ('Frankenstein',              'Mary Shelley',           '#2E4034', '#46614F', 4),
    ('Crimen y castigo',          'Fiódor Dostoyevski',     '#4A2E2E', '#6E4444', 5),
    ('La isla del tesoro',        'Robert Louis Stevenson', '#1F5C63', '#2E8791', 4),
    ('El retrato de Dorian Gray', 'Oscar Wilde',            '#4B3B63', '#6E5590', 4),
    ('Cumbres Borrascosas',       'Emily Brontë',           '#33465A', '#4C6478', 4),
    ('El proceso',                'Franz Kafka',            '#4A4238', '#6B5F4F', 4),
    ('El castillo',               'Franz Kafka',            '#38424A', '#55636E', 3);

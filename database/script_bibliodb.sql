DROP DATABASE IF EXISTS Biblio_DB;
CREATE DATABASE Biblio_DB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE Biblio_DB;

CREATE TABLE miembro (
                         rut VARCHAR(12) NOT NULL,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono VARCHAR(15) NOT NULL,
                         email VARCHAR(100) NOT NULL,
                         PRIMARY KEY (rut)
);

CREATE TABLE material_bibliografico (
                                        codigo           VARCHAR(8) NOT NULL,
                                        tipo_material ENUM('LIBRO', 'REVISTA') NOT NULL,
                                        titulo           VARCHAR(150) NOT NULL,
                                        autor            VARCHAR(100) NOT NULL,
                                        anio_publicacion INT NOT NULL,
                                        estado ENUM('DISPONIBLE', 'PRESTADO', 'EN_RESTAURACION', 'RETIRADO') NOT NULL DEFAULT 'DISPONIBLE',
                                        rut_miembro      VARCHAR(12) NULL,

                                        -- Stats de LIBRO
                                        isbn             VARCHAR(20) NULL,
                                        numero_paginas   INT NULL,
                                        genero           VARCHAR(30) NULL,
                                        -- Stats de REVISTA
                                        numero_edicion   INT NULL,
                                        periodicidad     VARCHAR(20) NULL,

                                        PRIMARY KEY (codigo),
                                        CONSTRAINT fk_material_miembro
                                            FOREIGN KEY (rut_miembro) REFERENCES miembro(rut)
                                                ON UPDATE CASCADE
                                                ON DELETE SET NULL
);


-- POBLADO INICIAL DE TABLAS
INSERT INTO miembro (rut, nombre_completo, telefono, email)
VALUES
('18452910-3', 'Camila Rojas Soto', '987654321', 'camila.rojas@bibliodb.cl'),
('19384721-K', 'Matías Valenzuela Pino', '912345678', 'matias.valenzuela@bibliodb.cl'),
('17654321-8', 'Fernanda Muñoz Castro', '956781234', 'fernanda.munoz@bibliodb.cl');

INSERT INTO material_bibliografico (
    codigo, tipo_material, titulo, autor, anio_publicacion, estado, rut_miembro,
    isbn, numero_paginas, genero, numero_edicion, periodicidad
) VALUES
    ('LIB-0001', 'LIBRO', 'Clean Code', 'Robert C. Martin', 2008, 'PRESTADO', '18452910-3',
'9780132350884', 464, 'TECNICO', NULL, NULL),

    ('LIB-0002', 'LIBRO', 'Cien años de soledad', 'Gabriel García Márquez', 1967, 'DISPONIBLE', NULL,
'9780307474728', 471, 'NOVELA', NULL, NULL),

      ('LIB-0003', 'LIBRO', 'Sapiens: De animales a dioses', 'Yuval Noah Harari', 2011, 'EN_RESTAURACION', '19384721-K',
'9788499926223', 496, 'HISTORIA', NULL, NULL),

    ('REV-0001', 'REVISTA', 'National Geographic Ciencia', 'Varios Autores', 2025, 'DISPONIBLE', NULL,
NULL, NULL, NULL, 142, 'MENSUAL'),

    ('REV-0002', 'REVISTA', 'Revista Chilena de Ingeniería', 'Universidad de Tarapacá', 2026, 'PRESTADO', '17654321-8',
NULL, NULL, NULL, 34, 'TRIMESTRAL');
-- Crear base de datos
CREATE DATABASE IF NOT EXISTS tutorvirtual
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

USE tutorvirtual;

-- =========================
-- TABLA: documentos
-- =========================
CREATE TABLE documentos (
    id INT NOT NULL AUTO_INCREMENT,
    nombre_archivo VARCHAR(255) NOT NULL,
    tamaño_archivo FLOAT NOT NULL,
    categoria VARCHAR(255) NOT NULL,
    fecha_subida DATE NOT NULL,
    ruta_archivo VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

INSERT INTO documentos 
(nombre_archivo, tamaño_archivo, categoria, fecha_subida, ruta_archivo)
VALUES
('1766184793571_DGI - IES- Carta Compromiso P26 (2).pdf', 0.0835199, 'General', '2025-12-19', 'uploads/documentos/1766184793571_DGI - IES- Carta Compromiso P26 (2).pdf'),
('1766175147354_EJERCICIO DE REEMPLAZO DE PAGINAS EN MEMORIA VIRTUAL.pdf', 0.132552, 'General', '2025-12-19', 'uploads/documentos/1766175147354_EJERCICIO DE REEMPLAZO DE PAGINAS EN MEMORIA VIRTUAL.pdf'),
('1766184728090_EjemploDocumentacion.pdf', 0.47901, 'General', '2025-12-19', 'uploads/documentos/1766184728090_EjemploDocumentacion.pdf');

-- =========================
-- TABLA: registro_usuarios
-- =========================
CREATE TABLE registro_usuarios (
    id INT NOT NULL AUTO_INCREMENT,
    apellidos_nombres VARCHAR(255) NOT NULL,
    nombre_usuario VARCHAR(255) NOT NULL,
    correo VARCHAR(255) NOT NULL,
    contraseña VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (nombre_usuario),
    UNIQUE (correo)
) ENGINE=InnoDB;

INSERT INTO registro_usuarios 
(apellidos_nombres, nombre_usuario, correo, contraseña)
VALUES
('Deyli Jara', 'Deyli', 'deyli@gmail.com', '123456'),
('moises', 'moises', '222169@unamba.edu.pe', 'moises');

-- =========================
-- TABLA: usuarios
-- =========================
CREATE TABLE usuarios (
    id INT NOT NULL AUTO_INCREMENT,
    nombre_usuario VARCHAR(255),
    contraseña VARCHAR(255) NOT NULL,
    registro_usuario_id INT,
    PRIMARY KEY (id),
    UNIQUE (nombre_usuario),
    CONSTRAINT fk_usuario_registro
        FOREIGN KEY (registro_usuario_id)
        REFERENCES registro_usuarios(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;

INSERT INTO usuarios 
(nombre_usuario, contraseña, registro_usuario_id)
VALUES
('maria', '123456', NULL),
('Deyli', '$2a$10$7.cGsRfA8kFHOrBx3wyuCeJEIIPZIq2dtrJFM.DzN24vRWqJouywC', NULL),
('moises', '$2a$10$9SudTXagHO5/5k9cLCIn7uxUtcwbluofJ6mKRQsa0HaTPzWMSCTnG', NULL);

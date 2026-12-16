DROP DATABASE IF EXISTS gamelibrary;
CREATE DATABASE gamelibrary CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE gamelibrary;

CREATE TABLE jugador (
    rut       VARCHAR(12) NOT NULL,
    gamertag  VARCHAR(50) NOT NULL,
    telefono  VARCHAR(9)  NOT NULL,
    CONSTRAINT pk_jugador PRIMARY KEY (rut),
    CONSTRAINT ck_jugador_telefono CHECK (CHAR_LENGTH(telefono) = 9)
);

CREATE TABLE tipo_juego (
    id_tipo      INT         NOT NULL,
    descripcion  VARCHAR(30) NOT NULL,
    CONSTRAINT pk_tipo_juego PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_juego UNIQUE (descripcion)
);

CREATE TABLE juego (
    codigo                 VARCHAR(10)  NOT NULL,
    id_tipo                INT          NOT NULL,
    rut_jugador            VARCHAR(12)  NOT NULL,
    titulo                 VARCHAR(100) NOT NULL,
    anio_lanzamiento       INT          NOT NULL,
    estado                 VARCHAR(20)  NOT NULL,
    consola                VARCHAR(25)  NULL,
    edicion_coleccionista  BOOLEAN      NULL,
    tienda                 VARCHAR(30)  NULL,
    peso_gb                INT          NULL,
    CONSTRAINT pk_juego PRIMARY KEY (codigo),
    CONSTRAINT fk_juego_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_juego (id_tipo),
    CONSTRAINT fk_juego_jugador FOREIGN KEY (rut_jugador) REFERENCES jugador (rut),
    CONSTRAINT ck_juego_anio CHECK (anio_lanzamiento BETWEEN 1980 AND 2026),
    CONSTRAINT ck_juego_estado CHECK (estado IN ('Pendiente', 'Jugando', 'Completado', 'Platinado')),
    CONSTRAINT ck_fisico_consola CHECK (consola IN ('PS4', 'PS5', 'Switch', 'PS3 / Retro')),
    CONSTRAINT ck_digital_tienda CHECK (tienda IN ('PS Store', 'Steam', 'Nintendo eShop')),
    CONSTRAINT ck_digital_peso CHECK (peso_gb BETWEEN 1 AND 250)
);

INSERT INTO tipo_juego (id_tipo, descripcion) VALUES (1, 'Físico'), (2, 'Digital');

INSERT INTO jugador (rut, gamertag, telefono) VALUES
('19.456.789-2', 'Lemmermannx', '987654321'),
('20.123.456-K', 'Joker_P5R', '912345678');

INSERT INTO juego (codigo, id_tipo, rut_jugador, titulo, anio_lanzamiento, estado, consola, edicion_coleccionista, tienda, peso_gb) VALUES
('GAM-101', 1, '19.456.789-2', 'Persona 5 Royal', 2020, 'Platinado', 'PS4', TRUE, NULL, NULL),
('GAM-102', 1, '19.456.789-2', 'Bloodborne GOTY', 2015, 'Jugando', 'PS4', FALSE, NULL, NULL),
('GAM-103', 2, '20.123.456-K', 'Hollow Knight: Silksong', 2025, 'Pendiente', NULL, NULL, 'Steam', 25);

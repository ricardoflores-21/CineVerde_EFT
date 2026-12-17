-- =====================================================================
-- Video Club CineVerde - Base de datos (H2 en modo MySQL)
-- Diseño: tabla contenido (datos comunes) + una tabla por subtipo
-- (pelicula, serie) + catálogo tipo_contenido. Normalizado hasta 3FN.
-- Se ejecuta automáticamente al conectar; puede correr muchas veces.
-- =====================================================================

-- Catálogo de tipos de contenido
CREATE TABLE IF NOT EXISTS tipo_contenido (
    id_tipo SMALLINT    NOT NULL,
    nombre  VARCHAR(20) NOT NULL,
    PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_nombre UNIQUE (nombre)
);

-- Datos comunes de todo título
CREATE TABLE IF NOT EXISTS contenido (
    id       INT          NOT NULL AUTO_INCREMENT,
    titulo   VARCHAR(100) NOT NULL,
    copias   SMALLINT     NOT NULL,
    duracion DECIMAL(6,2) NOT NULL,
    id_tipo  SMALLINT     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_contenido_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_contenido (id_tipo),
    CONSTRAINT ck_contenido_copias CHECK (copias BETWEEN 0 AND 30),
    CONSTRAINT ck_contenido_duracion CHECK (duracion > 0)
);

-- Datos propios de la película
CREATE TABLE IF NOT EXISTS pelicula (
    id_contenido INT         NOT NULL,
    genero       VARCHAR(60) NOT NULL,
    estreno      BOOLEAN     NOT NULL DEFAULT FALSE,
    en_promocion BOOLEAN     NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id_contenido),
    CONSTRAINT fk_pelicula_contenido FOREIGN KEY (id_contenido)
        REFERENCES contenido (id) ON DELETE CASCADE
);

-- Datos propios de la serie
CREATE TABLE IF NOT EXISTS serie (
    id_contenido  INT     NOT NULL,
    pack_completo BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id_contenido),
    CONSTRAINT fk_serie_contenido FOREIGN KEY (id_contenido)
        REFERENCES contenido (id) ON DELETE CASCADE
);

-- Datos iniciales
MERGE INTO tipo_contenido (id_tipo, nombre) KEY (id_tipo) VALUES (1, 'Película');
MERGE INTO tipo_contenido (id_tipo, nombre) KEY (id_tipo) VALUES (2, 'Serie');

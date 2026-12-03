-- Tabla de recetas técnicas (compatible con MySQL y H2 en modo MySQL)
CREATE TABLE recetas (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    titulo              VARCHAR(120) NOT NULL,
    descripcion         TEXT,
    categoria           VARCHAR(50)  NOT NULL,
    porciones           INT,
    tiempo_minutos      INT,
    dificultad          VARCHAR(20),
    ingredientes        TEXT         NOT NULL,
    pasos               TEXT         NOT NULL,
    producto_martini    VARCHAR(80),
    autor_nombre        VARCHAR(100),
    autor_id            BIGINT,
    fecha_creacion      DATETIME     NOT NULL,
    fecha_actualizacion DATETIME     NOT NULL,
    PRIMARY KEY (id)
);


CREATE TABLE certificados (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    codigo         VARCHAR(20)  NOT NULL,
    inscripcion_id BIGINT       NOT NULL,
    usuario_id     BIGINT       NOT NULL,
    usuario_nombre VARCHAR(100) NOT NULL,
    curso_id       BIGINT       NOT NULL,
    curso_titulo   VARCHAR(150) NOT NULL,
    chef           VARCHAR(100) NOT NULL,
    horas          INT          NOT NULL,
    fecha_emision  DATETIME     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_certificados_codigo UNIQUE (codigo),
    CONSTRAINT uk_certificados_inscripcion UNIQUE (inscripcion_id),
    CONSTRAINT fk_certificados_inscripcion FOREIGN KEY (inscripcion_id) REFERENCES inscripciones (id) ON DELETE CASCADE
);

CREATE INDEX idx_certificados_usuario ON certificados (usuario_id);

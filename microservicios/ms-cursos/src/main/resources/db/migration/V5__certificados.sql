-- M14: certificados. Se emite uno por inscripción al terminar el curso (lecciones completas + quiz aprobado).
-- Los datos del curso y del usuario se copian al emitirlo: el certificado no cambia si después se edita el curso.
-- "codigo" es el código público de verificación (GET /api/certificados/{codigo}).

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
    -- Una inscripción tiene a lo más un certificado: terminar el curso otra vez no lo duplica
    CONSTRAINT uk_certificados_inscripcion UNIQUE (inscripcion_id),
    CONSTRAINT fk_certificados_inscripcion FOREIGN KEY (inscripcion_id) REFERENCES inscripciones (id) ON DELETE CASCADE
);

CREATE INDEX idx_certificados_usuario ON certificados (usuario_id);

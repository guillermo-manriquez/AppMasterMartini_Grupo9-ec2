-- M09: códigos de recuperación de contraseña (6 dígitos, válidos 15 minutos, de un solo uso).
-- No hay servidor de correo: el código se imprime en el log de ms-usuarios.
CREATE TABLE codigo_recuperacion (
    id         BIGINT     NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT     NOT NULL,
    codigo     VARCHAR(6) NOT NULL,
    expiracion DATETIME   NOT NULL,
    usado      BOOLEAN    NOT NULL DEFAULT FALSE,
    intentos   INT        NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_codigo_recuperacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);

CREATE INDEX idx_codigo_recuperacion_usuario ON codigo_recuperacion (usuario_id, usado);

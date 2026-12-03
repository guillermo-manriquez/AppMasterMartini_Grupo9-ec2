-- Tabla de usuarios: clientes y prospectos segmentados (compatible con MySQL y H2 en modo MySQL)
CREATE TABLE usuarios (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    handle         VARCHAR(60)  NOT NULL,
    correo         VARCHAR(120) NOT NULL,
    clave          VARCHAR(100) NOT NULL,
    telefono       VARCHAR(20),
    rut            VARCHAR(15),
    tipo_negocio   VARCHAR(50),
    tamano_negocio VARCHAR(20),
    intereses      VARCHAR(500),
    fecha_registro DATETIME     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuarios_handle UNIQUE (handle),
    CONSTRAINT uk_usuarios_correo UNIQUE (correo)
);

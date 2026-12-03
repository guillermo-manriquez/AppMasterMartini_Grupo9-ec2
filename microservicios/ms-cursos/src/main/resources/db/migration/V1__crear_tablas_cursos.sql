-- Cursos, lecciones e inscripciones (compatible con MySQL y H2 en modo MySQL)

CREATE TABLE cursos (
    id                    BIGINT       NOT NULL AUTO_INCREMENT,
    modulo_numero         INT          NOT NULL,
    titulo                VARCHAR(150) NOT NULL,
    especialidades        VARCHAR(200) NOT NULL,
    nivel                 VARCHAR(40)  NOT NULL,
    chef                  VARCHAR(100) NOT NULL,
    duracion              VARCHAR(20),
    insumo_clave          VARCHAR(100),
    resumen               VARCHAR(500) NOT NULL,
    descripcion_detallada TEXT,
    imagen                VARCHAR(100),
    precio                INT          NOT NULL,
    precio_original       INT,
    rating                DOUBLE,
    reviews_count         INT,
    siglas_badge          VARCHAR(5),
    color_badge           VARCHAR(9),
    color_fondo_card      VARCHAR(9),
    descuento_badge       VARCHAR(40),
    PRIMARY KEY (id)
);

-- Cada lección pertenece a un curso; "numero" es su orden dentro del curso
CREATE TABLE lecciones (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    curso_id       BIGINT       NOT NULL,
    numero         INT          NOT NULL,
    titulo         VARCHAR(150) NOT NULL,
    duracion_texto VARCHAR(20),
    contenido      TEXT,
    PRIMARY KEY (id),
    CONSTRAINT fk_lecciones_curso FOREIGN KEY (curso_id) REFERENCES cursos (id) ON DELETE CASCADE,
    CONSTRAINT uk_lecciones_curso_numero UNIQUE (curso_id, numero)
);

-- Un usuario (id de ms-usuarios) se inscribe una sola vez en cada curso
CREATE TABLE inscripciones (
    id                BIGINT   NOT NULL AUTO_INCREMENT,
    usuario_id        BIGINT   NOT NULL,
    curso_id          BIGINT   NOT NULL,
    fecha_inscripcion DATETIME NOT NULL,
    fecha_termino     DATETIME,
    PRIMARY KEY (id),
    CONSTRAINT fk_inscripciones_curso FOREIGN KEY (curso_id) REFERENCES cursos (id),
    CONSTRAINT uk_inscripciones_usuario_curso UNIQUE (usuario_id, curso_id)
);

-- Lecciones completadas de cada inscripción
CREATE TABLE inscripcion_lecciones (
    inscripcion_id BIGINT NOT NULL,
    leccion_id     BIGINT NOT NULL,
    PRIMARY KEY (inscripcion_id, leccion_id),
    CONSTRAINT fk_insc_lecciones_inscripcion FOREIGN KEY (inscripcion_id) REFERENCES inscripciones (id) ON DELETE CASCADE,
    CONSTRAINT fk_insc_lecciones_leccion FOREIGN KEY (leccion_id) REFERENCES lecciones (id) ON DELETE CASCADE
);

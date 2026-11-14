ALTER TABLE usuario
    ADD COLUMN facultad VARCHAR(120) NULL AFTER perfil_institucional,
    ADD COLUMN unidep_codigo VARCHAR(20) NULL AFTER facultad;

UPDATE usuario
SET facultad = 'FACULTAD DE ING. DE SISTEMAS E INFORMATICA', unidep_codigo = 'F0620'
WHERE id IN (1, 2, 3, 4);

CREATE TABLE katu_categoria (
    id BIGINT NOT NULL AUTO_INCREMENT,
    slug VARCHAR(60) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    icono VARCHAR(60) NULL,
    orden INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_katu_categoria_slug UNIQUE (slug)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_servicio (
    id BIGINT NOT NULL AUTO_INCREMENT,
    categoria_id BIGINT NOT NULL,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    descripcion VARCHAR(400) NULL,
    tipo VARCHAR(20) NOT NULL DEFAULT 'SERVICIO',
    precio_interno DECIMAL(10, 2) NOT NULL,
    precio_externo DECIMAL(10, 2) NOT NULL,
    incluye_tramites INT NOT NULL DEFAULT 0,
    imagen VARCHAR(200) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uq_katu_servicio_codigo UNIQUE (codigo),
    CONSTRAINT fk_katu_servicio_categoria FOREIGN KEY (categoria_id) REFERENCES katu_categoria (id),
    INDEX idx_katu_servicio_categoria (categoria_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_precio (
    id BIGINT NOT NULL AUTO_INCREMENT,
    servicio_id BIGINT NOT NULL,
    facultad_codigo VARCHAR(20) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_katu_precio_servicio FOREIGN KEY (servicio_id) REFERENCES katu_servicio (id),
    CONSTRAINT uq_katu_precio UNIQUE (servicio_id, facultad_codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_pack (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(200) NOT NULL,
    descripcion VARCHAR(400) NULL,
    precio DECIMAL(10, 2) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uq_katu_pack_codigo UNIQUE (codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE katu_pack_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    pack_id BIGINT NOT NULL,
    servicio_id BIGINT NOT NULL,
    cantidad INT NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    CONSTRAINT fk_katu_packitem_pack FOREIGN KEY (pack_id) REFERENCES katu_pack (id),
    CONSTRAINT fk_katu_packitem_servicio FOREIGN KEY (servicio_id) REFERENCES katu_servicio (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO katu_categoria (id, slug, nombre, icono, orden) VALUES
    (1, 'constancias', 'Constancias academicas', 'pi-file', 1),
    (2, 'matricula', 'Tramites de matricula', 'pi-id-card', 2),
    (3, 'cartas', 'Cartas de presentacion', 'pi-envelope', 3),
    (4, 'certificados', 'Certificados de estudio', 'pi-verified', 4),
    (5, 'grados', 'Grados academicos', 'pi-graduation-cap', 5),
    (6, 'cursos', 'Cursos y capacitaciones', 'pi-book', 6),
    (7, 'otros', 'Otros servicios', 'pi-box', 7);

INSERT INTO katu_servicio (id, categoria_id, codigo, nombre, descripcion, tipo, precio_interno, precio_externo, incluye_tramites, activo) VALUES
    (1, 4, 'HIS-ACA', 'Historial academico (record academico)', 'Documento oficial con el record academico del estudiante.', 'TRAMITE', 15.00, 25.00, 1, TRUE),
    (2, 1, 'CON-MAT', 'Constancia de matricula', 'Constancia que acredita la matricula vigente del estudiante.', 'TRAMITE', 25.00, 35.00, 1, TRUE),
    (3, 1, 'CON-EST', 'Constancia de estudios', 'Constancia que acredita la condicion de estudiante.', 'TRAMITE', 35.00, 45.00, 1, TRUE),
    (4, 5, 'CAR-TIT', 'Carpeta de titulo profesional', 'Tramite de carpeta para la obtencion del titulo profesional.', 'TRAMITE', 672.00, 720.00, 2, TRUE),
    (5, 2, 'RES-MAT', 'Reserva de matricula para alumno regular', 'Reserva de matricula del semestre para alumno regular de pregrado.', 'TRAMITE', 67.00, 80.00, 1, TRUE),
    (6, 3, 'CAR-PRE', 'Carta de presentacion del decano', 'Carta de presentacion emitida por el decano de la facultad.', 'TRAMITE', 5.00, 10.00, 1, TRUE),
    (7, 7, 'EXA-ADH', 'Examen ad hoc de pregrado', 'Derecho de examen ad hoc para asignaturas de pregrado.', 'TRAMITE', 51.00, 65.00, 1, TRUE),
    (8, 6, 'CUR-EXC', 'Curso: Excel basico, intermedio y avanzado', 'Curso de capacitacion en Excel con certificado.', 'SERVICIO', 200.00, 260.00, 0, TRUE),
    (9, 4, 'CER-EST', 'Certificado de estudios', 'Certificado oficial de estudios del semestre.', 'TRAMITE', 30.00, 40.00, 1, TRUE),
    (10, 7, 'DUP-CAR', 'Duplicado de carnet universitario', 'Emision de duplicado del carnet universitario.', 'TRAMITE', 20.00, 30.00, 1, TRUE),
    (11, 6, 'CUR-PBI', 'Curso: Power BI para analisis de datos', 'Curso de capacitacion en Power BI con certificado.', 'SERVICIO', 180.00, 240.00, 0, TRUE),
    (12, 7, 'SOL-SIM', 'Solicitud simple', 'Presentacion de una solicitud simple ante la facultad.', 'TRAMITE', 10.00, 15.00, 1, TRUE);

INSERT INTO katu_precio (servicio_id, facultad_codigo, precio) VALUES
    (1, 'F0620', 12.00),
    (4, 'F0620', 650.00),
    (8, 'F0620', 180.00);

INSERT INTO katu_pack (id, codigo, nombre, descripcion, precio, activo) VALUES
    (1, 'PACK-GRAD', 'Pack graduacion', 'Carpeta de titulo, constancia de estudios y certificado de estudios.', 690.00, TRUE),
    (2, 'PACK-MATR', 'Pack matricula', 'Reserva de matricula, constancia de matricula y duplicado de carnet.', 95.00, TRUE),
    (3, 'PACK-TRAM', 'Pack tramites', 'Solicitud simple, carta de presentacion e historial academico.', 25.00, TRUE);

INSERT INTO katu_pack_item (pack_id, servicio_id, cantidad) VALUES
    (1, 4, 1),
    (1, 3, 1),
    (1, 9, 1),
    (2, 5, 1),
    (2, 2, 1),
    (2, 10, 1),
    (3, 12, 1),
    (3, 6, 1),
    (3, 1, 1);

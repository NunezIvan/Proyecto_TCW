-- Kipu v1: catálogo de trámites, requisitos/plantillas y solicitudes
CREATE TABLE kipu_tramite (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(160) NOT NULL,
    descripcion VARCHAR(1000) NULL,
    categoria_id BIGINT NOT NULL,
    facultad_codigo VARCHAR(20) NOT NULL,
    tipo VARCHAR(10) NOT NULL DEFAULT 'TUPA',
    katu_servicio_id BIGINT NULL,
    disponible BOOLEAN NOT NULL DEFAULT TRUE,
    cronograma_inicio DATE NULL,
    cronograma_fin DATE NULL,
    orden INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_kipu_tramite_codigo UNIQUE (codigo),
    CONSTRAINT fk_kipu_tramite_categoria FOREIGN KEY (categoria_id) REFERENCES katu_categoria (id),
    CONSTRAINT fk_kipu_tramite_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo),
    CONSTRAINT fk_kipu_tramite_servicio FOREIGN KEY (katu_servicio_id) REFERENCES katu_servicio (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_tramite_requisito (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tramite_id BIGINT NOT NULL,
    nombre VARCHAR(160) NOT NULL,
    descripcion VARCHAR(400) NULL,
    obligatorio BOOLEAN NOT NULL DEFAULT TRUE,
    admite_archivo BOOLEAN NOT NULL DEFAULT TRUE,
    orden INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_requisito_tramite FOREIGN KEY (tramite_id) REFERENCES kipu_tramite (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_tramite_plantilla (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tramite_id BIGINT NOT NULL,
    nombre VARCHAR(160) NOT NULL,
    descripcion VARCHAR(400) NULL,
    archivo VARCHAR(255) NOT NULL,
    archivo_nombre VARCHAR(255) NOT NULL,
    orden INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_plantilla_tramite FOREIGN KEY (tramite_id) REFERENCES kipu_tramite (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_solicitud (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    usuario_id BIGINT NOT NULL,
    tramite_id BIGINT NOT NULL,
    facultad_codigo VARCHAR(20) NOT NULL,
    asunto VARCHAR(200) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    observacion VARCHAR(500) NULL,
    celular VARCHAR(20) NULL,
    correo VARCHAR(150) NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_kipu_solicitud_codigo UNIQUE (codigo),
    CONSTRAINT fk_kipu_solicitud_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_kipu_solicitud_tramite FOREIGN KEY (tramite_id) REFERENCES kipu_tramite (id),
    CONSTRAINT fk_kipu_solicitud_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo),
    INDEX idx_kipu_solicitud_usuario (usuario_id),
    INDEX idx_kipu_solicitud_facultad (facultad_codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_solicitud_requisito (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitud_id BIGINT NOT NULL,
    requisito_id BIGINT NULL,
    nombre VARCHAR(160) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    observacion VARCHAR(500) NULL,
    archivo VARCHAR(255) NULL,
    archivo_nombre VARCHAR(255) NULL,
    orden INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_sol_requisito_solicitud FOREIGN KEY (solicitud_id) REFERENCES kipu_solicitud (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_solicitud_evento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitud_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    descripcion VARCHAR(400) NOT NULL,
    actor_id BIGINT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_evento_solicitud FOREIGN KEY (solicitud_id) REFERENCES kipu_solicitud (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO kipu_tramite (id, codigo, nombre, descripcion, categoria_id, facultad_codigo, tipo, katu_servicio_id, disponible, cronograma_inicio, cronograma_fin, orden) VALUES
    (1, 'HIS-ACA', 'Historial académico', 'Documento oficial con el récord académico del estudiante.', 4, 'F0620', 'TUPA', 1, TRUE, '2026-01-01', '2026-12-31', 1),
    (2, 'CON-MAT', 'Constancia de matrícula', 'Constancia que acredita la matrícula vigente del estudiante.', 1, 'F0620', 'TUPA', 2, TRUE, '2026-01-01', '2026-12-31', 2),
    (3, 'CON-EST', 'Constancia de estudios', 'Constancia que acredita la condición de estudiante.', 1, 'F0620', 'TUPA', 3, TRUE, '2026-01-01', '2026-12-31', 3),
    (4, 'CAR-TIT', 'Carpeta de título profesional', 'Trámite de carpeta para la obtención del título profesional.', 5, 'F0620', 'TUPA', 4, TRUE, '2026-01-01', '2026-12-31', 4),
    (5, 'RES-MAT', 'Reserva de matrícula para alumno regular', 'Reserva de matrícula del semestre para alumno regular de pregrado.', 2, 'F0620', 'TUPA', 5, TRUE, '2026-01-01', '2026-12-31', 5),
    (6, 'CAR-PRE', 'Carta de presentación del decano', 'Carta de presentación emitida por el decano de la facultad.', 3, 'F0620', 'TUPA', 6, TRUE, '2026-01-01', '2026-12-31', 6),
    (7, 'CER-EST', 'Certificado de estudios', 'Certificado oficial de estudios del semestre.', 4, 'F0620', 'TUPA', 9, TRUE, '2026-01-01', '2026-12-31', 7),
    (8, 'DUP-CAR', 'Duplicado de carné universitario', 'Emisión de duplicado del carné universitario.', 7, 'F0620', 'TUPA', 10, TRUE, '2026-01-01', '2026-12-31', 8),
    (9, 'SOL-SIM', 'Solicitud simple', 'Presentación de una solicitud simple ante la facultad.', 7, 'F0620', 'TUPA', 12, TRUE, '2026-01-01', '2026-12-31', 9),
    (10, 'INF-SOL', 'Solicitud de información', 'Solicitud de información pública ante la facultad (sin tasa).', 7, 'F0620', 'NO_TUPA', NULL, TRUE, '2026-01-01', '2026-12-31', 10);

INSERT INTO kipu_tramite_requisito (tramite_id, nombre, descripcion, obligatorio, admite_archivo, orden) VALUES
    (1, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (1, 'Documento de identidad', 'Copia del DNI vigente.', TRUE, TRUE, 2),
    (2, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (2, 'Reporte de matrícula', 'Reporte del semestre vigente.', TRUE, TRUE, 2),
    (3, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (3, 'Historial académico', 'Historial emitido por la facultad.', TRUE, TRUE, 2),
    (4, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (4, 'Historial académico', 'Historial académico completo.', TRUE, TRUE, 2),
    (4, 'Reporte de matrícula', 'Reporte del último semestre.', TRUE, TRUE, 3),
    (5, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (5, 'Documento de identidad', 'Copia del DNI vigente.', TRUE, TRUE, 2),
    (6, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (6, 'Documento de sustento', 'Motivo de la solicitud.', TRUE, TRUE, 2),
    (7, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (7, 'Historial académico', 'Historial emitido por la facultad.', TRUE, TRUE, 2),
    (8, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (8, 'Documento de identidad', 'Copia del DNI vigente.', TRUE, TRUE, 2),
    (8, 'Foto carné', 'Fotografía reciente tamaño carné.', TRUE, TRUE, 3),
    (9, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (9, 'Documento de sustento', 'Detalle de lo solicitado.', TRUE, TRUE, 2),
    (10, 'Solicitud', 'Formato de solicitud firmado.', TRUE, TRUE, 1),
    (10, 'Documento de sustento', 'Detalle de la información solicitada.', FALSE, TRUE, 2);

-- Kancha v1: espacios, reservas e incidencias

CREATE TABLE kancha_espacio (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(160) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    facultad_codigo VARCHAR(20) NOT NULL,
    ubicacion VARCHAR(200) NOT NULL,
    capacidad INT NOT NULL DEFAULT 0,
    descripcion VARCHAR(400) NULL,
    tarifa_hora DECIMAL(10, 2) NOT NULL DEFAULT 0,
    requiere_aprobacion BOOLEAN NOT NULL DEFAULT TRUE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    orden INT NOT NULL DEFAULT 0,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_kancha_espacio_codigo UNIQUE (codigo),
    CONSTRAINT fk_kancha_espacio_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo),
    INDEX idx_kancha_espacio_facultad (facultad_codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kancha_espacio_bloqueo (
    id BIGINT NOT NULL AUTO_INCREMENT,
    espacio_id BIGINT NOT NULL,
    inicio DATETIME(6) NOT NULL,
    fin DATETIME(6) NOT NULL,
    motivo VARCHAR(200) NOT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kancha_bloqueo_espacio FOREIGN KEY (espacio_id) REFERENCES kancha_espacio (id),
    INDEX idx_kancha_bloqueo_espacio (espacio_id, inicio, fin)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kancha_reserva (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(24) NOT NULL,
    usuario_id BIGINT NOT NULL,
    espacio_id BIGINT NOT NULL,
    facultad_codigo VARCHAR(20) NOT NULL,
    inicio DATETIME(6) NOT NULL,
    fin DATETIME(6) NOT NULL,
    motivo VARCHAR(300) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    observacion VARCHAR(300) NULL,
    total DECIMAL(10, 2) NOT NULL DEFAULT 0,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_kancha_reserva_codigo UNIQUE (codigo),
    CONSTRAINT fk_kancha_reserva_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_kancha_reserva_espacio FOREIGN KEY (espacio_id) REFERENCES kancha_espacio (id),
    CONSTRAINT fk_kancha_reserva_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo),
    INDEX idx_kancha_reserva_usuario (usuario_id),
    INDEX idx_kancha_reserva_facultad (facultad_codigo),
    INDEX idx_kancha_reserva_espacio (espacio_id, inicio, fin)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kancha_reserva_evento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    reserva_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    descripcion VARCHAR(400) NOT NULL,
    actor_id BIGINT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kancha_reserva_evento FOREIGN KEY (reserva_id) REFERENCES kancha_reserva (id),
    INDEX idx_kancha_reserva_evento (reserva_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kancha_categoria_incidencia (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    icono VARCHAR(40) NOT NULL DEFAULT 'pi-exclamation-circle',
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    orden INT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_kancha_categoria_nombre UNIQUE (nombre)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kancha_incidencia (
    id BIGINT NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(24) NOT NULL,
    usuario_id BIGINT NOT NULL,
    espacio_id BIGINT NULL,
    facultad_codigo VARCHAR(20) NOT NULL,
    categoria_id BIGINT NOT NULL,
    prioridad VARCHAR(20) NOT NULL DEFAULT 'MEDIA',
    descripcion VARCHAR(500) NOT NULL,
    ubicacion VARCHAR(200) NOT NULL,
    latitud DECIMAL(10, 7) NULL,
    longitud DECIMAL(10, 7) NULL,
    foto VARCHAR(255) NULL,
    foto_nombre VARCHAR(255) NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'REPORTADO',
    asignado_a BIGINT NULL,
    observacion VARCHAR(400) NULL,
    fecha_limite DATE NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    actualizado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uq_kancha_incidencia_codigo UNIQUE (codigo),
    CONSTRAINT fk_kancha_incidencia_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_kancha_incidencia_espacio FOREIGN KEY (espacio_id) REFERENCES kancha_espacio (id),
    CONSTRAINT fk_kancha_incidencia_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo),
    CONSTRAINT fk_kancha_incidencia_categoria FOREIGN KEY (categoria_id) REFERENCES kancha_categoria_incidencia (id),
    CONSTRAINT fk_kancha_incidencia_asignado FOREIGN KEY (asignado_a) REFERENCES usuario (id),
    INDEX idx_kancha_incidencia_facultad (facultad_codigo),
    INDEX idx_kancha_incidencia_usuario (usuario_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kancha_incidencia_evento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    incidencia_id BIGINT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    descripcion VARCHAR(400) NOT NULL,
    actor_id BIGINT NULL,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kancha_incidencia_evento FOREIGN KEY (incidencia_id) REFERENCES kancha_incidencia (id),
    INDEX idx_kancha_incidencia_evento (incidencia_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO kancha_categoria_incidencia (nombre, icono, orden) VALUES
    ('Infraestructura', 'pi-building', 1),
    ('Electricidad', 'pi-bolt', 2),
    ('Limpieza', 'pi-sparkles', 3),
    ('Mobiliario', 'pi-table', 4),
    ('Seguridad', 'pi-shield', 5),
    ('Otros', 'pi-exclamation-circle', 6);

INSERT INTO kancha_espacio (codigo, nombre, tipo, facultad_codigo, ubicacion, capacidad, descripcion, tarifa_hora, requiere_aprobacion, orden) VALUES
    ('AULA-A101', 'Aula A-101', 'AULA', 'F0620', 'Pabellón A, primer piso', 60, 'Aula con proyector y pizarra.', 0, TRUE, 1),
    ('AULA-A102', 'Aula A-102', 'AULA', 'F0620', 'Pabellón A, primer piso', 50, 'Aula con proyector.', 0, TRUE, 2),
    ('AULA-B201', 'Aula B-201', 'AULA', 'F0620', 'Pabellón B, segundo piso', 40, 'Aula para talleres.', 0, TRUE, 3),
    ('LAB-SIS01', 'Laboratorio de Sistemas 1', 'LABORATORIO', 'F0620', 'Pabellón C, segundo piso', 35, 'Laboratorio de cómputo.', 30, TRUE, 4),
    ('LAB-REDES', 'Laboratorio de Redes', 'LABORATORIO', 'F0620', 'Pabellón C, tercer piso', 25, 'Equipos de redes y servidores.', 40, TRUE, 5),
    ('AUD-FISI', 'Auditorio FISI', 'AUDITORIO', 'F0620', 'Pabellón central', 180, 'Auditorio principal de la facultad.', 80, TRUE, 6),
    ('SALA-REU', 'Sala de reuniones', 'OTRO', 'F0620', 'Pabellón A, segundo piso', 12, 'Sala para reuniones académicas.', 0, FALSE, 7),
    ('CANCHA-FISI', 'Cancha deportiva', 'DEPORTE', 'F0620', 'Patio central', 80, 'Cancha multifuncional.', 20, TRUE, 8),
    ('LAB-FISICA', 'Laboratorio de Física', 'LABORATORIO', 'F0620', 'Pabellón D', 30, 'Materiales de física experimental.', 25, TRUE, 9),
    ('AULA-ADM01', 'Aula ADM-101', 'AULA', 'F0601', 'Pabellón de Administración', 45, 'Aula de la facultad de administración.', 0, TRUE, 10);

INSERT INTO kancha_reserva (codigo, usuario_id, espacio_id, facultad_codigo, inicio, fin, motivo, estado, total)
SELECT 'RES-202600101', 4, e.id, e.facultad_codigo, '2026-12-10 09:00:00', '2026-12-10 11:00:00',
       'Reunión de delegados', 'PENDIENTE', e.tarifa_hora * 2
FROM kancha_espacio e WHERE e.codigo = 'AULA-A101';

INSERT INTO kancha_reserva_evento (reserva_id, estado, descripcion, actor_id)
SELECT id, 'PENDIENTE', 'Reserva registrada, pendiente de aprobación.', 4
FROM kancha_reserva WHERE codigo = 'RES-202600101';

INSERT INTO kancha_incidencia (codigo, usuario_id, espacio_id, facultad_codigo, categoria_id, prioridad,
                               descripcion, ubicacion, estado, asignado_a, fecha_limite)
SELECT 'INC-202600101', 4, e.id, e.facultad_codigo, c.id, 'ALTA',
       'El proyector del aula no enciende.', 'Pabellón A, primer piso', 'ASIGNADO', 3, '2026-12-01'
FROM kancha_espacio e JOIN kancha_categoria_incidencia c ON c.nombre = 'Electricidad'
WHERE e.codigo = 'AULA-A101';

INSERT INTO kancha_incidencia_evento (incidencia_id, estado, descripcion, actor_id)
SELECT id, 'REPORTADO', 'Incidencia reportada.', 4 FROM kancha_incidencia WHERE codigo = 'INC-202600101';
INSERT INTO kancha_incidencia_evento (incidencia_id, estado, descripcion, actor_id)
SELECT id, 'ASIGNADO', 'Asignada al técnico de la facultad.', 2 FROM kancha_incidencia WHERE codigo = 'INC-202600101';

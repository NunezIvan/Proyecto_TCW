-- Expediente y FUT dentro de la facultad

CREATE TABLE kipu_dependencia (
    id BIGINT NOT NULL AUTO_INCREMENT,
    facultad_codigo VARCHAR(20) NOT NULL,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    orden INT NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uq_kipu_dependencia UNIQUE (facultad_codigo, codigo),
    CONSTRAINT fk_kipu_dependencia_facultad FOREIGN KEY (facultad_codigo) REFERENCES facultad (codigo),
    INDEX idx_kipu_dependencia_facultad (facultad_codigo)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE usuario_dependencia (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    dependencia_id BIGINT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_usuario_dependencia UNIQUE (usuario_id, dependencia_id),
    CONSTRAINT fk_usuario_dependencia_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_usuario_dependencia_dependencia FOREIGN KEY (dependencia_id) REFERENCES kipu_dependencia (id),
    INDEX idx_usuario_dependencia_dependencia (dependencia_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_tramite_ruta (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tramite_id BIGINT NOT NULL,
    dependencia_id BIGINT NOT NULL,
    orden INT NOT NULL,
    plazo_dias INT NOT NULL DEFAULT 3,
    PRIMARY KEY (id),
    CONSTRAINT uq_kipu_tramite_ruta UNIQUE (tramite_id, orden),
    CONSTRAINT fk_kipu_ruta_tramite FOREIGN KEY (tramite_id) REFERENCES kipu_tramite (id),
    CONSTRAINT fk_kipu_ruta_dependencia FOREIGN KEY (dependencia_id) REFERENCES kipu_dependencia (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_feriado (
    id BIGINT NOT NULL AUTO_INCREMENT,
    fecha DATE NOT NULL,
    descripcion VARCHAR(160) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_kipu_feriado UNIQUE (fecha)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

ALTER TABLE kipu_tramite_requisito
    ADD COLUMN dependencia_id BIGINT NULL AFTER admite_archivo,
    ADD CONSTRAINT fk_kipu_requisito_dependencia FOREIGN KEY (dependencia_id) REFERENCES kipu_dependencia (id);

ALTER TABLE kipu_solicitud_requisito
    ADD COLUMN dependencia_id BIGINT NULL AFTER requisito_id,
    ADD CONSTRAINT fk_kipu_sol_requisito_dependencia FOREIGN KEY (dependencia_id) REFERENCES kipu_dependencia (id);

UPDATE kipu_solicitud_requisito r
JOIN kipu_tramite_requisito t ON t.id = r.requisito_id
SET r.dependencia_id = t.dependencia_id;

ALTER TABLE kipu_solicitud
    ADD COLUMN dependencia_actual_id BIGINT NULL AFTER facultad_codigo,
    ADD COLUMN asignado_a BIGINT NULL AFTER dependencia_actual_id,
    ADD COLUMN fecha_limite DATE NULL AFTER asignado_a,
    ADD CONSTRAINT fk_kipu_solicitud_dependencia FOREIGN KEY (dependencia_actual_id) REFERENCES kipu_dependencia (id),
    ADD CONSTRAINT fk_kipu_solicitud_asignado FOREIGN KEY (asignado_a) REFERENCES usuario (id),
    ADD INDEX idx_kipu_solicitud_dependencia (dependencia_actual_id),
    ADD INDEX idx_kipu_solicitud_asignado (asignado_a);

CREATE TABLE kipu_expediente_movimiento (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitud_id BIGINT NOT NULL,
    origen_dependencia_id BIGINT NULL,
    destino_dependencia_id BIGINT NULL,
    accion VARCHAR(40) NOT NULL,
    actor_id BIGINT NULL,
    nota VARCHAR(400) NULL,
    publica BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_movimiento_solicitud FOREIGN KEY (solicitud_id) REFERENCES kipu_solicitud (id),
    CONSTRAINT fk_kipu_movimiento_origen FOREIGN KEY (origen_dependencia_id) REFERENCES kipu_dependencia (id),
    CONSTRAINT fk_kipu_movimiento_destino FOREIGN KEY (destino_dependencia_id) REFERENCES kipu_dependencia (id),
    INDEX idx_kipu_movimiento_solicitud (solicitud_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE kipu_solicitud_nota (
    id BIGINT NOT NULL AUTO_INCREMENT,
    solicitud_id BIGINT NOT NULL,
    actor_id BIGINT NOT NULL,
    texto VARCHAR(500) NOT NULL,
    creada_en DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_kipu_nota_solicitud FOREIGN KEY (solicitud_id) REFERENCES kipu_solicitud (id),
    CONSTRAINT fk_kipu_nota_actor FOREIGN KEY (actor_id) REFERENCES usuario (id),
    INDEX idx_kipu_nota_solicitud (solicitud_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO kipu_dependencia (facultad_codigo, codigo, nombre, orden)
SELECT codigo, 'MP', 'Mesa de Partes', 1 FROM facultad;
INSERT INTO kipu_dependencia (facultad_codigo, codigo, nombre, orden)
SELECT codigo, 'UG', 'Unidad de Grados', 2 FROM facultad;
INSERT INTO kipu_dependencia (facultad_codigo, codigo, nombre, orden)
SELECT codigo, 'DEC', 'Decanato', 3 FROM facultad;

INSERT INTO usuario_dependencia (usuario_id, dependencia_id)
SELECT u.id, d.id
FROM usuario u
JOIN kipu_dependencia d ON d.facultad_codigo = 'F0620' AND d.codigo = 'MP'
WHERE u.correo = 'tecnico@unmsm.edu.pe';
INSERT INTO usuario_dependencia (usuario_id, dependencia_id)
SELECT u.id, d.id
FROM usuario u
JOIN kipu_dependencia d ON d.facultad_codigo = 'F0620' AND d.codigo = 'UG'
WHERE u.correo = 'supervisor@unmsm.edu.pe';
INSERT INTO usuario_dependencia (usuario_id, dependencia_id)
SELECT u.id, d.id
FROM usuario u
JOIN kipu_dependencia d ON d.facultad_codigo = 'F0620' AND d.codigo = 'DEC'
WHERE u.correo = 'admin.fisi@unmsm.edu.pe';

INSERT INTO kipu_tramite_ruta (tramite_id, dependencia_id, orden, plazo_dias)
SELECT t.id, d.id, 1, 3
FROM kipu_tramite t
JOIN kipu_dependencia d ON d.facultad_codigo = t.facultad_codigo AND d.codigo = 'MP';

INSERT INTO kipu_tramite_ruta (tramite_id, dependencia_id, orden, plazo_dias)
SELECT t.id, d.id, 2, 3
FROM kipu_tramite t
JOIN kipu_dependencia d ON d.facultad_codigo = t.facultad_codigo AND d.codigo = 'UG'
WHERE t.id = 4;

INSERT INTO kipu_tramite_ruta (tramite_id, dependencia_id, orden, plazo_dias)
SELECT t.id, d.id, 3, 3
FROM kipu_tramite t
JOIN kipu_dependencia d ON d.facultad_codigo = t.facultad_codigo AND d.codigo = 'DEC'
WHERE t.id = 4;

UPDATE kipu_tramite_requisito r
JOIN kipu_tramite t ON t.id = r.tramite_id
JOIN kipu_dependencia d ON d.facultad_codigo = t.facultad_codigo AND d.codigo = 'MP'
SET r.dependencia_id = d.id;

UPDATE kipu_tramite_requisito r
JOIN kipu_tramite t ON t.id = r.tramite_id
JOIN kipu_dependencia d ON d.facultad_codigo = t.facultad_codigo AND d.codigo = 'UG'
SET r.dependencia_id = d.id
WHERE r.nombre IN ('Historial académico', 'Reporte de matrícula');

UPDATE kipu_solicitud s
JOIN kipu_dependencia d ON d.facultad_codigo = s.facultad_codigo AND d.codigo = 'MP'
SET s.dependencia_actual_id = d.id;

UPDATE kipu_solicitud s
JOIN (
    SELECT tramite_id, MAX(orden) AS max_orden
    FROM kipu_tramite_ruta
    GROUP BY tramite_id
) m ON m.tramite_id = s.tramite_id
JOIN kipu_tramite_ruta r ON r.tramite_id = s.tramite_id AND r.orden = m.max_orden
SET s.dependencia_actual_id = r.dependencia_id
WHERE s.estado IN ('APROBADO', 'RECHAZADO');

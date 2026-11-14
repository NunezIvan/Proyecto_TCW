CREATE TABLE parametro (
    id BIGINT NOT NULL AUTO_INCREMENT,
    clave VARCHAR(80) NOT NULL,
    valor VARCHAR(300) NOT NULL,
    descripcion VARCHAR(200) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id),
    CONSTRAINT uq_parametro_clave UNIQUE (clave)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

INSERT INTO parametro (id, clave, valor, descripcion, activo) VALUES
    (1, 'pago.vigencia-horas', '24', 'Horas de vigencia del ticket de pago (Katu)', TRUE),
    (2, 'tramite.ventana-aviso', 'ACTIVA', 'Aviso de ventana de fechas para solicitudes (Kipu)', TRUE),
    (3, 'incidencia.sla-horas', '48', 'Horas objetivo de atención de incidencias (Kancha)', TRUE);

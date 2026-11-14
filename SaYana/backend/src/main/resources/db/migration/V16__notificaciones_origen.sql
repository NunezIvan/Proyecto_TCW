-- Origen y referencia de la notificación para el historial y el detalle
ALTER TABLE notificacion
    ADD COLUMN subsistema VARCHAR(10) NULL AFTER mensaje,
    ADD COLUMN referencia_tipo VARCHAR(30) NULL AFTER subsistema,
    ADD COLUMN referencia_id BIGINT NULL AFTER referencia_tipo;

UPDATE notificacion SET subsistema = 'KIPU' WHERE tipo = 'EXPEDIENTE';
UPDATE notificacion SET subsistema = 'KATU' WHERE tipo = 'PAGO';
UPDATE notificacion SET subsistema = 'KANCHA' WHERE tipo = 'INCIDENCIA';

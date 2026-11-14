-- Comprobante enlazado a la solicitud y estado de reembolso

ALTER TABLE kipu_solicitud
    ADD COLUMN comprobante_id BIGINT NULL AFTER orden_id;

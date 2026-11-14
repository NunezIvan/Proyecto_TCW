ALTER TABLE comprobante
    ADD COLUMN subsistema VARCHAR(20) NOT NULL DEFAULT 'KATU' AFTER concepto;

UPDATE comprobante SET subsistema = 'KATU';

INSERT INTO comprobante (id, usuario_id, tipo, serie, numero, concepto, monto, moneda, estado, emitido_en, subsistema) VALUES
    (4, 4, 'BOLETA', 'B001', '00000125', 'Constancia de matrícula', 25.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 1 DAY, 'KIPU'),
    (5, 4, 'BOLETA', 'B001', '00000126', 'Reserva de auditorio FISI', 80.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 6 HOUR, 'KANCHA'),
    (6, 1, 'BOLETA', 'B001', '00000127', 'Curso de Excel', 200.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 4 DAY, 'KATU'),
    (7, 1, 'BOLETA', 'B001', '00000128', 'Constancia de estudios', 35.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 2 DAY, 'KIPU'),
    (8, 1, 'BOLETA', 'B001', '00000129', 'Reserva de laboratorio 3', 60.00, 'PEN', 'EMITIDO', NOW(6) - INTERVAL 1 DAY, 'KANCHA');

# katu-comprobantes Specification (delta)

## ADDED Requirements

### Requirement: Comprobante electrónico con PDF

El sistema DEBE emitir una boleta o factura electrónica con el modelo de la UNMSM (RUC 20148092282, cliente, ítems, observación, QR, totales y monto en letras) y DEBE permitir descargarla como PDF.

#### Scenario: Boleta emitida
- **DADO** un pago confirmado con comprobante tipo boleta
- **CUANDO** el usuario abre el comprobante
- **ENTONCES** ve el detalle con cliente, ítems, totales y monto en letras
- **Y** puede descargar el PDF

#### Scenario: Comprobante en el hub
- **DADO** un comprobante emitido por Katu
- **CUANDO** el usuario abre *Mis comprobantes*
- **ENTONCES** lo ve listado con su subsistema (Katu)
- **Y** puede descargar su PDF

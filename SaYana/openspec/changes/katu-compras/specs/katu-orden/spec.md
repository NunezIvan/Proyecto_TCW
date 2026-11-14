# katu-orden Specification (delta)

## ADDED Requirements

### Requirement: Ticket de pago

El sistema DEBE generar una orden (ticket) a partir del carrito, con código único, vigencia de 24 horas, detalle de ítems y total, y DEBE exigir boleta (DNI de 8 dígitos) o factura (RUC de 11 dígitos y razón social).

#### Scenario: Generar ticket
- **DADO** un carrito con ítems y los datos del comprobante
- **CUANDO** el usuario genera el ticket
- **ENTONCES** el sistema crea la orden pendiente con su código y vencimiento
- **Y** vacía el carrito

#### Scenario: Datos inválidos de factura
- **DADO** que el usuario elige factura
- **CUANDO** el RUC no tiene 11 dígitos
- **ENTONCES** el sistema rechaza la operación con un error de validación

### Requirement: Pago simulado

El sistema DEBE permitir pagar la orden con Yape, Plin o tarjeta mediante un adaptador simulado, y DEBE marcarla como PAGADA y emitir el comprobante.

#### Scenario: Pago confirmado
- **DADO** un ticket pendiente y vigente
- **CUANDO** el usuario paga
- **ENTONCES** la orden pasa a PAGADA
- **Y** se emite el comprobante y se registra una notificación

#### Scenario: Ticket vencido
- **DADO** un ticket con más de 24 horas
- **CUANDO** el usuario intenta pagarlo
- **ENTONCES** el sistema lo marca como vencido y lo rechaza

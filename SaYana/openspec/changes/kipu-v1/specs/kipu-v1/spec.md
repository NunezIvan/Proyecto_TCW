# kipu-v1 Specification (delta)

## ADDED Requirements

### Requirement: Catálogo y solicitud de trámites

Kipu DEBE ofrecer un catálogo paginado de trámites por facultad en tarjetas horizontales de 2 columnas, sin mostrar el monto de la tasa, con requisitos y plantillas descargables en el detalle, y permitir crear una solicitud con archivos reales.

#### Scenario: Catálogo y detalle
- **DADO** un solicitante de F0620
- **CUANDO** abre `/kipu`
- **ENTONCES** ve los trámites de su facultad con categoría, tipo y disponibilidad, y el detalle muestra requisitos, cronograma y enlace a Katu para el pago (sin monto)

#### Scenario: ADMIN global con vista "Todas"
- **DADO** un ADMIN global con la vista "Todas"
- **CUANDO** abre `/kipu`
- **ENTONCES** ve los trámites de todas las facultades sin depender de una adscripción

#### Scenario: Plantillas y paginación
- **DADO** un trámite con formato de solicitud
- **CUANDO** se muestra en el catálogo y se abre su detalle
- **ENTONCES** la tarjeta no muestra el bloque de plantillas, el detalle ofrece su descarga y el catálogo pagina de 12 en 12 con el acento azul

#### Scenario: Solicitud con archivos
- **DADO** el detalle de un trámite
- **CUANDO** completa el wizard y adjunta un PDF
- **ENTONCES** se crea la solicitud REGISTRADO con requisitos, archivo y evento de seguimiento

### Requirement: Mesa de partes y mantenimiento de Kipu

El técnico o supervisor DEBE revisar las solicitudes de su facultad y el administrador DEBE mantener trámites, requisitos y plantillas según su ámbito.

#### Scenario: Revisión por el técnico
- **DADO** una solicitud REGISTRADO de su facultad
- **CUANDO** el técnico la observa o aprueba
- **ENTONCES** cambia el estado, se agrega al timeline y se notifica al solicitante (KIPU)

#### Scenario: Mantenimiento acotado
- **DADO** un ADMIN acotado a F0620
- **CUANDO** abre el mantenimiento de Kipu
- **ENTONCES** solo ve y edita trámites de F0620 y no puede tocar otra facultad


### Requirement: Pago, documento final y avisos

Kipu DEBE integrar el pago de la tasa con Katu, emitir un documento final verificable y notificar a la mesa de partes.

#### Scenario: Pagar la tasa
- **DADO** una solicitud de un trámite con tasa
- **CUANDO** el solicitante termina el wizard (o pulsa “Pagar en Katu” desde el detalle)
- **ENTONCES** se crea una orden Katu asociada, se abre el ticket de pago y la solicitud refleja PENDIENTE/PAGADO, bloqueando la aprobación mientras no esté pagada

#### Scenario: Documento final
- **DADO** una solicitud aprobada
- **CUANDO** el revisor confirma la aprobación
- **ENTONCES** se genera una constancia PDF con QR y código de verificación, descargable por el solicitante y verificable públicamente

#### Scenario: Orden vencida y retorno
- **DADO** una orden de pago vencida asociada a una solicitud
- **CUANDO** el solicitante vuelve a pulsar “Pagar en Katu”
- **ENTONCES** se genera una nueva orden y, tras pagar, Katu regresa a Kipu con el comprobante enlazado

#### Scenario: Reembolso al rechazar
- **DADO** una solicitud pagada que será rechazada
- **CUANDO** el revisor confirma el rechazo
- **ENTONCES** la solicitud queda con pago en estado “Reembolso pendiente” y se notifica al solicitante

#### Scenario: Ticket en reembolso
- **DADO** una orden en reembolso pendiente o reembolsada
- **CUANDO** el solicitante abre su ticket desde Kipu
- **ENTONCES** Katu muestra el estado en solo lectura y no ofrece métodos de pago

#### Scenario: Vigencia y uso único
- **DADO** un pago confirmado con vigencia de 30 días
- **CUANDO** la solicitud se aprueba
- **ENTONCES** el pago pasa a “Usado” y no puede aplicarse a otra solicitud

#### Scenario: Pago vencido
- **DADO** un pago confirmado cuya vigencia terminó sin usarse
- **CUANDO** se intenta aprobar la solicitud
- **ENTONCES** la aprobación se bloquea con “Pago vencido” y el pago pasa a reembolso pendiente

#### Scenario: Reembolso administrativo
- **DADO** un pago en reembolso pendiente
- **CUANDO** el administrador registra el reembolso
- **ENTONCES** el pago queda “Reembolsado” y se notifica al solicitante

#### Scenario: Avisos a la mesa de partes
- **DADO** una solicitud nueva o corregida
- **CUANDO** se registra el cambio
- **ENTONCES** el staff de la facultad recibe una notificación y se registra un correo simulado en outbox

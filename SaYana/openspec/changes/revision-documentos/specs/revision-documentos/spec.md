# revision-documentos Specification (delta)

## ADDED Requirements

### Requirement: Revisión documental por requisito

Kipu DEBE permitir revisar cada requisito de una solicitud de forma individual, con estados `PENDIENTE`, `VISTO` y `OBSERVADO`, registrando el revisor y la fecha, y ofreciendo vista previa del archivo.

#### Scenario: Marcar un documento como visto
- **DADO** una solicitud en revisión con un documento adjunto
- **CUANDO** el técnico o supervisor lo marca como visto
- **ENTONCES** el requisito pasa a `VISTO` y se registra quién y cuándo lo revisó

#### Scenario: Observar un documento
- **DADO** un documento con archivo adjunto
- **CUANDO** el revisor lo observa con un comentario
- **ENTONCES** el requisito pasa a `OBSERVADO` con su observación, sin notificar todavía al solicitante

#### Scenario: Vista previa
- **DADO** un requisito con PDF, JPG o PNG
- **CUANDO** el revisor pulsa “Ver”
- **ENTONCES** se abre una vista previa dentro de la aplicación, con opción de descargar y marcar visto u observar

### Requirement: Reglas de cierre y corrección

La solicitud DEBE aprobarse solo cuando todos sus requisitos estén vistos, observarse solo con al menos un requisito observado y rechazarse con un motivo.

#### Scenario: Aprobar con pendientes
- **DADO** una solicitud con requisitos pendientes u observados
- **CUANDO** se intenta aprobar
- **ENTONCES** la operación se rechaza indicando los documentos que faltan

#### Scenario: Observar la solicitud
- **DADO** uno o más requisitos observados
- **CUANDO** el revisor observa la solicitud sin escribir un resumen
- **ENTONCES** se consolida una observación con los documentos y sus comentarios

#### Scenario: Corregir tras observar
- **DADO** una solicitud observada con documentos observados
- **CUANDO** el solicitante intenta corregir sin reemplazarlos
- **ENTONCES** la corrección se bloquea; al reemplazar un documento, este vuelve a `PENDIENTE`

### Requirement: Bandeja y aviso final

La mesa de partes DEBE mostrar el avance documental y permitir filtrar solicitudes con observaciones; el solicitante DEBE recibir una sola notificación al finalizar la revisión.

#### Scenario: Avance en la bandeja
- **DADO** solicitudes con distintos avances de revisión
- **CUANDO** el técnico abre la bandeja
- **ENTONCES** ve `x/y vistos` y el número de observados, y puede filtrar “Con observaciones”

#### Scenario: Notificación consolidada
- **DADO** una revisión finalizada como observada
- **CUANDO** se guarda el resultado
- **ENTONCES** el solicitante recibe una notificación KIPU con el resumen consolidado de los documentos observados

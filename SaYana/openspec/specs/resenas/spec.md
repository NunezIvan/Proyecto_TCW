# resenas Specification

## Purpose
TBD - created by archiving change resenas. Update Purpose after archive.

## Requirements

### Requirement: Reseña única del solicitante

El sistema DEBE permitir que solo el usuario que registró una solicitud Kipu, una reserva Kancha o una incidencia Kancha cree o actualice una reseña de 1 a 5 estrellas con comentario opcional.

#### Scenario: Crear reseña de un flujo terminado
- **DADO** un solicitante autenticado y una solicitud Kipu aprobada o rechazada de su propiedad
- **CUANDO** envía una calificación válida y un comentario
- **ENTONCES** el sistema guarda su reseña asociada a la solicitud
- **Y** la reseña queda disponible para el staff autorizado

#### Scenario: Rechazar autor ajeno
- **DADO** un usuario que no registró el flujo
- **CUANDO** intenta crear una reseña
- **ENTONCES** el sistema responde `403 SIN_PERMISO`

#### Scenario: Flujo no terminado
- **DADO** una solicitud, reserva o incidencia que aún no alcanzó un estado terminal
- **CUANDO** el propietario intenta reseñarla
- **ENTONCES** el sistema responde `400 FLUJO_NO_TERMINADO`

#### Scenario: Actualización idempotente
- **DADO** un usuario con una reseña existente
- **CUANDO** vuelve a enviar una calificación para el mismo flujo
- **ENTONCES** se actualiza la reseña existente y no se duplica

#### Scenario: Calificación fuera de rango
- **DADO** una calificación menor que 1 o mayor que 5
- **CUANDO** se envía la reseña
- **ENTONCES** el sistema responde `400` por validación

### Requirement: Privacidad del resumen de reseñas

El resumen de reseñas de un flujo DEBE ser visible solo para el propietario del flujo o para staff autorizado del módulo y facultad correspondientes.

#### Scenario: Propietario consulta
- **DADO** el solicitante propietario del flujo
- **CUANDO** consulta las reseñas del flujo
- **ENTONCES** recibe promedio, total, su reseña y la lista de reseñas

#### Scenario: Staff consulta
- **DADO** un técnico, supervisor o administrador con ámbito sobre la facultad del flujo
- **CUANDO** consulta las reseñas del flujo
- **ENTONCES** recibe el resumen en modo lectura

#### Scenario: Usuario ajeno
- **DADO** un usuario autenticado sin relación con el flujo
- **CUANDO** consulta las reseñas
- **ENTONCES** el sistema responde `403 SIN_PERMISO`

### Requirement: Bandeja consolidada de reseñas

El staff DEBE disponer de una vista consolidada de reseñas por módulo, con promedio, total, distribución, búsqueda y filtros, limitada a su facultad/ámbito.

#### Scenario: Técnico consulta su facultad
- **DADO** un técnico con rol en una facultad
- **CUANDO** abre la bandeja de reseñas
- **ENTONCES** ve las reseñas de Kipu/Kancha de su facultad
- **Y** no ve las de otra facultad

#### Scenario: Administrador global
- **DADO** un administrador global
- **CUANDO** consulta la bandeja sin facultad
- **ENTONCES** ve todas las facultades visibles
- **Y** puede filtrar por facultad

#### Scenario: Solicitante
- **DADO** un solicitante
- **CUANDO** intenta abrir la bandeja de reseñas
- **ENTONCES** el sistema responde `403`

### Requirement: Observación y rechazo de Kipu sin adjuntos

Kipu DEBE permitir observar o rechazar una solicitud sin archivos, siempre que exista una observación o motivo escrito. Marcar un requisito como `VISTO` DEBE seguir exigiendo archivo.

#### Scenario: Observar sin adjuntos
- **DADO** una solicitud sin archivos adjuntos
- **CUANDO** el staff envía una observación escrita
- **ENTONCES** la solicitud pasa a `OBSERVADO`

#### Scenario: Rechazar sin adjuntos
- **DADO** una solicitud sin archivos
- **CUANDO** el staff rechaza indicando el motivo
- **ENTONCES** la solicitud pasa a `RECHAZADO`

#### Scenario: Visto sin archivo
- **DADO** un requisito sin archivo
- **CUANDO** el staff intenta marcarlo como `VISTO`
- **ENTONCES** el sistema responde `400`

### Requirement: Satisfacción en dashboard

El dashboard DEBE incluir cantidad, promedio y distribución de reseñas por módulo, respetando el rango de fechas y la facultad seleccionada.

#### Scenario: Resumen general
- **DADO** un supervisor o administrador con acceso al dashboard
- **CUANDO** consulta el resumen
- **ENTONCES** ve el total y promedio de reseñas de Kipu y Kancha

#### Scenario: Panel por módulo
- **DADO** un rango de fechas y facultad
- **CUANDO** se abre la pestaña Kipu o Kancha
- **ENTONCES** se muestra la satisfacción y distribución de 1 a 5 estrellas del ámbito

# Spec Delta: Gestión y flujo de solicitudes

## Purpose

Gestiona el ciclo de vida de las solicitudes mediante transiciones de estado controladas, asignación de responsables, comentarios y evidencias de atención.

## ADDED Requirements

### Requirement: Transiciones de estado controladas

El sistema DEBE permitir únicamente las transiciones Registrada, En evaluación, Asignada, En atención, Resuelta y Cerrada en ese orden, rechazando cualquier salto u operación sobre estados inválidos. Historia: como supervisor, quiero que el flujo de estados sea controlado para asegurar la trazabilidad.

#### Scenario: Transición válida
- **DADO** que una solicitud está en estado "Registrada"
- **CUANDO** el supervisor la pasa a "En evaluación"
- **ENTONCES** el sistema actualiza el estado
- **Y** registra el cambio en el historial con usuario y fecha

#### Scenario: Transición inválida
- **DADO** que una solicitud está en estado "Registrada"
- **CUANDO** se intenta pasar directamente a "Resuelta"
- **ENTONCES** el sistema rechaza la operación con un mensaje de validación
- **Y** mantiene el estado original

### Requirement: Asignación de responsable

El sistema DEBE permitir que un Supervisor o Administrador asigne una solicitud a un Técnico activo, registrando al responsable y moviendo el estado a Asignada. Historia: como supervisor, quiero asignar solicitudes para distribuir la carga del equipo.

#### Scenario: Asignación correcta
- **DADO** que el supervisor selecciona un técnico activo
- **CUANDO** confirma la asignación
- **ENTONCES** el sistema registra al responsable y el estado "Asignada"

#### Scenario: Asignación por rol no autorizado
- **DADO** que un estudiante intenta asignar una solicitud
- **CUANDO** envía la petición
- **ENTONCES** el sistema deniega la operación con error de autorización

#### Scenario: Técnico inexistente o inactivo
- **DADO** que el supervisor indica un técnico inexistente o inactivo
- **CUANDO** confirma la asignación
- **ENTONCES** el sistema rechaza la operación con un mensaje de validación

### Requirement: Comentarios y evidencias de atención

El sistema DEBE permitir que los participantes autorizados agreguen comentarios y evidencias a la solicitud, conservándolos en orden cronológico; un comentario vacío DEBE rechazarse. Historia: como técnico, quiero comentar y adjuntar evidencias para dejar trazabilidad de la atención.

#### Scenario: Comentario registrado
- **DADO** que el técnico tiene una solicitud asignada
- **CUANDO** agrega un comentario con contenido
- **ENTONCES** el sistema guarda el comentario con autor y fecha
- **Y** lo muestra en el historial de la solicitud

#### Scenario: Comentario vacío
- **DADO** que el técnico envía un comentario sin contenido
- **CUANDO** confirma el envío
- **ENTONCES** el sistema muestra un mensaje de validación
- **Y** no registra el comentario

### Requirement: Cierre de solicitudes

Solo Supervisor o Administrador DEBEN poder cerrar una solicitud resuelta; una solicitud cerrada DEBE quedar en solo lectura y no admitir cambios de estado, comentarios ni evidencias.

#### Scenario: Cierre correcto
- **DADO** que una solicitud está en estado "Resuelta"
- **CUANDO** el supervisor la cierra
- **ENTONCES** el sistema cambia el estado a "Cerrada"
- **Y** bloquea nuevas modificaciones

#### Scenario: Modificación de solicitud cerrada
- **DADO** que una solicitud está "Cerrada"
- **CUANDO** un usuario intenta cambiar su estado o agregar comentarios
- **ENTONCES** el sistema rechaza la operación con un mensaje de validación

### Requirement: Historial de trazabilidad

El sistema DEBE mantener el historial completo de la solicitud (estados, responsable, comentarios y evidencias) con usuario y fecha de cada evento, visible para Técnico, Supervisor y Administrador.

#### Scenario: Historial completo
- **DADO** que una solicitud pasó por varios estados y tiene comentarios
- **CUANDO** el supervisor abre el detalle de la solicitud
- **ENTONCES** el sistema muestra la línea de tiempo con cada evento, usuario y fecha

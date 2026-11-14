# kancha-v1 Specification (delta)

## ADDED Requirements

### Requirement: Espacios y reservas

Kancha DEBE ofrecer un catálogo de espacios con disponibilidad, tarifa y reservas con validación de conflictos.

#### Scenario: Reservar un espacio
- **DADO** un espacio activo y un horario libre
- **CUANDO** el solicitante envía una reserva
- **ENTONCES** se registra en estado pendiente o aprobado según la configuración del espacio

#### Scenario: Horario ocupado
- **DADO** una reserva o bloqueo existente
- **CUANDO** se intenta reservar el mismo horario
- **ENTONCES** la operación se rechaza con conflicto de horario

#### Scenario: Aprobación
- **DADO** una reserva pendiente
- **CUANDO** el supervisor la aprueba o rechaza
- **ENTONCES** cambia el estado, se registra el evento y se notifica al solicitante

### Requirement: Incidencias con seguimiento

Kancha DEBE permitir reportar incidencias con categoría, prioridad, ubicación y foto, y atenderlas con estados y timeline.

#### Scenario: Reportar incidencia
- **DADO** un espacio o ubicación del campus
- **CUANDO** el solicitante registra una incidencia
- **ENTONCES** se crea en estado REPORTADO con fecha límite según prioridad

#### Scenario: Atención
- **DADO** una incidencia reportada
- **CUANDO** el técnico la asigna, atiende y resuelve
- **ENTONCES** se actualizan los estados, el timeline y las notificaciones

### Requirement: Mantenimiento y disponibilidad

El administrador DEBE mantener espacios y categorías, y Kancha DEBE estar disponible desde el hub.

#### Scenario: Mantenimiento
- **DADO** un ADMIN global o acotado
- **CUANDO** abre el mantenimiento de Kancha
- **ENTONCES** puede editar espacios y categorías de su ámbito

#### Scenario: Acceso desde Inicio
- **DADO** un usuario autenticado
- **CUANDO** abre el hub
- **ENTONCES** Kancha aparece disponible con accesos a espacios e incidencias

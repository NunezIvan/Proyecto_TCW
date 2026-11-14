# Spec Delta: Servicios transversales (correcciones)

## MODIFIED Requirements

### Requirement: Bandeja central de notificaciones

El sistema DEBE mostrar la bandeja de notificaciones en un **modal** abierto desde la campana del header, listando tipo, mensaje, fecha y estado de lectura, con un contador de no leídas y la acción de marcar como leída; NO DEBE existir una sección ni una ruta dedicada en el menú. Historia: como usuario, quiero ver mis notificaciones al instante desde cualquier pantalla.

#### Scenario: Listado con contador
- **DADO** que el usuario tiene notificaciones no leídas
- **CUANDO** abre la bandeja desde la campana del header
- **ENTONCES** ve la lista ordenada por fecha
- **Y** ve el contador de no leídas

#### Scenario: Marcar como leída
- **DADO** que el usuario tiene el modal de notificaciones abierto
- **CUANDO** marca una notificación como leída
- **ENTONCES** el sistema actualiza su estado
- **Y** el contador del header se reduce

#### Scenario: Sin desplazamiento de fondo
- **DADO** que el modal de notificaciones está abierto
- **CUANDO** el usuario gira la rueda del ratón
- **ENTONCES** el contenido del fondo no se desplaza

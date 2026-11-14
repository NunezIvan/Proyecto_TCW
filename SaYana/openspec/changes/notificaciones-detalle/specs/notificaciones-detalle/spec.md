# notificaciones-detalle Specification (delta)

## ADDED Requirements

### Requirement: Historial y detalle por origen

La notificación DEBE indicar su origen (subsistema o general) y ofrecer un detalle con la información de la entidad asociada.

#### Scenario: Icono por origen
- **DADO** el historial de notificaciones
- **CUANDO** se listan las notificaciones
- **ENTONCES** cada una muestra el logo del subsistema con su color o la marca SaYana si es general

#### Scenario: Detalle de una notificación
- **DADO** una notificación de una solicitud Kipu
- **CUANDO** se pulsa “Ver detalle”
- **ENTONCES** el modal muestra la información de la notificación y de la solicitud, y permite ir a la solicitud

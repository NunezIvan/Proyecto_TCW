# Spec Delta: Shell — navegación (correcciones)

## MODIFIED Requirements

### Requirement: Acciones universales en el header

El header DEBE ofrecer acceso permanente a la búsqueda global, las notificaciones (que abren su modal), el cambio de tema y el menú de usuario; NO DEBE incluir un conmutador de aplicaciones. 

#### Scenario: Utilidades disponibles
- **DADO** que el usuario está en cualquier pantalla autenticada
- **CUANDO** observa el header
- **ENTONCES** ve la búsqueda, las notificaciones con contador, el cambio de tema y su menú de usuario
- **Y** no ve un botón de cambio de aplicación

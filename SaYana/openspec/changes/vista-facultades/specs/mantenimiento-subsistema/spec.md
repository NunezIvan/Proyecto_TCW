# mantenimiento-subsistema Specification (delta)

## ADDED Requirements

### Requirement: Mantenimiento accesible desde el subsistema

El sistema DEBE ofrecer un botón circular flotante en la esquina inferior derecha de los subsistemas, visible para `ADMINISTRADOR` y `SUPERVISOR`, que despliegue las secciones de mantenimiento y las abra en un drawer lateral.

#### Scenario: Abrir una sección
- **DADO** un administrador en Katu
- **CUANDO** pasa el cursor por el botón de mantenimiento y elige "Servicios"
- **ENTONCES** se abre el drawer con la pestaña de Servicios sin salir del subsistema

### Requirement: Facultades en el mantenimiento

El mantenimiento DEBE permitir consultar las facultades y, al administrador, crearlas, editarlas y eliminarlas.

#### Scenario: Administrador agrega una facultad
- **DADO** un administrador en la pestaña Facultades
- **CUANDO** crea una facultad con código y nombre
- **ENTONCES** aparece en el selector "Vista para"

#### Scenario: Supervisor solo lectura
- **DADO** un supervisor
- **CUANDO** abre el mantenimiento
- **ENTONCES** no ve acciones de escritura

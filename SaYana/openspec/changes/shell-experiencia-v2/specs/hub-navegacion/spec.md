# Spec Delta: Navegación del ecosistema (correcciones)

## MODIFIED Requirements

### Requirement: App switcher con transiciones

El cambio de aplicación DEBE realizarse desde el panel lateral, mostrando solo las aplicaciones permitidas por el rol, y DEBE ejecutar una transición animada que identifique el módulo destino con su color y su logo. Historia: como usuario, quiero cambiar de aplicación desde el menú con una transición clara.

#### Scenario: Cambio de aplicación con transición
- **DADO** que el usuario está en el hub y tiene acceso a Kancha
- **CUANDO** selecciona Kancha en el panel lateral
- **ENTONCES** el sistema reproduce la transición con la identidad visual de Kancha
- **Y** carga la aplicación destino

#### Scenario: Módulo no permitido
- **DADO** que el usuario no tiene permiso para Katu
- **CUANDO** abre el panel lateral
- **ENTONCES** Katu no aparece como opción disponible

### Requirement: Contexto del módulo activo

La interfaz DEBE indicar de forma persistente el módulo activo mediante su nombre y color, en el breadcrumb del header y en el resaltado del panel lateral. 

#### Scenario: Indicador de módulo activo
- **DADO** que el usuario se encuentra dentro de un módulo
- **CUANDO** navega por sus pantallas
- **ENTONCES** el breadcrumb muestra el nombre del módulo con su color
- **Y** el panel lateral resalta la aplicación activa

## ADDED Requirements

### Requirement: Información de la aplicación al pasar el cursor

Al pasar el cursor (o enfocar) una aplicación del panel lateral, el sistema DEBE mostrar un panel pequeño con su logo completo y una descripción breve, usando el color del subsistema. 

#### Scenario: Información de la aplicación
- **DADO** que el usuario pasa el cursor sobre una aplicación del panel
- **CUANDO** el cursor se mantiene sobre el ítem
- **ENTONCES** aparece un panel con el logo completo y la descripción
- **Y** el panel respeta el color del subsistema

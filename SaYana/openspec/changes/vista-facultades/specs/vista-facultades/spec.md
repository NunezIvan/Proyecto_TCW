# vista-facultades Specification (delta)

## ADDED Requirements

### Requirement: Selector "Vista para" por facultad

El sistema DEBE ofrecer en el topbar un selector "Vista para" que abra un modal con el árbol de facultades de la universidad, reemplace al buscador de comandos y persista la selección.

#### Scenario: Elegir una facultad
- **DADO** un usuario autenticado
- **CUANDO** elige una facultad en "Vista para"
- **ENTONCES** los precios y resultados de los subsistemas se calculan para esa facultad

#### Scenario: Sin buscador de comandos
- **DADO** el topbar
- **CUANDO** se revisa su contenido
- **ENTONCES** no existe el buscador ⌘K y sí el selector "Vista para"

### Requirement: Breadcrumb jerárquico

El breadcrumb DEBE mostrar siempre `SaYana` primero, luego la sección (subsistema, Cuenta o Administración) y la página actual.

#### Scenario: Dentro de un subsistema
- **DADO** que el usuario está en "Para ti" de Katu
- **CUANDO** revisa el breadcrumb
- **ENTONCES** ve `SaYana / Katu / Para ti`

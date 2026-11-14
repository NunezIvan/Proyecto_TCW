# Spec Delta: Perfil del usuario

## Purpose

Gestión de la cuenta del usuario dentro del ecosistema: datos, seguridad y preferencias.

## ADDED Requirements

### Requirement: Menú de usuario

El header DEBE mostrar un menú de usuario con su identidad (avatar, nombre y rol) y accesos a perfil, preferencias y cierre de sesión. Historia: como usuario, quiero acceder a mi cuenta desde cualquier pantalla.

#### Scenario: Abrir el menú de usuario
- **DADO** que el usuario está autenticado
- **CUANDO** abre su menú en el header
- **ENTONCES** ve su nombre, su rol y las opciones de perfil, preferencias y cerrar sesión

### Requirement: Página de perfil

El sistema DEBE permitir ver y editar los datos de la cuenta (nombres/razón social, correo de contacto, teléfono), cambiar la contraseña y consultar las sesiones activas. 

#### Scenario: Editar datos de la cuenta
- **DADO** que el usuario está en su perfil
- **CUANDO** actualiza sus datos y guarda
- **ENTONCES** el sistema persiste los cambios
- **Y** el nombre del menú se actualiza

#### Scenario: Cambio de contraseña
- **DADO** que el usuario está en la sección de seguridad
- **CUANDO** ingresa su contraseña actual y una nueva válida
- **ENTONCES** el sistema actualiza la contraseña
- **Y** confirma la operación

#### Scenario: Contraseña actual incorrecta
- **DADO** que el usuario intenta cambiar su contraseña
- **CUANDO** la contraseña actual es incorrecta
- **ENTONCES** el sistema rechaza el cambio con un mensaje

#### Scenario: Sesiones activas
- **DADO** que el usuario abre la sección de sesiones
- **CUANDO** la consulta
- **ENTONCES** ve la lista de sesiones con su fecha de emisión y expiración

### Requirement: Preferencias del usuario

El perfil DEBE permitir elegir preferencias de tema y de notificaciones, aplicadas de inmediato. 

#### Scenario: Preferencia de tema
- **DADO** que el usuario está en sus preferencias
- **CUANDO** elige tema claro u oscuro
- **ENTONCES** el sistema aplica el tema de inmediato y lo recuerda

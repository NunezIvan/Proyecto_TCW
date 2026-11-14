# Spec Delta: Navegación del ecosistema

## Purpose

Navegación entre las aplicaciones del ecosistema (Hub, Katu, Kipu, Kancha) con transiciones claras, protección por rol y contexto del módulo activo.

## ADDED Requirements

### Requirement: App switcher con transiciones

El hub DEBE ofrecer un conmutador de aplicaciones que muestre solo los módulos permitidos por el rol y ejecute una transición animada al cambiar, identificando el módulo destino con su color. Historia: como usuario, quiero cambiar de aplicación con una transición clara para saber dónde estoy.

#### Scenario: Cambio de aplicación con transición
- **DADO** que el usuario está en el hub y tiene acceso a Kancha
- **CUANDO** selecciona Kancha en el conmutador
- **ENTONCES** el sistema reproduce la transición animada con la identidad visual de Kancha
- **Y** carga la aplicación destino

#### Scenario: Módulo no permitido
- **DADO** que el usuario no tiene permiso para Katu
- **CUANDO** abre el conmutador
- **ENTONCES** Katu no aparece como opción disponible

### Requirement: Navegación protegida

Cada aplicación DEBE exigir una sesión activa y el rol adecuado; sin sesión DEBE redirigir a la landing o al login, y con sesión sin permiso DEBE mostrar un mensaje de acceso denegado. 

#### Scenario: Acceso sin sesión
- **DADO** que un visitante sin sesión intenta abrir una aplicación del ecosistema
- **CUANDO** accede a la ruta
- **ENTONCES** el sistema lo redirige al acceso correspondiente

#### Scenario: Acceso con sesión sin permiso
- **DADO** que un usuario autenticado sin permisos intenta abrir un módulo restringido
- **CUANDO** accede a la ruta
- **ENTONCES** el sistema muestra un mensaje de acceso denegado
- **Y** no carga el contenido del módulo

### Requirement: Contexto del módulo activo

La interfaz DEBE indicar de forma persistente el módulo activo mediante su nombre y color institucional. 

#### Scenario: Indicador de módulo activo
- **DADO** que el usuario se encuentra dentro de un módulo
- **CUANDO** navega por sus pantallas
- **ENTONCES** la interfaz mantiene visible el nombre y color del módulo activo

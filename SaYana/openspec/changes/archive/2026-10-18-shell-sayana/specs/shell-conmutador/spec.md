# Spec Delta: Conmutador de aplicaciones

## Purpose

Cambio de aplicación dentro del ecosistema mediante un launcher visual y una paleta de comandos.

## ADDED Requirements

### Requirement: Launcher de aplicaciones

El shell DEBE ofrecer un launcher que muestre las aplicaciones permitidas por el rol con su identidad visual (color y marca), permitiendo cambiar de aplicación con una transición. Historia: como usuario, quiero ver y elegir a qué aplicación del ecosistema entrar.

#### Scenario: Abrir el launcher
- **DADO** que el usuario está autenticado
- **CUANDO** abre el conmutador desde el header
- **ENTONCES** ve las fichas de las aplicaciones permitidas por su rol
- **Y** la aplicación activa aparece marcada

#### Scenario: Cambiar de aplicación
- **DADO** que el launcher está abierto
- **CUANDO** el usuario elige otra aplicación
- **ENTONCES** el sistema reproduce la transición con el color del destino
- **Y** carga la aplicación elegida

### Requirement: Command palette

El sistema DEBE ofrecer una paleta de comandos (⌘K / Ctrl+K) para navegar y ejecutar acciones por teclado, con resultados agrupados y accesos recientes. 

#### Scenario: Abrir con teclado
- **DADO** que el usuario está en el área autenticada
- **CUANDO** pulsa ⌘K o Ctrl+K
- **ENTONCES** se abre la paleta con el foco en el campo de búsqueda

#### Scenario: Navegar por resultados
- **DADO** que la paleta está abierta
- **CUANDO** el usuario escribe
- **ENTONCES** los resultados se filtran y agrupan por tipo
- **Y** puede recorrerlos con las flechas y confirmar con Enter

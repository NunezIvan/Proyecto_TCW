# Spec Delta: Conmutador del shell (correcciones)

## REMOVED Requirements

### Requirement: Launcher de aplicaciones

**Motivo**: el cambio de aplicación se traslada al panel lateral (con transición) y a la paleta ⌘K; el launcher del header se retira.

## MODIFIED Requirements

### Requirement: Command palette

El sistema DEBE ofrecer una paleta de comandos (⌘K / Ctrl+K) para navegar, **cambiar de aplicación** y ejecutar acciones por teclado, con resultados agrupados y accesos recientes. 

#### Scenario: Abrir con teclado
- **DADO** que el usuario está en el área autenticada
- **CUANDO** pulsa ⌘K o Ctrl+K
- **ENTONCES** se abre la paleta con el foco en el campo de búsqueda

#### Scenario: Navegar por resultados
- **DADO** que la paleta está abierta
- **CUANDO** el usuario escribe
- **ENTONCES** los resultados se filtran y agrupan por tipo
- **Y** puede recorrerlos con las flechas y confirmar con Enter

#### Scenario: Cambiar de aplicación por teclado
- **DADO** que la paleta está abierta
- **CUANDO** el usuario busca y elige otra aplicación
- **ENTONCES** el sistema cambia de aplicación con su transición

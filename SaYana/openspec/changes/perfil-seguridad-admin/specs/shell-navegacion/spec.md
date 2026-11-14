# Spec Delta: Navegación del shell (correcciones)

## ADDED Requirements

### Requirement: Sección Cuenta

El panel lateral DEBE ofrecer la sección **Cuenta** con los ítems **Mi perfil**, **Seguridad** y **Preferencias** separados, resaltando el ítem activo según la pestaña del perfil. Historia: como usuario, quiero acceder directamente a mi perfil, mi seguridad y mis preferencias.

#### Scenario: Ítems de Cuenta
- **DADO** que el usuario observa el panel lateral
- **CUANDO** mira la sección Cuenta
- **ENTONCES** ve Mi perfil, Seguridad y Preferencias como ítems separados

#### Scenario: Ítem activo por pestaña
- **DADO** que el usuario abre la pestaña Seguridad de su perfil
- **CUANDO** el panel lateral se renderiza
- **ENTONCES** el ítem Seguridad aparece resaltado

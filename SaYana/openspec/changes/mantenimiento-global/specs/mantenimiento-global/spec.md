# mantenimiento-global Specification (delta)

## ADDED Requirements

### Requirement: Mantenimiento global por subsistema

El mantenimiento DEBE tener una única entrada global en Administración y NO un FAB por subsistema, y DEBE permitir elegir el subsistema a mantener.

#### Scenario: Sin FAB en Katu
- **DADO** un administrador en Katu
- **CUANDO** revisa la pantalla
- **ENTONCES** no hay icono flotante de mantenimiento y sí una opción “Mantenimiento” en el sidebar

#### Scenario: Selección de subsistema
- **DADO** la página de mantenimiento
- **CUANDO** se elige Katu
- **ENTONCES** se muestran sus tabs (Servicios · Packs · Categorías · Precios · Facultades) y su tabla

#### Scenario: Subsistema no implementado
- **DADO** la página de mantenimiento
- **CUANDO** se elige Kipu o Kancha
- **ENTONCES** se muestra “Próximamente” y se puede volver a Katu

#### Scenario: Enlace heredado
- **DADO** un enlace a `/admin/katu`
- **CUANDO** se abre
- **ENTONCES** redirige a `/admin/mantenimiento?subsistema=katu`

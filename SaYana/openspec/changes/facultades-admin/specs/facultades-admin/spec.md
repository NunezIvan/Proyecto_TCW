# facultades-admin Specification (delta)

## ADDED Requirements

### Requirement: Facultades fuera del mantenimiento

Las facultades DEBEN administrarse en una página propia de Administración y no dentro del mantenimiento de un subsistema.

#### Scenario: Acceso desde Administración
- **DADO** un ADMIN global autenticado
- **CUANDO** abre Administración
- **ENTONCES** ve la opción Facultades y su página permite crear, editar y eliminar facultades

#### Scenario: Mantenimiento sin facultades
- **DADO** el mantenimiento de Katu
- **CUANDO** se revisan sus pestañas
- **ENTONCES** solo aparecen Servicios, Packs, Categorías y Precios por facultad

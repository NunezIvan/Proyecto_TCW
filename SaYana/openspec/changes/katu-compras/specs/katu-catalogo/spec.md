# katu-catalogo Specification (delta)

## ADDED Requirements

### Requirement: Catálogo segmentado por perfil y facultad

El sistema DEBE listar los servicios y tasas activos con su categoría, tipo (TRAMITE/SERVICIO), precio efectivo y cantidad de trámites incluidos, y DEBE permitir buscar, filtrar por categoría/tipo, ordenar y paginar.

#### Scenario: Listado con precio efectivo
- **DADO** un usuario interno de la facultad FISI
- **CUANDO** abre el catálogo
- **ENTONCES** ve los servicios con el precio que corresponde a su perfil y facultad

#### Scenario: Búsqueda y filtros
- **DADO** el catálogo con varias categorías
- **CUANDO** busca un término o elige una categoría
- **ENTONCES** la lista se filtra y se mantiene la paginación

### Requirement: Trámites y packs

El sistema DEBE exponer los servicios de tipo TRAMITE como trámites y DEBE listar los packs con su precio especial y los servicios que incluyen.

#### Scenario: Pack con detalle
- **DADO** un pack activo
- **CUANDO** el usuario abre su detalle
- **ENTONCES** ve los servicios incluidos y el precio del pack frente al individual

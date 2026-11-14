# katu-para-ti Specification (delta)

## ADDED Requirements

### Requirement: Portada personalizada "Para ti"

El sistema DEBE exponer una portada que salude al usuario y muestre recomendaciones según su facultad, los servicios más pedidos y los packs activos, manteniendo el catálogo completo accesible.

#### Scenario: Recomendados con precio de facultad
- **DADO** un usuario con `unidep_codigo` y precios por facultad configurados
- **CUANDO** abre "Para ti"
- **ENTONCES** ve en "Recomendado para ti" los servicios con el precio de su facultad

#### Scenario: Sección de populares sin compras previas
- **DADO** un catálogo sin órdenes pagadas
- **CUANDO** abre "Para ti"
- **ENTONCES** la sección "Los más pedidos" se completa con servicios activos (no queda vacía)

### Requirement: Navegación del módulo

La navegación del módulo DEBE ofrecer `Para ti`, `Trámites` y `Packs`, sin la opción "Catálogo".

#### Scenario: Opciones del header
- **DADO** un usuario en Katu
- **CUANDO** revisa el header del módulo
- **ENTONCES** ve `Para ti · Trámites · Packs` y el carrito como icono con badge

### Requirement: Imágenes de servicios y packs

El sistema DEBE permitir asociar una imagen a servicios y packs y DEBE mostrarla en las cards y en el detalle, con un placeholder cuando no exista.

#### Scenario: Card con imagen
- **DADO** un servicio con imagen
- **CUANDO** se lista en el catálogo
- **ENTONCES** la card muestra la imagen cargada

#### Scenario: Sin imagen
- **DADO** un servicio sin imagen
- **CUANDO** se lista
- **ENTONCES** la card muestra un placeholder con el ícono de su categoría

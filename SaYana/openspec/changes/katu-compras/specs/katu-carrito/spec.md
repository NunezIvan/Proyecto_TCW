# katu-carrito Specification (delta)

## ADDED Requirements

### Requirement: Carrito persistente por usuario

El sistema DEBE mantener un carrito por usuario con sus ítems (servicio o pack), cantidad, precio unitario y subtotal, y DEBE actualizar el contador que se muestra en el header del módulo.

#### Scenario: Agregar un servicio
- **DADO** que el usuario está en el catálogo
- **CUANDO** agrega un servicio
- **ENTONCES** el ítem aparece en el carrito
- **Y** el badge del carrito se incrementa

#### Scenario: Cambiar cantidad o quitar
- **DADO** un ítem en el carrito
- **CUANDO** cambia la cantidad o lo elimina
- **ENTONCES** el subtotal y el badge se recalculan

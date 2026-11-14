# katu-admin Specification (delta)

## ADDED Requirements

### Requirement: Mantenimiento del catálogo por rol

El sistema DEBE ofrecer un mantenimiento de Katu donde el `ADMINISTRADOR` crea, edita, activa/desactiva y elimina servicios, packs, categorías y precios por facultad, y el `SUPERVISOR` solo consulta.

#### Scenario: Administrador edita un servicio
- **DADO** un administrador autenticado
- **CUANDO** crea o edita un servicio con su imagen
- **ENTONCES** el cambio se refleja en el catálogo

#### Scenario: Supervisor en solo lectura
- **DADO** un supervisor autenticado
- **CUANDO** abre el mantenimiento
- **ENTONCES** ve el listado sin acciones de escritura, y la API rechaza las mutaciones con `403`

### Requirement: Gestión de imágenes

El mantenimiento DEBE permitir subir, cambiar y quitar la imagen de un servicio o pack.

#### Scenario: Subida válida
- **DADO** un archivo JPG/PNG/WebP de hasta 2 MB
- **CUANDO** se sube desde el formulario
- **ENTONCES** se guarda y se muestra la vista previa y la imagen pública

#### Scenario: Formato no permitido
- **DADO** un archivo que no es imagen
- **CUANDO** se intenta subir
- **ENTONCES** la operación se rechaza con un mensaje

### Requirement: Packs y precios por facultad

El mantenimiento DEBE permitir editar los servicios incluidos en un pack y los precios especiales por facultad, validando montos y unicidad.

#### Scenario: Pack con ítems
- **DADO** un pack con servicios y cantidades
- **CUANDO** se guarda
- **ENTONCES** el pack conserva exactamente sus ítems

#### Scenario: Precio duplicado
- **DADO** un precio ya configurado para un servicio y facultad
- **CUANDO** se intenta crear otro igual
- **ENTONCES** se responde `409`

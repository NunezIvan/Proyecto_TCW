# Design — Katu "Para ti" + imágenes + mantenimiento

## Portada "Para ti"

- `GET /api/katu/para-ti` devuelve `nombre`, `facultad`, `recomendados`, `populares` y `packs`.
- **Recomendados**: servicios con `katu_precio` para el `unidep_codigo` del usuario (precio de su facultad). Si no hay overrides, se usan los primeros servicios activos.
- **Populares**: suma de cantidades en `katu_orden_item` de órdenes `PAGADA` agrupadas por `servicio_id`. Si aún no hay compras, se completa con servicios activos para no dejar la sección vacía.
- **Packs**: los packs activos.
- La vista incluye el catálogo completo (buscador, categorías, orden, paginación) debajo de las secciones.

## Imágenes

- `ServicioKatu.imagen` ya existía; se agrega `PackKatu.imagen` (V13).
- `POST /api/katu/admin/imagenes` (multipart, JPG/PNG/WebP, máx. 2 MB) guarda en `sayana.uploads.dir/katu/{uuid}` y devuelve la ruta relativa `/api/katu/imagenes/{archivo}`.
- `WebConfig` sirve esa carpeta como recurso estático y `SecurityConfig` la deja pública (un `<img>` no envía el JWT).
- El frontend resuelve rutas `/api/...` con `BASE` (`urlImagen`) y muestra un placeholder con el ícono de la categoría si no hay imagen.

## Mantenimiento

- `KatuAdminController` (`/api/katu/admin`): lectura con `ADMINISTRADOR|SUPERVISOR`; escritura con `ADMINISTRADOR`.
- CRUD de servicios, packs (con reemplazo de ítems), categorías y precios por facultad; validaciones (código único, precios ≥ 0, pack con ≥ 1 ítem, unicidad de precio servicio+facultad).
- Las eliminaciones con dependencias (servicio en packs/órdenes, categoría con servicios) responden `409` y se sugiere desactivar.
- En el frontend, `puedeEditar` oculta las acciones de escritura para el supervisor.

## Populares

- Se agrega `servicio_id` a `katu_orden_item` y se completa al crear la orden desde el carrito. Los ítems de pack quedan sin servicio (el pack tiene su propia sección).

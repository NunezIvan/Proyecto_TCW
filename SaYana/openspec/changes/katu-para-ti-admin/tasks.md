# Tasks — Katu "Para ti" + imágenes + mantenimiento

## 1. Datos
- [x] 1.1 Migración V13: `katu_pack.imagen` y `katu_orden_item.servicio_id` (FK + índice).

## 2. Backend
- [x] 2.1 `ParaTiResponse` y `KatuCatalogoService.paraTi` (recomendados, populares, packs).
- [x] 2.2 `OrdenItemRepository.populares` y `OrdenService` setea el servicio del ítem.
- [x] 2.3 DTOs de alta/edición y `KatuAdminService` (servicios, packs + ítems, categorías, precios).
- [x] 2.4 `KatuImagenService` + `WebConfig` + `SecurityConfig` (imágenes públicas).
- [x] 2.5 `KatuAdminController` con `@PreAuthorize` (admin edita, supervisor lee).

## 3. Frontend
- [x] 3.1 Nav `Para ti · Trámites · Packs` y portada personalizada.
- [x] 3.2 `CatalogoLista` reutilizable y cards con imagen (servicio/pack) + placeholders.
- [x] 3.3 Detalle de servicio/pack con banner de imagen.
- [x] 3.4 Mantenedor `/admin/katu` con tabs, diálogos y carga de imagen.
- [x] 3.5 Sidebar: "Mantenimiento Katu" en Administración (admin/supervisor).

## 4. Verificación
- [x] 4.1 Tests backend (`KatuAdminApiTest`, `ParaTiApiTest`) → 71/71.
- [x] 4.2 E2E (`verify-katu` 17, `verify-katu-admin` 9) + resto de la suite sin regresiones.
- [x] 4.3 Build + lint y evidencia (58, 59).

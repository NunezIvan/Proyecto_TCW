# Tasks — Vista por facultad y mantenimiento

## 1. Backend
- [x] 1.1 Migración V14: catálogo `facultad` + seed UNMSM.
- [x] 1.2 CRUD de facultades (`/api/hub/facultades`, `/api/hub/admin/facultades`).
- [x] 1.3 `KatuCatalogoService/Controller` con `facultad` y `q` (para-ti, catálogo, servicio, packs).
- [x] 1.4 Carrito: el precio usa la facultad de la vista; `UsuarioResumen` expone facultad/código.

## 2. Frontend (shell)
- [x] 2.1 `VistaProvider` + `VistaSelector` (modal con TreeSelect) en el topbar.
- [x] 2.2 Breadcrumb jerárquico `SaYana → sección → página`.
- [x] 2.3 Eliminación del buscador/paleta ⌘K.
- [x] 2.4 `MaintenanceFab` + drawer; se quita del sidebar.

## 3. Frontend (Katu)
- [x] 3.1 Buscador + TreeSelect de facultades en el header del módulo.
- [x] 3.2 “Para ti” sin “Explora el catálogo” y con resultados de búsqueda.
- [x] 3.3 Pestaña **Facultades** y dropdown de facultad en Precios.

## 4. Verificación
- [x] 4.1 Tests backend 71/71.
- [x] 4.2 E2E: `verify-vista` 14, `verify-katu` 17, `verify-katu-admin` 9 y suite completa 110/110.
- [x] 4.3 Build + lint; evidencia 60–63.

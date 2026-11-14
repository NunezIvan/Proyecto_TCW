# Change: Vista por facultad, navegación y mantenimiento en el subsistema

## Why

El topbar tenía un buscador de comandos (⌘K) que no aportaba contexto organizacional, el breadcrumb no reflejaba la jerarquía del ecosistema (repetía el módulo) y el mantenimiento vivía en el sidebar como una página aparte. Katu, además, mezclaba la portada "Para ti" con el catálogo completo.

## What Changes

- **“Vista para”** en el topbar (reemplaza el buscador ⌘K): modal con el árbol `UNMSM → Facultades`; la facultad elegida define precios y resultados de los subsistemas. Se comparte con el TreeSelect de Katu.
- **Breadcrumb jerárquico**: siempre `SaYana → sección → página` (p. ej. `SaYana / Katu / Para ti`, `SaYana / Cuenta / Mis comprobantes`).
- **Catálogo de facultades** (tabla + seed UNMSM), consumido por el selector, el header de Katu y el mantenimiento.
- **Katu**: buscador + TreeSelect de facultades en el header del módulo; “Para ti” muestra recomendados/populares/packs/resultados y **se elimina “Explora el catálogo”**.
- **Mantenimiento como FAB**: botón circular (inferior derecha) en el subsistema que despliega las secciones y abre un **drawer** (`Servicios · Packs · Categorías · Precios · Facultades`); se retira del sidebar.

## Impact

- Affected specs: `vista-facultades`, `mantenimiento-subsistema`.
- Affected code:
  - Backend: migración `V14` (`facultad`), `Facultad*`, `KatuCatalogoService/Controller` (facultad + `q`), `AgregarItemRequest`/`CarritoService`, `UsuarioResumen`.
  - Frontend: `lib/vista.jsx`, `components/{VistaSelector,Breadcrumbs,MaintenanceFab}.jsx`, `ModuleHeader.jsx`, `lib/{katu,katuAdmin}.js`, `pages/katu/{ParaTi,CatalogoLista}.jsx`, `components/katu/KatuMantenimiento.jsx`, `pages/admin/katu/*`, `layout/{AppTopbar,AppLayout,AppSidebar}.jsx`, CSS.

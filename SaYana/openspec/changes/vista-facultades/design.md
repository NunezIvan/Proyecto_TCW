# Design — Vista por facultad y mantenimiento

- **Fuente de facultades**: tabla `facultad` (V14) con códigos y nombres UNMSM (FISI conserva `F0620`), editable desde el mantenimiento.
- **Estado**: `VistaProvider` (`sayana.vista`) con la facultad seleccionada; por defecto la del usuario (`UsuarioResumen.unidepCodigo`) o “Todas”.
- **Precios**: `KatuCatalogoService.precio(servicio, usuario, facultad)`: con facultad se usa su override (`katu_precio`) o el precio interno; sin facultad se mantiene la regla por perfil del usuario. El carrito recibe la facultad al agregar para que el precio mostrado coincida.
- **Breadcrumb**: mapa de rutas a `sección → página`; `SaYana` siempre primero con punto guinda; el subsistema con su color y enlace a su índice.
- **Katu**: `q` en la URL (`/katu?q=…`), leído por el header y por “Para ti”; `GET /api/katu/para-ti?q&facultad` devuelve `resultados` cuando hay búsqueda.
- **Mantenimiento**: `MaintenanceFab` en rutas de subsistema para ADMINISTRADOR/SUPERVISOR; el drawer reutiliza `KatuMantenimiento` (mismo componente que `/admin/katu`) y abre en la pestaña elegida.

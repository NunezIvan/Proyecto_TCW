# Tasks — Roles por facultad

## 1. Datos
- [x] 1.1 Migración V15 con `usuario_facultad_rol`, FKs y seeds (admin acotado; técnico F0601→F0620/F0607).
- [x] 1.2 Entidad/repositorio y `PermisoService` (ámbitos, roles efectivos, facultad efectiva, capacidades).

## 2. Backend
- [x] 2.1 `UsuarioResumen`/`AmbitoResumen` y `/me`/perfil con roles globales + ámbitos.
- [x] 2.2 Katu: facultad efectiva validada, precio interno/externo y carrito/órdenes solo SOLICITANTE.
- [x] 2.3 Mantenimiento: lectura por ámbito y precios de la facultad del admin acotado.
- [x] 2.4 Usuarios y dashboard por facultad; borrado de facultad en uso bloqueado.
- [x] 2.5 Tests (82) de permisos, 403, caso cruzado y tarifa externa.

## 3. Frontend
- [x] 3.1 `lib/permisos`, `usePermisos` y `VistaProvider`/`VistaSelector` (fija, selector, sin facultad, validación).
- [x] 3.2 Rutas por capacidad y sidebar con los 4 sistemas + Administración según rol.
- [x] 3.3 Katu con compra habilitada para todos los roles (modo prueba); carrito/ticket/mis compras protegidos por sesión.
- [x] 3.4 Usuarios/precios/dashboard acotados; acciones rápidas por rol; mantenimiento global en el sidebar.

## 4. Verificación
- [x] 4.1 `verify-ambitos` (28) + rework `verify-vista` (16); suite 169/169 en 14 scripts.
- [x] 4.2 Evidencia 71–74; README/DESIGN.

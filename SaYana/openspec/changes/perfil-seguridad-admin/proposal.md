# Proposal: Perfil, seguridad y administración

## Why

El perfil del usuario era mínimo (nombres, apellidos y un teléfono) y mostraba el formulario directamente; la seguridad solo listaba sesiones sin información de dispositivo ni forma de cerrarlas; el área de catálogos exponía un CRUD genérico (incluido un catálogo de parámetros) que no corresponde al modelo del sistema; y quedaban detalles de identidad por pulir (la greca se veía segmentada y solo en el borde superior; en modo oscuro algunas tarjetas conservaban fondo claro y su texto quedaba ilegible).

## What Changes

- **Perfil completo**: la pestaña **Datos** muestra primero una **vista** con todos los datos agrupados y un botón **Editar perfil** que abre el formulario con los campos personales, de contacto y de ubicación; el tipo/número de documento y el correo institucional son de solo lectura.
- **Seguridad con dispositivos y sesiones**: lista de sesiones con **dispositivo (SO + navegador + tipo), ubicación/IP, última actividad y "Este dispositivo"**, con acciones para **cerrar una sesión** y **cerrar todas las demás**.
- **Administración**: se **retira** el CRUD de catálogos y el catálogo de **Parámetros**; **Tipos de documento** pasa a ser una lista **fija (DNI, RUC, CE, PAS) de solo lectura** y **Roles** se separa en su propia sección (listado, con la gestión de permisos para después).
- **Identidad**: la greca pasa a ser un **marco continuo en los cuatro lados** de las tarjetas (reemplaza la franja superior) y en **modo oscuro** las tarjetas del ecosistema adoptan superficies oscuras (texto legible).
- **Cuenta** en el panel lateral: **Mi perfil · Seguridad · Preferencias** como ítems separados.

## Capabilities

### New Capabilities

- `hub-perfil`: vista y edición del perfil con datos personales, de contacto y ubicación.
- `hub-seguridad`: dispositivos y sesiones del usuario, con cierre de sesiones.

### Modified Capabilities

- `hub-administracion`: catálogos → tipos de documento fijos (solo lectura) y roles en sección aparte; se elimina Parámetros.
- `shell-identidad`: greca como marco continuo de cuatro lados y modo oscuro con superficies adaptadas.
- `shell-navegacion`: la sección Cuenta se divide en Mi perfil, Seguridad y Preferencias.

## Impact

- **Backend**: migración V7 (columnas de perfil y de sesión; retiro de `parametro`; datos de ejemplo), `PerfilService`/`PerfilController` (perfil ampliado, sesiones con dispositivo y revocación), `CatalogoService`/`CatalogoController` (solo lectura) y `AuthService` (registro de dispositivo/IP al emitir sesión) + pruebas.
- **Frontend**: `pages/Perfil.jsx` (vista/edición/seguridad), `pages/admin/TiposDocumento.jsx` y `Roles.jsx` (nuevos), `layout/AppSidebar.jsx`, `components/MarcoGreca.jsx` y `components/GrecaDivider.jsx` (meandro continuo) y `theme/`.
- **Documentación**: README y evidencia (claro/oscuro).

# Change: Roles por facultad (ámbitos) y capacidades por subsistema

## Why

El modelo de roles era global: cualquier usuario con un rol accedía a todos los datos y la “Vista para” permitía a un solicitante cambiar de facultad y obtener precios de otra. Los roles de gestión y atención deben ejercerse en una **facultad concreta (ámbito)** que puede ser distinta de la adscripción, y cada rol debe ver solo las funciones que le corresponden en cada subsistema.

## What Changes

- **Ámbitos por facultad**: tabla `usuario_facultad_rol` (rol + facultad). La adscripción (`usuario.unidep_codigo`) es un dato personal y **no** otorga permisos.
- **Vista para**: SOLICITANTE fija a su facultad; TECNICO/SUPERVISOR y ADMIN acotado solo entre sus ámbitos; ADMIN global todas. El valor persistido se valida y se corrige al ámbito permitido.
- **Capacidades por rol**: todos ven SaYana, Katu, Kipu y Kancha; cambia la interacción (compra solo SOLICITANTE; mantenimiento: ADMIN edita —el acotado, los precios de su facultad— y SUPERVISOR lee; usuarios y dashboard por facultad para el admin acotado; configuración global solo ADMIN global).
- **Sin escalada**: el backend valida la facultad contra los ámbitos y resuelve los permisos en base de datos; el precio interno/externo depende del perfil (la empresa paga tarifa externa; el override de facultad aplica a internos).
- **Demo**: admin acotado `admin.fisi@unmsm.edu.pe` y técnico adscrito a F0601 con TECNICO en F0620 y SUPERVISOR en F0607.

## Impact

- Affected specs: `roles-por-facultad`.
- Affected code:
  - Backend: `V15__roles_por_facultad.sql`; `UsuarioFacultadRol`/repositorio; `PermisoService`; `UsuarioResumen`/`AmbitoResumen`; `AuthService`/`PerfilService`; `KatuCatalogoService`/`CarritoService`; `KatuAdminController/Service`; `AdminUserController/Service`; `DashboardController/Service`; `FacultadService`; tests.
  - Frontend: `lib/permisos.js`; `lib/vista.jsx`; `VistaSelector`; `RequiereCapacidad`; `App.jsx`; `AppSidebar`; `ModuleHeader`; `KatuCard`/`PackCard`/detalles; `MaintenanceFab`/`KatuMantenimiento`/`PreciosTab`; `Users`; `Dashboard`; `AccionesRapidas`; `UserMenu`.
  - E2E: `verify-ambitos.mjs`; rework de `verify-vista`/`7x`/`5x`; evidencia 71–74.

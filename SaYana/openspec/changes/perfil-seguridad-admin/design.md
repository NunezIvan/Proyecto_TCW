# Design: Perfil, seguridad y administración

## Context

El perfil y la seguridad eran mínimos y el área de catálogos no reflejaba el modelo. Se amplía el modelo de identidad (persona y sesión) y se reordenan la administración y la identidad visual, manteniendo el lenguaje de `SaYana/DESIGN.md`.

## Goals / Non-Goals

**Goals**: perfil con vista y edición completas; seguridad con dispositivos y sesiones; administración acorde (tipos de documento fijos, roles aparte); greca continua como marco; modo oscuro legible; Cuenta separada.

**Non-Goals**: gestión de permisos (matriz de capacidades); cambios de contraseña con 2FA; geolocalización real por IP.

## Decisions

### D1. Perfil: vista primero, edición después
La pestaña Datos arranca en **modo vista** (datos agrupados con "—") y un botón **Editar perfil** abre el formulario (PrimeReact: `InputText`, `Dropdown`, `Calendar`, `Password`). Tipo/número de documento y correo institucional son `disabled`. Al guardar, `PUT /api/hub/profile` y vuelve a la vista.

### D2. Modelo de datos (migración V7)
`persona` + `apellido_paterno`, `apellido_materno`, `correo_personal`, `celular`, `telefono_fijo`, `sexo`, `estado_civil`, `fecha_nacimiento`, `direccion`, `distrito`, `provincia`, `departamento`, `referencia`. `sesion` + `user_agent`, `ip`, `ultimo_uso`. Se **elimina** la tabla `parametro`. Semillas: datos de ejemplo en las cuentas demo y, si existe, en la cuenta institucional del integrante.

### D3. Dispositivos y sesiones
El **user-agent** y la **IP** se registran al emitir la sesión (`AuthService`, vía `RequestContextHolder`). El dispositivo se deriva del user-agent (tipo/SO/navegador); la **sesión actual** se identifica por el `jti` del token (`Authentication#getDetails()` → `Claims#getId()`). Endpoints: `GET /sessions`, `DELETE /sessions/{id}`, `DELETE /sessions` (cerrar las demás). Ubicación simulada ("Lima, Perú").

### D4. Administración
API de catálogos **solo lectura** (`GET /api/hub/admin/catalogs/{tipo-documento|rol}`); se retiran escritura y parámetros. La UI muestra **Tipos de documento** fijos (DNI, RUC, CE, PAS) y **Roles** en sección aparte (con aviso de que la gestión de permisos llega después).

### D5. Greca continua como marco
Motivo rediseñado como **meandro (llave griega/inca) continuo tipo serpiente** que enlaza sin salto entre repeticiones. Nuevo `MarcoGreca` aplica un **tile de meandro** con `border-image` (`border: 10px solid transparent; border-image: url(<tile>) 10 / 10px round`), con el **color del subsistema** inyectado en un data-URI; el tile es un marco cuadrado (esquinas + cuatro bandas de meandro) de modo que el motivo rodea las tarjetas en los **cuatro lados** (~10px) con las esquinas conectadas. Reemplaza al antiguo `GrecaFrame` (onda cuadrada que se veía como línea punteada), a la franja superior y al borde superior sólido. `GrecaDivider` usa el mismo meandro en los divisores bajo títulos.

### D6. Modo oscuro legible
Las superficies claras fijas (`.audience-panel`, `.eco-card`, `.demo*`) pasan a **tokens** (`--surface-card`, `--sayana-surface-2`) → tarjetas oscuras en oscuro. Las placas doradas marfil del hero se mantienen (intencionales).

### D7. Cuenta
Sección **Cuenta** con Mi perfil, Seguridad y Preferencias; el resaltado activo se calcula por el parámetro `tab` (comparten ruta `/perfil`).

## Risks / Trade-offs

- [Sesiones antiguas sin user-agent] → se muestran como "Navegador · Desconocido" (sin dispositivo).
- [V7 y la cuenta institucional] → el seed se aplica con `UPDATE ... WHERE correo = ...`, de modo que no falla si la cuenta aún no existe.
- [Marco en muchas tarjetas] → grosor fino (~10px) para no recargar.

## Migration Plan

1. Migración V7 (columnas + retiro de `parametro` + seeds). 2. Backend (perfil, sesiones, catálogos). 3. Frontend (perfil, seguridad, admin). 4. Identidad (greca y oscuro) y Cuenta. 5. Verificación y evidencia.

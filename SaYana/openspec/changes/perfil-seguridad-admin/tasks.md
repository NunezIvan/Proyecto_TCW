# Tasks

## 1. Modelo y backend

- [x] 1.1 Migración V7: campos de perfil en `persona`, dispositivo/actividad en `sesion`, retiro de `parametro` y datos de ejemplo; verificación: las migraciones corren y las pruebas pasan.
- [x] 1.2 Ampliar perfil (obtener/actualizar) y sesiones (dispositivo, actual, última actividad) con cierre de sesión y cierre de las demás; verificación: pruebas de API.
- [x] 1.3 Catálogos de solo lectura (tipos de documento y roles) y retiro de parámetros; verificación: pruebas de API.
- [x] 1.4 Registrar dispositivo/IP al emitir la sesión; verificación: las sesiones nuevas muestran SO/navegador.

## 2. Perfil (frontend)

- [x] 2.1 Vista del perfil agrupada con botón Editar; verificación: la vista muestra los datos con "—" en vacíos.
- [x] 2.2 Formulario de edición con los campos solicitados y campos fijos; verificación: guardar persiste y vuelve a la vista.

## 3. Seguridad (frontend)

- [x] 3.1 Lista de dispositivos y sesiones con "Este dispositivo", ubicación/IP y última actividad; verificación: la sesión actual aparece marcada.
- [x] 3.2 Cerrar una sesión y cerrar las demás; verificación: las sesiones cerradas quedan marcadas.

## 4. Administración

- [x] 4.1 Tipos de documento fijos (DNI, RUC, CE, PAS) de solo lectura; verificación: la lista muestra los cuatro y no hay acciones de escritura.
- [x] 4.2 Roles en sección aparte con aviso de permisos; verificación: el listado y el aviso se muestran.

## 5. Identidad y navegación

- [x] 5.1 Greca continua como **meandro (llave griega) tipo serpiente** con `MarcoGreca` (`border-image`, color del subsistema) en los cuatro lados de las tarjetas y `GrecaDivider` en los divisores; verificación: las tarjetas muestran el marco continuo en los cuatro lados.
- [x] 5.2 Modo oscuro: tarjetas del ecosistema con superficies oscuras legibles; verificación: captura en oscuro.
- [x] 5.3 Sección Cuenta con Mi perfil, Seguridad y Preferencias (activo por pestaña); verificación: el ítem activo cambia según la pestaña.

## 6. Verificación y evidencia

- [x] 6.1 Actualizar `verify-7x` (admin nuevo) y `verify-22-24` (marco) y ampliar `verify-9x` (Cuenta, perfil, seguridad); verificación: scripts en verde.
- [x] 6.2 Regenerar evidencia (perfil, seguridad, admin, marcos, oscuro) y actualizar README; verificación: capturas y README actualizados.

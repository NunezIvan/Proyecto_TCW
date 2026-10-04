# Tasks

## 1. Preparación del prototipo

- [x] 1.1 Crear la estructura `prototype/` (`index.html`, `css/`, `js/`, `mock/`) y un `README.md` con instrucciones de ejecución; verificación: abrir `index.html` o servir la carpeta muestra la portada sin errores en consola.
- [x] 1.2 Crear `mock/db.json` con usuarios, categorías, prioridades, estados y solicitudes de ejemplo; verificación: `npx json-server --watch mock/db.json --port 3001` responde `GET /solicitudes` con datos.
- [x] 1.3 Definir en `js/api.js` la capa `fetch` con URL base del mock y manejo de errores; verificación: una llamada de prueba en consola devuelve datos o un error controlado.

## 2. Autenticación simulada y roles

- [x] 2.1 Implementar login y registro con validaciones (correo, contraseña, campos obligatorios) y sesión simulada en `localStorage`; verificación: checklist de validaciones pasa y cada rol redirige a su vista.
- [x] 2.2 Implementar renderizado condicional por rol (menú y vistas); verificación: con rol Estudiante no aparece la vista de Administración.

## 3. Solicitudes

- [x] 3.1 Implementar el formulario "nueva solicitud" con validaciones y código simulado `SOL-2026-XXXX`; verificación: registrar una solicitud la agrega al listado con estado "Registrada".
- [x] 3.2 Implementar el listado con filtros por estado, categoría y prioridad, y búsqueda; verificación: cada filtro reduce correctamente la lista mostrada.
- [x] 3.3 Implementar el detalle con timeline de estados, comentarios y evidencias simuladas; verificación: el detalle muestra los eventos en orden cronológico.

## 4. Gestión y dashboard

- [x] 4.1 Implementar cambio de estado con transiciones válidas y bloqueo de saltos inválidos; verificación: un salto inválido muestra validación y no cambia el estado.
- [x] 4.2 Implementar el dashboard con conteos por estado y prioridad y tarjetas de indicadores; verificación: los números coinciden con los datos del mock.
- [x] 4.3 Implementar la administración simplificada de catálogos (categorías, prioridades, estados); verificación: crear o desactivar una categoría se refleja en el formulario de solicitud.

## 5. Evidencia y cierre

- [x] 5.1 Capturar el flujo completo (login → registrar → ver → cambiar estado) en PNG/GIF; verificación: archivos en `docs/fase-1/assets/evidencia-prototype/`.
- [x] 5.2 Completar las secciones 11-12 del informe (prototipo y evidencia) y el checklist de validaciones; verificación: las secciones referencian las capturas y las tareas completadas.
- [x] 5.3 Actualizar `docs/fase-1/registro-ia.md` con las herramientas usadas (json-server, opencode) y su validación; verificación: filas completas con los 7 campos.
- [x] 5.4 Commit y push del prototipo y la evidencia; verificación: GitHub muestra `prototype/` y `git status` queda limpio.
- [x] 5.5 Con aprobación del equipo, archivar `prototipo-navegable`; verificación: el change queda en `archive/` y las specs no cambiaron. (Archivado el 2026-10-03.)

# Design — Reseñas y observación sin adjuntos

## Contexto

La funcionalidad se implementó originalmente en la rama `feat/cambios-resenas` y se mergeó en `main` mediante el PR #1. Este change formaliza el diseño y registra las correcciones necesarias para que cumpla el flujo SDD.

## Decisiones

1. **Tabla compartida `resena`**: una sola tabla polimórfica para Kipu y Kancha, con `modulo`, `tipo` y `referencia_id`. La unicidad evita más de una reseña por usuario y flujo.
2. **Propietario calculado desde el flujo**: el backend busca el `usuarioId` real en `kipu_solicitud`, `kancha_reserva` o `kancha_incidencia`; no confía en el frontend.
3. **Estados terminales**: Kipu `APROBADO`/`RECHAZADO`; reserva `APROBADA`; incidencia `RESUELTO`/`CERRADO`.
4. **Privacidad**: el resumen se expone solo al propietario o staff del ámbito; la bandeja exige capacidad de atención del módulo.
5. **Observación sin adjuntos**: la observación escrita es suficiente para observar; un requisito `VISTO` exige archivo.
6. **Métricas**: el dashboard reutiliza las reseñas filtradas por fecha y facultad; no crea otra fuente de verdad.

## API

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/resenas?modulo=&tipo=&referenciaId=` | Resumen y lista; propietario o staff |
| POST | `/api/resenas` | Crear/actualizar reseña del propietario |
| GET | `/api/resenas/bandeja?modulo=&tipo=&facultad=&desde=&hasta=&q=` | Bandeja del staff |

## Persistencia

`V33__resenas.sql`:

- `modulo`: KIPU/KANCHA.
- `tipo`: SOLICITUD/RESERVA/INCIDENCIA.
- `referencia_id`: id del flujo.
- `usuario_id`: autor.
- `calificacion`: 1–5.
- `comentario`: hasta 500 caracteres.
- Restricción única por `(modulo, tipo, referencia_id, usuario_id)`.

## Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| Exposición de reseñas a usuarios ajenos | Validación de propietario/staff en `ResenaService.resumen` |
| Duplicados | Restricción única + update idempotente |
| Reseñar flujos abiertos | Validación de estado terminal |
| Staff de otra facultad | Filtro por facultad y `PermisoService` |
| Observar sin sustento | Exigir texto y permitir requisito sin archivo solo como `OBSERVADO` |

# Tasks — Revisión documental por requisito

## 1. Backend
- [x] 1.1 V20: `admite_archivo`, `revisado_por` y `revisado_en` en `kipu_solicitud_requisito`; migrar `APROBADO → VISTO`.
- [x] 1.2 Endpoint `PATCH /api/kipu/solicitudes/{id}/requisitos/{rid}/revision` con Visto/Observado/Pendiente.
- [x] 1.3 Reglas de aprobación (todos vistos), observación consolidada, rechazo con motivo y corrección bloqueada.
- [x] 1.4 Bandeja con conteos documentales y descargas con Content-Type de PDF/imagen.
- [x] 1.5 V21 normaliza solicitudes aprobadas previas; tests backend (90).

## 2. Frontend
- [x] 2.1 Requisitos con chip Pendiente/Visto/Observado, revisor/fecha y acciones por documento.
- [x] 2.2 Vista previa de PDF/JPG/PNG y observación por documento.
- [x] 2.3 Diálogo final con Aprobar bloqueado, observación consolidada y bandeja con avance/filtro.
- [x] 2.4 Vista del solicitante con observaciones y reemplazo de documentos observados.

## 3. Verificación
- [x] 3.1 `verify-revision-documentos` (23), `verify-kipu` (21), suite 297/297 y evidencia 96–113.

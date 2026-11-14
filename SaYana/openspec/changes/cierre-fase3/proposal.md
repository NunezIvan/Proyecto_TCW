# Change: Cierre de Fase 3 — requisitos condicionales, correo y hardening

## Why

Faltaba aplicar condiciones a los requisitos, enviar correos reales y reforzar la seguridad de archivos y la accesibilidad.

## What Changes

- **Requisitos condicionales** por perfil institucional, configurables desde el mantenimiento.
- **Envío SMTP** desde el outbox cuando está habilitado; simulación por defecto.
- **Validación de firma** PDF/JPG/PNG en las subidas.
- **Enlace “Saltar al contenido”** y mejora de accesibilidad base.

## Impact

- Affected specs: `cierre-fase3`.
- Backend: `V29__requisitos_condicionales.sql`, `KipuDocumentoService`, `CorreoOutboxService`, requisitos condicionales.
- Frontend: selector de perfil en requisitos, enlace de salto.
- Tests: backend 98; E2E 282 en 21 scripts.

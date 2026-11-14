# Change: Kancha v1 — espacios, reservas e incidencias

## Why

Kancha era un placeholder. Se implementa una primera versión funcional para reservar espacios del campus y reportar incidencias con seguimiento.

## What Changes

- **Espacios** por facultad con ubicación, capacidad, tarifa, disponibilidad y bloqueos.
- **Reservas** con validación de conflictos, aprobación/rechazo, cancelación y timeline.
- **Incidencias** con categoría, prioridad, foto, asignación, estados y SLA.
- **Bandeja** de reservas e incidencias para técnicos y supervisores.
- **Mantenimiento** de espacios y categorías.
- **Inicio** con Kancha disponible y accesos rápidos.

## Impact

- Affected specs: `kancha-v1`.
- Backend: `V30__kancha.sql`; paquete `kancha` (dominio, repos, servicios, controladores).
- Frontend: páginas `/kancha`, espacios, reservas, incidencias, bandeja y mantenimiento; tema índigo.
- Tests: backend 102; E2E 297 en 23 scripts (`verify-kancha`); evidencia 114–118.

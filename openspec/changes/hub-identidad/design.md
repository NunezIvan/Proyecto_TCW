# Design: Hub e identidad SaYana

## Context

La Fase I dejó la línea base de especificación (5 capabilities del MVP previo) y el prototipo funcional. El `config.yaml` ya refleja la marca SaYana (paleta, tipografía Poppins -> Arial -> Times New Roman, arquitectura modular y auth dual). Jira tiene la épica `Fase II — Hub e identidad SaYana` (G4TCW-183) con 8 tareas. Este change crea desde cero el frontend y el backend del ecosistema.

## Goals / Non-Goals

**Goals:**

- Definir la arquitectura del frontend (React + PrimeReact/Sakai), el design system SaYana y la landing hero.
- Definir el módulo backend `hub-identity` con auth dual (SSO simulado + DNI/RUC) y adaptadores simulados.
- Fijar el contrato de API del hub y el modelo de datos de identidad y transversales.
- Definir el patrón de transiciones entre aplicaciones del ecosistema.

**Non-Goals:**

- Funcionalidad de Katu, Kipu y Kancha (changes propios).
- Integraciones productivas (RENIEC, SUNAT, pasarela, SSO real): se implementan adaptadores simulados.
- Despliegue cloud (Fase III).

## Decisions

### D1. Frontend: Vite + React + PrimeReact + Sakai

React con JavaScript (Vite) y PrimeReact sobre la plantilla Sakai (MIT) para el área autenticada; landing y transiciones con código propio. **Rationale:** cumple el stack del curso (React + JS), acelera el admin con componentes enterprise y mantiene control del diseño. **Alternativas:** Next.js (como el Sakai oficial) descartado para no salir del React puro exigido; shadcn/ui descartado por mayor esfuerzo.

### D2. Design system SaYana

Tokens CSS: guinda `#7A1C24` (primario), dorado `#D49B35` (acento), Katu `#0D9F6E`, Kipu `#1D70D6`, Kancha `#4338CA`, fondo `#F8FAFC`, texto `#0F172A`. Tipografía Poppins (títulos) -> Arial -> Times New Roman (documentos). Estilo minimalista: tarjetas limpias, sombras sutiles, radios 10-14px, mucho blanco.

### D3. Landing hero

Hero full-bleed con fotografía del campus (Wikimedia Commons: "Casona de San Marcos", "Parque Universitario"; alternativa Unsplash) y overlay guinda; ruteo por audiencia en dos paneles (referencia Cambridge), banda de módulos K con sus colores y banda de datos institucionales (referencia UNMSM). Imágenes con atribución en el pie.

### D4. Transiciones entre aplicaciones

Overlay a pantalla completa con el color del módulo destino y animación de barrido + fade/slide del contenido entrante, implementado con Framer Motion; se respeta `prefers-reduced-motion` desactivando animaciones. **Alternativa:** View Transitions API nativa (progressive enhancement).

### D5. Backend: monolito modular `hub-identity`

Spring Boot por capas (controller -> service -> domain -> repository) con adaptadores simulados: `SsoAdapter` (emisión de token para `@unmsm.edu.pe`), `ReniecAdapter` y `SunatAdapter` (validación de DNI/RUC), `NotificationSender` (persistencia en bandeja). Seguridad con Spring Security: JWT para externos y flujo SSO simulado para internos; ambos emiten un token interno con roles.

### D6. Contrato de API del hub

```text
POST /api/hub/auth/register/natural   -> 201 | 400 | 409
POST /api/hub/auth/register/legal     -> 201 | 400 | 409
POST /api/hub/auth/login              -> 200 | 401
POST /api/hub/auth/sso                -> 200 | 401 (correo no institucional)
GET  /api/hub/auth/me                 -> 200 | 401
GET  /api/hub/notifications           -> 200 | 401
POST /api/hub/notifications/{id}/read -> 204 | 404
GET  /api/hub/wallet                  -> 200 | 401
CRUD /api/hub/admin/users|roles|catalogs -> 200/201 | 400 | 403 | 409
GET  /api/hub/dashboard/summary       -> 200 | 401 | 403
```

Errores uniformes `{ error: { code, message, details } }`.

### D7. Modelo de datos (identidad y transversales)

```text
persona (natural/jurídica: tipo, numero_documento, nombre/razon_social, representante)
tipo_documento · usuario · rol · usuario_rol · perfil_institucional
organizacion · sesion · auditoria · notificacion · preferencia_notificacion · archivo
```

Migraciones Flyway + seeds (roles, tipos de documento, catálogos base).

### D8. Repositorio

Monorepo: `frontend/` (Vite), `backend/` (Spring Boot), `infra/` (docker-compose con MySQL, scripts). CI básico en Fase III.

## Risks / Trade-offs

- [Licencias de imágenes] -> usar Wikimedia Commons/Unsplash con atribución y licencia verificada.
- [Gilroy es comercial] -> Poppins como sustituto libre con la misma jerarquía.
- [Animaciones costosas en equipos lentos] -> `prefers-reduced-motion` y transiciones de <500 ms.
- [Adaptadores simulados confundidos con integración real] -> nombrarlos `*Simulado` y documentarlo.
- [Dos flujos de auth aumentan complejidad] -> un único emisor de token interno con roles y perfiles.

## Migration Plan

Greenfield: `docker-compose` con MySQL, migraciones Flyway, seed de catálogos; sin migración de datos previos.

## Open Questions

- Imagen final del hero (Casona vs. Parque Universitario) — se decide al implementar con las opciones libres disponibles.

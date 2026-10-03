# Prototipo navegable — Fase I

Prototipo HTML/CSS/JS vanilla con API simulada (`json-server`), según el change `prototipo-navegable`. Demuestra el flujo:

```text
login → registrar solicitud → consultar → cambiar estado
```

## Cómo ejecutarlo

```bash
# 1. API simulada (desde la raíz del repo)
npx json-server --watch prototype/mock/db.json --port 3001

# 2. Servir el prototipo (otra terminal)
npx -y serve prototype -l 8080
# o abrir directamente prototype/index.html (fetch funciona con CORS de json-server)
```

Abrir `http://localhost:8080`.

## Usuarios de prueba (password: `12345678`)

| Correo | Rol |
|---|---|
| estudiante@tcw.edu | Estudiante |
| tecnico@tcw.edu | Técnico |
| supervisor@tcw.edu | Supervisor |
| admin@tcw.edu | Administrador |

## Alcance implementado

- Login y registro con validaciones (correo, contraseña, campos obligatorios) y sesión en `localStorage`.
- Menú y vistas según rol (renderizado condicional).
- Registro de solicitudes con código `SOL-2026-XXXX` y validaciones.
- Listado con filtros (estado, categoría, prioridad) y búsqueda.
- Detalle con timeline de estados, comentarios y evidencias.
- Cambio de estado con transiciones válidas (bloquea saltos inválidos), asignación y cierre.
- Dashboard de indicadores y administración simplificada de catálogos y usuarios.

## Fuera de alcance

Backend real (Spring Boot), React, MySQL, JWT real y despliegue (Fases II-III).

## Evidencia

Capturas del flujo en `docs/fase-1/assets/evidencia-prototype/`.

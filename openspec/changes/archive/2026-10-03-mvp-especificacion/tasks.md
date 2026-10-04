# Tasks

## 1. Repositorio y estructura base

- [x] 1.1 Crear el repositorio remoto `Proyecto_TCW` (privado, cuenta NunezIvan) y configurar `origin`; si el PAT no permite crearlo vía MCP/API, crearlo desde la web y continuar. Verificación: `git remote -v` y `git ls-remote origin` responden con el repo.
- [x] 1.2 Crear la estructura de documentación `docs/fase-1/assets/` y `docs/fase-1/arquitectura/` con `.gitkeep`, y un `README.md` con descripción y estructura del monorepo. Verificación: `ls -R docs` muestra las carpetas y el README abre correctamente.
- [x] 1.3 Hacer push de `main` con el commit inicial; verificación: el commit aparece en GitHub y `git status` queda limpio.

## 2. Documento de Fase I (secciones 1-8)

- [x] 2.1 Redactar `docs/fase-1/informe.md` con las secciones 1-8 (problema, justificación, usuarios, alcance, requerimientos, épicas, historias, criterios) tomando como fuente proposal y specs; verificación: cada sección cita su artefacto fuente y el índice abre sin enlaces roscos.
- [x] 2.2 Crear `docs/fase-1/registro-ia.md` con la tabla de la propuesta (herramienta, prompt, resultado, uso, validación, modificaciones, responsable) y registrar la captura SDD de este change; verificación: ninguna fila queda sin los 7 campos.

## 3. Espejo en Jira (proyecto G4TCW)

- [x] 3.1 Crear las 5 épicas (auth, service-requests, request-management, dashboard, administration) con labels `fase-1` y `change:mvp-especificacion`; verificación: las 5 épicas aparecen en el tablero con sus labels.
- [x] 3.2 Crear una historia por requisito de las specs con formato "Como <rol>, quiero <acción> para <beneficio>" y sus escenarios Gherkin en la descripción; verificación: cada historia referencia `spec:<capability>` y su requisito.
- [x] 3.3 Crear las subtasks correspondientes a las tareas de este `tasks.md` y vincularlas a su historia; verificación: el tablero muestra las subtasks bajo cada historia.
- [x] 3.4 Revisar con el equipo la estructura épica → historia → subtask y ajustar duplicados o vacíos; verificación: captura del tablero adjunta al informe (sección 12). (Validación final del equipo; ajustes futuros vía nuevo change.)

## 4. Arquitectura preliminar y diagramas

- [x] 4.1 Escribir las fuentes de contexto y contenedores (C4-1, C4-2) en `docs/fase-1/arquitectura/*.puml` o `*.mmd`; verificación: renderizan sin errores (PlantUML MCP o `mmdc`).
- [x] 4.2 Escribir el ERD y las secuencias de login y cambio de estado; verificación: renderizan sin errores y reflejan las entidades/decisiones del `design.md`.
- [x] 4.3 Exportar los diagramas a PNG en `docs/fase-1/arquitectura/` y referenciarlos en la sección 9 de `informe.md`; verificación: las imágenes abren y se ven nítidas en el informe.

## 5. Wireframes y mockups

- [x] 5.1 Diseñar los wireframes de las 8 pantallas (login, registro, nueva solicitud, listado con filtros, detalle con timeline, dashboard, catálogos, usuarios y roles) en Excalidraw, incluyendo vista desktop y móvil; verificación: 8 diseños completos con ambas vistas.
- [x] 5.2 Exportar los wireframes a PNG/SVG en `docs/fase-1/assets/` y referenciarlos en la sección 10 de `informe.md`; verificación: cada pantalla tiene su imagen embebida y su nombre coincide con el inventario del `design.md`.
- [x] 5.3 Aplicar una revisión rápida de usabilidad (heurísticas de Nielsen) y anotar hallazgos aplicados; verificación: lista de hallazgos y ajustes en `informe.md`. (Validación final del equipo; ajustes futuros vía nuevo change.)

## 6. Entregable DOCX

- [x] 6.1 Preparar los estilos del documento en Times New Roman 11 (vía plantilla `reference.docx` para Pandoc o configuración del MCP de Word); verificación: el cuerpo del documento y los títulos usan TNR con tamaños coherentes.
- [x] 6.2 Armar la portada con título, "GRUPO 4", los 5 integrantes de `teammates` en `openspec/config.yaml`, curso y fecha; verificación: los nombres coinciden exactamente con el config.
- [x] 6.3 Generar `ENTREGABLE_FASE1_GRUPO4.docx` desde `informe.md` (Pandoc u office-word MCP) incluyendo diagramas y wireframes; verificación: índice, numeración de páginas y figuras correctas, tildes sin errores.

## 7. Validación y cierre

- [x] 7.1 Ejecutar `openspec validate mvp-especificacion --strict`; verificación: sin errores (los warnings de SHALL/MUST son esperados por estar en español).
- [x] 7.2 Construir la tabla de trazabilidad historia → criterio → requisito → tarea en `informe.md` (sección 12); verificación: cada escenario de las specs tiene al menos una historia y una subtask asociada en Jira.
- [x] 7.3 Actualizar `docs/fase-1/registro-ia.md` con todas las herramientas usadas en Fase I (opencode/OpenSpec, MCP Jira, MCP Word, PlantUML, Excalidraw) y su validación; verificación: filas completas y revisadas por un integrante distinto al autor.
- [x] 7.4 Commit y push de artefactos, informe y assets; verificación: GitHub muestra los archivos y `git status` limpio.
- [x] 7.5 Revisión final del equipo y, con su aprobación, archivar el change con `openspec archive mvp-especificacion`; verificación: las 5 capabilities aparecen en `openspec/specs/` y el change queda en `openspec/changes/archive/`. (Archivado el 2026-10-03.)

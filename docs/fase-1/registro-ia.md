# Registro de uso de IA — Grupo 4

Registro de cada uso significativo de IA en el proyecto, según lo exige la propuesta del curso. Se actualiza por fase.

| # | Herramienta | Prompt | Resultado generado | ¿Se utilizó? | Validación realizada | Modificaciones | Responsable |
|---|---|---|---|---|---|---|---|
| 1 | opencode + OpenSpec | Capturar el change `mvp-especificacion`: proposal, specs con Gherkin, design y tasks a partir de la propuesta del curso | 4 artefactos SDD (proposal, 5 specs, design, tasks) | Sí | Revisión del equipo sobre los artefactos + `openspec validate --strict` | 1 (cronograma corregido a 8/12/16) | Ivan Nuñez |
| 2 | MCP Jira (mcp-atlassian) | Crear la estructura inicial del backlog a partir de las specs | Épicas por fase e historias con Gherkin en Jira (G4TCW) | Sí | Verificación en el tablero Jira | Reorganización posterior (fila 8) | Ivan Nuñez |
| 3 | MCP GitHub | Crear repositorio privado y subir el proyecto | Repo `NunezIvan/Proyecto_TCW` con commits iniciales | Sí | `git ls-remote`, revisión en GitHub | 1 (PAT reconfigurado para crear repos) | Ivan Nuñez |
| 4 | PlantUML MCP | Generar diagramas C4 (contexto y contenedores), ERD y secuencias de login y cambio de estado | Fuentes `.puml` + PNG en `docs/fase-1/arquitectura/` | Sí | Render verificado y revisión de fidelidad al `design.md` | 0 | Ivan Nuñez |
| 5 | opencode + script SVG | Generar wireframes low-fi (8 pantallas, desktop y móvil) como SVG y rasterizar a PNG 2x | 16 SVG + 16 PNG en `docs/fase-1/assets/wireframes/` | Sí | Revisión visual del equipo (tarea 5.3 pendiente) | 2 (ajustes de layout) | Ivan Nuñez |
| 6 | opencode + script DOCX (docx/marked/yaml), verificado con MCP office-word | Generar `ENTREGABLE_FASE1_GRUPO4.docx` (TNR 11, portada del Grupo 4, índice, 12 secciones, diagramas y wireframes) desde el informe | DOCX de 1.5 MB con 122 párrafos, 5 tablas y 22 imágenes | Sí | Estructura verificada con office-word (outline + info); revisión visual final del equipo pendiente | 0 | Ivan Nuñez |
| 7 | opencode + script Puppeteer | Construir el prototipo funcional (HTML/CSS/JS + API simulada) y capturar la evidencia del flujo | `prototype/` completo + capturas del flujo en `docs/fase-1/assets/evidencia-prototype/` | Sí | Ejecución y verificación del flujo end-to-end con navegador headless | 0 | Ivan Nuñez |
| 8 | opencode + MCP Jira | Reorganizar el backlog por fases: granularizar Fases I/III/IV, separar testing, depurar tareas metodológicas y agregar extensiones (reservas, notificaciones) | Backlog final: 18 épicas, 19 historias, tareas de implementación Backend/Frontend y extensiones | Sí | Verificación de jerarquía, orden por fases y ausencia de huérfanos en el tablero | Múltiples (fusiones, renombres y reordenamientos) | Ivan Nuñez |
| 9 | opencode + OpenSpec | Archivar los changes de Fase I y sincronizar la línea base de specs | 5 capabilities en `openspec/specs/` (20 requisitos) y changes en `openspec/changes/archive/` | Sí | `openspec archive` con specs sincronizadas (20 añadidos) | 0 | Ivan Nuñez |

**Notas:** las pruebas o artefactos generados con IA se revisan antes de aceptarse; este registro lo valida un integrante distinto al autor de cada fila.

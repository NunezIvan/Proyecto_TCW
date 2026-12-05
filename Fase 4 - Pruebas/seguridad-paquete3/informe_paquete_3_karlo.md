# Informe Paquete 3 (Karlo) — Pruebas de Seguridad de Software (SAST, DAST & Control de Acceso)

- **Responsable:** Toro Karlo (Integrante 3)
- **Fecha de ejecución:** 04/12/2026
- **Alcance:** Frontend (React 19), Backend (Spring Boot 3.5) y APIs REST
- **Documento base:** `PLAN_DE_PRUEBAS_FASE4_SAYANA.pdf` sección 6, herramientas Semgrep CLI, OWASP ZAP 2.17.1 y Script Python de Seguridad (`run_security_tests.py`)
- **Entornos evaluados:**
  - Frontend SPA: `https://sayana-frontend.vercel.app` (HTTP 200)
  - Backend REST API: `http://localhost:8080` (contenedor Docker local equivalente; el despliegue en `https://backend-production-ef5e96c5.up.railway.app` retornó HTTP 404 `x-railway-fallback: true` por suspensión temporal del servicio cloud)
  - Cuentas de prueba: `alumno@unmsm.edu.pe` (Solicitante F0620), `admin.fisi@unmsm.edu.pe` (Administrador Acotado F0620) / `Sayana2026`

## 1. Resumen de Ejecución

| Herramienta | Suite / Evidencia | Resultado |
|---|---|---|
| Semgrep OSS `1.188.0` | `sast_report.json` (`p/owasp-top-ten`, `p/security-audit`) — 223 reglas sobre 434 archivos (`SaYana/backend`, `SaYana/frontend`) | **0 vulnerabilidades en código Java/JS** (1 hallazgo menor de endurecimiento en `Dockerfile`) |
| OWASP ZAP `2.17.1` (Frontend) | `2026-12-04-ZAP-Report-sayana-frontend.vercel.app.html` — 29 endpoints escaneados | **0 High, 4 Medium, 1 Low, 5 Informational** (0 críticas/altas) |
| OWASP ZAP `2.17.1` (Backend) | `2026-12-04-ZAP-Report-localhost.html` — 6 endpoints escaneados con JWT (`Replacer`) | **0 High, 0 Medium, 1 Low, 0 Informational** (0 críticas/altas) |
| Script Python `run_security_tests.py` | `evidencia_sec_dast.json` — Cabeceras HTTP + Control de Acceso Granular (`SEC-01` a `SEC-04`) | **5/5 PASS (100% efectivo)** |

## 2. Resultados de Análisis Estático (SAST — Semgrep)

Comando ejecutado desde la raíz del repositorio:

```powershell
semgrep scan --config p/owasp-top-ten --config p/security-audit --exclude "SaYana/prototype" --exclude "SaYana/assets" --exclude "Fase 4 - Pruebas" --output "Fase 4 - Pruebas/seguridad-paquete3/sast_report.json" --json SaYana/backend SaYana/frontend
```

### Verificación de Reglas Críticas (Sección 6.2 del Plan)

| Criterio Evaluado | Evidencia en Código Fuente | Estado |
|---|---|---|
| 1. Secretos Hardcodeados | `application.yml` inyecta credenciales desde variables de entorno (`SAYANA_DB_URL`, `SAYANA_DB_USER`, `SAYANA_DB_PASS`, `SAYANA_JWT_SECRET`), conservando únicamente valores por defecto para desarrollo local. | **CUMPLE** |
| 2. Inyección SQL (SQLi) | Todos los repositorios Spring Data JPA (`UsuarioRepository`, `ComprobanteRepository`, `OrdenItemRepository`, etc.) emplean métodos derivados o consultas `@Query` con parámetros enlazados (`:facultad`, `:desde`, `:hasta`, `?1`), sin concatenación de cadenas. | **CUMPLE** |
| 3. Validación de Entradas y Archivos | Los DTOs aplican Bean Validation (`@Valid`, `@NotBlank`, `@NotNull`, `@Size`, `@Pattern`, `@Email`). En carga de archivos, `KipuDocumentoService` y `KanchaDocumentoService` validan tamaño máximo (`2 MB`), tipo MIME, firma binaria (*magic bytes* `%PDF-`, JPG, PNG) y normalización de rutas (`!destino.startsWith(base)`). | **CUMPLE** |

### Hallazgo Menor Detectado por Semgrep
- **Regla:** `dockerfile.security.missing-user-entrypoint` (CWE-269, severidad `ERROR`, probabilidad `LOW`, impacto `MEDIUM`) en `SaYana/backend/Dockerfile` (línea 14).
- **Detalle:** El contenedor ejecuta `ENTRYPOINT ["java", "-jar", "app.jar"]` sin declarar un usuario no privilegiado (`USER non-root`).
- **Remediación sugerida:** Agregar un usuario sin privilegios (`USER non-root`) antes del `ENTRYPOINT` en el `Dockerfile` de producción. No representa una vulnerabilidad crítica ni alta en la lógica de la aplicación.

## 3. Resultados de Análisis Dinámico (DAST — OWASP ZAP & Cabeceras)

### 3.1 Lista de Comprobación de Cabeceras de Seguridad (Sección 6.3 del Plan)

| Cabecera de Seguridad | Frontend (`sayana-frontend.vercel.app`) | Backend (`localhost:8080` / Spring Security) | Observación / Recomendación |
|---|---|---|---|
| `Strict-Transport-Security` (HSTS) | **ACTIVO** (`max-age=63072000; includeSubDomains; preload`) | No aplica en HTTP local (delegado a TLS en Railway) | Cumple en entorno HTTPS de producción. |
| `X-Content-Type-Options` | **AUSENTE** (Alerta ZAP Low en assets estáticos) | **ACTIVO** (`nosniff`, verificado en ZAP) | Backend protegido; añadir `nosniff` en `SaYana/frontend/vercel.json`. |
| `X-Frame-Options` | **AUSENTE** (Alerta ZAP Medium: *Missing Anti-clickjacking Header*) | **ACTIVO** (`DENY`, verificado en ZAP) | Backend protegido contra Clickjacking; agregar `X-Frame-Options: DENY` en `vercel.json`. |
| Cabeceras CORS (`Access-Control-Allow-Origin`) | Devuelve `*` en recursos estáticos públicos (Alerta ZAP Medium) | **RESTRINGIDO** (`sayana.cors.origenes`, rechaza orígenes no autorizados con HTTP 403) | Backend valida lista blanca de orígenes; restringir comodín `*` en políticas de borde. |

### 3.2 Conclusiones de los Reportes OWASP ZAP `2.17.1`

#### Frontend (`2026-12-04-ZAP-Report-sayana-frontend.vercel.app.html`)
- **Distribución de alertas del sitio:** `0 High`, `4 Medium`, `1 Low`, `5 Informational`.
- **Hallazgos Medium (configuración de cabeceras y recursos externos):**
  1. *Content Security Policy (CSP) Header Not Set* (CWE-693): ausencia de cabecera `CSP` en el despliegue estático de Vercel.
  2. *Missing Anti-clickjacking Header* (CWE-1021): ausencia de `X-Frame-Options` / `frame-ancestors` en `vercel.json`.
  3. *Cross-Domain Misconfiguration* (CWE-264): `Access-Control-Allow-Origin: *` en archivos estáticos (CSS/HTML) servidos por Vercel.
  4. *Sub Resource Integrity Attribute Missing* (CWE-345): etiqueta externa `<link href="https://fonts.googleapis.com/...">` sin atributo `integrity`.
- **Hallazgo Low:** *X-Content-Type-Options Header Missing* (CWE-693) en assets estáticos (`/favicon.svg`).
- **Informativas (sin riesgo):** uso normal de `localStorage` (`sayana.tema=oscuro`), caché CDN de Vercel (`Age` / `Cache-Control` en recursos públicos) y falso positivo de *Suspicious Comments* sobre rutas en el bundle JS minificado (`/admin/usuarios`).

#### Backend (`2026-12-04-ZAP-Report-localhost.html`)
- **Distribución de alertas del sitio:** `0 High`, `0 Medium`, `1 Low`, `0 Informational`.
- **Hallazgo Low:** *Application Error Disclosure* (CWE-550) en `GET /robots.txt`, que retornó `HTTP 500` con el cuerpo JSON controlado `{"error":{"code":"ERROR_INTERNO","details":[],"message":"Ocurrió un error inesperado"}}`.
- **Evaluación técnica:** Se confirma que `GlobalExceptionHandler` **no expone trazas de pila (stack traces) ni rutas internas** del servidor, y que Spring Security inyecta correctamente `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` y `Cache-Control: no-cache, no-store, max-age=0, must-revalidate` en las respuestas de la API. Como mejora menor, se recomienda mapear `NoResourceFoundException` a `HTTP 404` en lugar de `500`.

## 4. Matriz de Control de Acceso Granular (`SEC-01` a `SEC-04`)

Ejecutado mediante `run_security_tests.py` (evidencia en `evidencia_sec_dast.json`):

| ID Prueba | Tipo de Ataque / Prueba | Procedimiento Ejecutado | Esperado | Obtenido | Estado |
|---|---|---|---|---|---|
| **SEC-01** | Token Expirado o Manipulado | Petición `GET /api/hub/profile` alterando la firma HMAC del token JWT de `alumno@unmsm.edu.pe`. | HTTP 401 | **HTTP 401** (`NO_AUTENTICADO`: *"Debe iniciar sesión para continuar"*) | **PASS** |
| **SEC-02a** | Escalamiento Horizontal de Rol Global | Autenticado como `admin.fisi@unmsm.edu.pe` (Admin Acotado F0620), intentar editar catálogo maestro mediante `PUT /api/katu/admin/servicios/1`. | HTTP 403 | **HTTP 403** (`SIN_PERMISO`: *"No tiene permisos para esta operación"*) | **PASS** |
| **SEC-02b** | Escalamiento Horizontal de Facultad | Autenticado como `admin.fisi@unmsm.edu.pe` (ámbito F0620), intentar registrar/modificar tarifa de Medicina (`F0601`) vía `POST /api/katu/admin/precios`. | HTTP 403 | **HTTP 403** (`SIN_PERMISO`: *"No puedes gestionar precios de esa facultad"*) | **PASS** |
| **SEC-03** | Manipulación de Rol por Solicitante | Autenticado como `alumno@unmsm.edu.pe` (rol `SOLICITANTE`), intentar acceder a `GET /api/kipu/bandeja`. | HTTP 403 | **HTTP 403** (`SIN_PERMISO`: *"No tiene permisos para esta operación"*) | **PASS** |
| **SEC-04** | Carga de Archivos Maliciosos | Subir binario ejecutable Windows (`MZ...`) renombrado con doble extensión `documento.pdf.exe` y MIME `application/pdf` en `POST /api/kipu/solicitudes/1006/requisitos/.../archivo`. | HTTP 400 / 422 | **HTTP 400** (`ARCHIVO_INVALIDO`: *"El contenido del archivo no corresponde al formato indicado"*) | **PASS** |

## 5. Registro de Uso de Inteligencia Artificial (Sección 8 del Plan)

- **Herramienta:** Asistente de IA generativa.
- **Prompt utilizado:** *"Genera la configuración y comandos de Semgrep para auditar un backend Spring Boot 3 con Spring Security y JWT en busca de tokens hardcodeados e inyección SQL, así como un script automatizado en Python para validar cabeceras de seguridad y pruebas de control de acceso por facultad."*
- **Resultado generado:** Comando CLI de Semgrep (`p/owasp-top-ten` y `p/security-audit`) y script `run_security_tests.py` para verificación de cabeceras DAST y casos `SEC-01` a `SEC-04`.
- **¿Se utilizó?:** Totalmente.
- **Validación realizada:** Ejecución local en PowerShell sobre el repositorio, inspección de `sast_report.json`, auditoría dinámica con OWASP ZAP `2.17.1` (reportes HTML de Frontend y Backend) y contraste de respuestas HTTP contra `SecurityConfig.java` y `PermisoService.java`.
- **Modificaciones realizadas:** 2 ajustes: (1) adaptación del campo de autenticación a `correo` conforme a `LoginRequest.java` y (2) envío de payload completo en `SEC-02a` para superar Bean Validation y validar directamente la regla `@PreAuthorize` por facultad.
- **Responsable:** Integrante 3 (Karlo).

## 6. Dictamen Final

**APROBADO (PASS)** — **0 vulnerabilidades Críticas o Altas** detectadas en SAST (Semgrep) y DAST (OWASP ZAP Frontend y Backend), y **100% de efectividad (5/5 PASS)** en el control de acceso granular por roles y ámbitos de facultad (`usuario_facultad_rol`). Apto para consolidación en la Matriz Final de la Fase IV.

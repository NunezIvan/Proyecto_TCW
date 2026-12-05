## 1. Introducción y Objetivos de la Fase IV

El presente documento constituye el **Plan Integral de Pruebas** para la **Fase IV** del proyecto **SaYana**, en estricto cumplimiento de los lineamientos académicos establecidos en la guía oficial

### 1.1 Objetivo General
Demostrar y garantizar que el ecosistema web full-stack **SaYana** (Frontend React 19 + Backend Spring Boot 3.5 + MySQL en Railway) cumple con los atributos de calidad, rendimiento, seguridad y disponibilidad exigidos para un entorno de producción universitario antes de la entrega y sustentación final.

### 1.2 Objetivos Específicos
1. Validar la consistencia funcional de los cuatro módulos del sistema (**Hub**, **Katu**, **Kipu** y **Kancha**) mediante pruebas de caja negra y criterios de aceptación BDD.
2. Evaluar la experiencia de usuario (UAT) y usabilidad de los flujos críticos de la comunidad universitaria (estudiantes, docentes, personal administrativo y supervisores).
3. Asegurar el código fuente y las APIs desplegadas mediante análisis estático (**SAST**) y dinámico (**DAST**) basados en el estándar **OWASP Top 10**.
4. Evaluar la capacidad de respuesta, concurrencia y punto de quiebre de la infraestructura cloud mediante **pruebas de carga y estrés**, correlacionadas con la observabilidad de **Spring Boot Actuator**.
5. Documentar el uso ético y asistido de Inteligencia Artificial mediante el formato oficial de **Registro de uso de IA**.

---

## 2. Entorno de Pruebas y Cuentas de Acceso

Las pruebas se ejecutarán sobre los ambientes desplegados en la nube correspondientes a la **Fase III/IV**:

| Componente | Plataforma | URL / Endpoint |
|---|---|---|
| **Frontend SPA** | Vercel Edge | `https://sayana-frontend.vercel.app` |
| **Backend REST API** | Railway (Docker OpenJDK 21) | `https://backend-production-ef5e96c5.up.railway.app` |
| **Health Check** | Spring Boot Actuator | `https://backend-production-ef5e96c5.up.railway.app/actuator/health` |
| **Métricas** | Spring Boot Actuator | `https://backend-production-ef5e96c5.up.railway.app/actuator/metrics` |
| **Base de Datos** | MySQL 8.x en red privada Railway | Gestionada con migraciones Flyway |
| **Almacenamiento** | Volumen persistente Railway | `/data/uploads` |

### Cuentas y Credenciales de Demostración y Prueba
*Todas las cuentas utilizan la contraseña:* `Sayana2026`

| Correo Electrónico | Rol Asignado | Ámbito (Facultad) | Propósito en Pruebas |
|---|---|---|---|
| `alumno@unmsm.edu.pe` | Solicitante Institucional | FISI (F0620) | Pruebas de usuario, compras en Katu, solicitudes Kipu, reservas Kancha |
| `empresa@proveedor.demo` | Solicitante Externo | Sin facultad | Pruebas de registro jurídico (RUC) y compras externas |
| `tecnico@unmsm.edu.pe` | Técnico Operativo | FISI (F0620) y F0607 | Revisión de requisitos Kipu y atención de incidencias Kancha |
| `supervisor@unmsm.edu.pe` | Supervisor de Facultad | F0620 (FISI) y F0601 (Medicina) | Aprobación de trámites, derivación y validación de cierres |
| `admin.fisi@unmsm.edu.pe` | Administrador Acotado | FISI (F0620) | Mantenimiento de tarifas y catálogos de su facultad |
| `admin@unmsm.edu.pe` | Administrador Global | Todas las facultades | Dashboard general, gestión de usuarios, roles y catálogos maestros |

---

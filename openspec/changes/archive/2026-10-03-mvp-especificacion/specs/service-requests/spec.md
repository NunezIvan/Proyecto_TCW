# Spec Delta: Registro de solicitudes de servicio

## Purpose

Permite a los usuarios registrar solicitudes de servicio con datos completos y consultar su propio historial, garantizando un código único y el estado inicial Registrada.

## ADDED Requirements

### Requirement: Registro de solicitud

El sistema DEBE registrar una solicitud autenticada con categoría, descripción, ubicación y prioridad obligatorias, generar un código único, fijar la fecha de registro y asignar el estado inicial Registrada. Historia: como estudiante, quiero registrar una solicitud para informar un problema existente en mi facultad.

#### Scenario: Registro correcto
- **DADO** que el estudiante está autenticado y la categoría existe y está activa
- **CUANDO** registra una solicitud con todos los datos obligatorios
- **ENTONCES** el sistema guarda la solicitud
- **Y** genera un código único
- **Y** muestra el estado "Registrada"

#### Scenario: Datos incompletos
- **DADO** que el estudiante está registrando una solicitud
- **CUANDO** omite un campo obligatorio
- **ENTONCES** el sistema muestra un mensaje de validación
- **Y** no registra la solicitud

#### Scenario: Categoría inexistente o inactiva
- **DADO** que el estudiante indica una categoría que no existe o está inactiva
- **CUANDO** intenta registrar la solicitud
- **ENTONCES** el sistema rechaza el registro con un mensaje de validación

### Requirement: Código único de solicitud

El sistema DEBE asignar a cada solicitud un código visible, único e irrepetible, que la identifique en todas las vistas y en la bitácora.

#### Scenario: Código irrepetible bajo concurrencia
- **DADO** que dos usuarios registran solicitudes al mismo tiempo
- **CUANDO** el sistema procesa ambos registros
- **ENTONCES** cada solicitud recibe un código único y distinto

### Requirement: Consulta del historial propio

El sistema DEBE permitir que cada usuario consulte únicamente las solicitudes que registró, con su estado, prioridad y fecha; el acceso a solicitudes de terceros DEBE denegarse. Historia: como estudiante, quiero consultar el estado de mis solicitudes para saber cómo avanza mi requerimiento.

#### Scenario: Listado propio
- **DADO** que el estudiante tiene solicitudes registradas
- **CUANDO** abre "Mis solicitudes"
- **ENTONCES** el sistema muestra solo sus solicitudes con estado, prioridad y fecha

#### Scenario: Acceso a solicitud ajena
- **DADO** que el estudiante intenta consultar una solicitud que no registró
- **CUANDO** envía la petición
- **ENTONCES** el sistema deniega el acceso sin mostrar los datos

### Requirement: Evidencias adjuntas

El sistema DEBE permitir adjuntar evidencias opcionales a una solicitud, aceptando solo los formatos y tamaños permitidos; un archivo inválido DEBE rechazarse sin perder los datos ya ingresados.

#### Scenario: Evidencia válida adjuntada
- **DADO** que el estudiante completó los datos de la solicitud
- **CUANDO** adjunta una evidencia con formato y tamaño permitidos
- **ENTONCES** el sistema guarda la solicitud con la evidencia adjunta

#### Scenario: Archivo con formato o tamaño no permitido
- **DADO** que el estudiante adjunta un archivo con formato o tamaño no permitido
- **CUANDO** intenta guardar la solicitud
- **ENTONCES** el sistema rechaza el archivo con un mensaje de validación
- **Y** conserva los datos ya ingresados

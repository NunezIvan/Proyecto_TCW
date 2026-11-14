# Spec Delta: Administración (correcciones)

## REMOVED Requirements

### Requirement: Catálogos transversales

**Motivo**: se retira el CRUD genérico de catálogos y el catálogo de parámetros; los tipos de documento pasan a ser una lista fija y los roles se gestionan en su propia sección.

## ADDED Requirements

### Requirement: Tipos de documento y roles

El Administrador DEBE ver los **tipos de documento** como una lista **fija** (DNI, RUC, CE, PAS) de **solo lectura**, y los **roles** en una sección **aparte** (listado), sin catálogo de parámetros. Historia: como administrador, quiero una administración acorde al modelo del sistema.

#### Scenario: Tipos de documento fijos
- **DADO** que el administrador abre Tipos de documento
- **CUANDO** la lista carga
- **ENTONCES** ve DNI, RUC, CE y PAS
- **Y** no hay acciones de alta, edición ni borrado

#### Scenario: Roles en sección aparte
- **DADO** que el administrador abre Roles
- **CUANDO** la lista carga
- **ENTONCES** ve los roles del ecosistema con su descripción
- **Y** el sistema indica que la gestión de permisos llegará después

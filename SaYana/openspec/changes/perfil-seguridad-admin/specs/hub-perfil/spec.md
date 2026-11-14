# Spec Delta: Perfil del usuario

## Purpose

Vista y edición del perfil del usuario con sus datos personales, de contacto y de ubicación.

## ADDED Requirements

### Requirement: Vista del perfil

La pestaña Datos DEBE mostrar primero una **vista** con los datos del usuario agrupados (documento, datos personales, contacto y ubicación), usando "—" para los campos vacíos, y un botón **Editar perfil**. El tipo y número de documento y el correo institucional son de solo lectura. Historia: como usuario, quiero ver mis datos completos antes de editarlos.

#### Scenario: Ver el perfil
- **DADO** que el usuario abre su perfil
- **CUANDO** la vista carga
- **ENTONCES** ve sus datos agrupados con etiquetas
- **Y** un botón para editar el perfil

### Requirement: Edición del perfil

Al pulsar Editar perfil, el sistema DEBE mostrar un formulario con nombres, apellido paterno, apellido materno, correo personal, celular, teléfono fijo, sexo, estado civil, fecha de nacimiento, dirección, distrito, provincia, departamento y referencia; al guardar DEBE persistir los cambios y volver a la vista. 

#### Scenario: Editar y guardar
- **DADO** que el usuario abre el formulario de edición
- **CUANDO** modifica sus datos y guarda
- **ENTONCES** el sistema persiste los cambios
- **Y** vuelve a la vista con los datos actualizados

#### Scenario: Campos fijos
- **DADO** que el usuario está editando su perfil
- **CUANDO** observa el formulario
- **ENTONCES** el tipo y número de documento y el correo institucional aparecen como solo lectura

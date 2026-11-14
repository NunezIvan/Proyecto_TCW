import { useMemo } from 'react'
import { useAuth } from './auth.jsx'
import { useVista } from './vista.jsx'

export const ADMINISTRADOR = 'ADMINISTRADOR'
export const SUPERVISOR = 'SUPERVISOR'
export const TECNICO = 'TECNICO'
export const SOLICITANTE = 'SOLICITANTE'

const PRIORIDAD = [ADMINISTRADOR, SUPERVISOR, TECNICO, SOLICITANTE]

export function esAdminGlobal(usuario) {
  return (usuario?.rolesGlobales || []).includes(ADMINISTRADOR)
}

export function ambitosDe(usuario) {
  return usuario?.ambitos || []
}

export function rolesEfectivos(usuario, facultadCodigo) {
  const roles = new Set(usuario?.rolesGlobales || [])
  const ambito = ambitosDe(usuario).find((item) => item.facultadCodigo === facultadCodigo)
  ambito?.roles?.forEach((rol) => roles.add(rol))
  return [...roles]
}

export function rolEfectivo(usuario, facultadCodigo) {
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return PRIORIDAD.find((rol) => roles.includes(rol)) || null
}

export function puedeComprar(usuario) {
  // Todos los roles pueden comprar para probar el flujo de pagos.
  return Boolean(usuario)
}

export function puedeMantenerKatu(usuario, facultadCodigo) {
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return roles.includes(SUPERVISOR) || roles.includes(ADMINISTRADOR)
}

export function puedeSolicitarKipu(usuario) {
  // Todos los roles pueden solicitar trámites para probar el sistema.
  return Boolean(usuario)
}

export function puedeAtenderKipu(usuario, facultadCodigo) {
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return roles.includes(TECNICO) || roles.includes(SUPERVISOR) || roles.includes(ADMINISTRADOR)
}

export function puedeMantenerKipu(usuario, facultadCodigo) {
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return roles.includes(SUPERVISOR) || roles.includes(ADMINISTRADOR)
}

export function puedeEditarKipu(usuario, facultadCodigo) {
  return esAdminGlobal(usuario) || rolesEfectivos(usuario, facultadCodigo).includes(ADMINISTRADOR)
}

export function puedeAtenderKancha(usuario, facultadCodigo) {
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return roles.includes(TECNICO) || roles.includes(SUPERVISOR) || roles.includes(ADMINISTRADOR)
}

export function puedeAprobarReservasKancha(usuario, facultadCodigo) {
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return roles.includes(SUPERVISOR) || roles.includes(ADMINISTRADOR)
}

export function puedeMantenerKancha(usuario, facultadCodigo) {
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return roles.includes(SUPERVISOR) || roles.includes(ADMINISTRADOR)
}

export function puedeEditarKancha(usuario, facultadCodigo) {
  return esAdminGlobal(usuario) || rolesEfectivos(usuario, facultadCodigo).includes(ADMINISTRADOR)
}

export function puedeEditarCategoriasKancha(usuario) {
  return esAdminGlobal(usuario)
}

export function puedeMantener(usuario, facultadCodigo) {
  return puedeMantenerKatu(usuario, facultadCodigo) || puedeMantenerKipu(usuario, facultadCodigo)
      || puedeMantenerKancha(usuario, facultadCodigo)
}

export function puedeEditarPrecios(usuario, facultadCodigo) {
  return esAdminGlobal(usuario) || rolesEfectivos(usuario, facultadCodigo).includes(ADMINISTRADOR)
}

export function puedeDashboard(usuario, facultadCodigo) {
  if (esAdminGlobal(usuario)) {
    return true
  }
  const roles = rolesEfectivos(usuario, facultadCodigo)
  return roles.includes(SUPERVISOR) || roles.includes(ADMINISTRADOR)
}

export function puedeGestionarUsuarios(usuario) {
  return esAdminGlobal(usuario) || ambitosDe(usuario).some((item) => item.roles.includes(ADMINISTRADOR))
}

export function facultadesAdministradas(usuario) {
  return ambitosDe(usuario)
    .filter((item) => item.roles.includes(ADMINISTRADOR))
    .map((item) => item.facultadCodigo)
}

export function facultadesSupervisadas(usuario) {
  return ambitosDe(usuario)
    .filter((item) => item.roles.includes(SUPERVISOR) || item.roles.includes(ADMINISTRADOR))
    .map((item) => item.facultadCodigo)
}

export function usePermisos() {
  const { session } = useAuth()
  const { facultad } = useVista()
  const usuario = session?.usuario
  const codigo = facultad?.codigo || null

  return useMemo(
    () => ({
      global: esAdminGlobal(usuario),
      facultad: codigo,
      roles: rolesEfectivos(usuario, codigo),
      rol: rolEfectivo(usuario, codigo),
      puedeComprar: puedeComprar(usuario, codigo),
      puedeMantenerKatu: puedeMantenerKatu(usuario, codigo),
      puedeMantener: puedeMantener(usuario, codigo),
      puedeSolicitarKipu: puedeSolicitarKipu(usuario, codigo),
      puedeAtenderKipu: puedeAtenderKipu(usuario, codigo),
      puedeMantenerKipu: puedeMantenerKipu(usuario, codigo),
      puedeAtenderKancha: puedeAtenderKancha(usuario, codigo),
      puedeAprobarReservasKancha: puedeAprobarReservasKancha(usuario, codigo),
      puedeMantenerKancha: puedeMantenerKancha(usuario, codigo),
      puedeEditarKancha: puedeEditarKancha(usuario, codigo),
      puedeEditarCategoriasKancha: puedeEditarCategoriasKancha(usuario),
      puedeEditarKipu: puedeEditarKipu(usuario, codigo),
      puedeEditarPrecios: puedeEditarPrecios(usuario, codigo),
      puedeDashboard: puedeDashboard(usuario, codigo),
      puedeGestionarUsuarios: puedeGestionarUsuarios(usuario),
      facultadesAdministradas: facultadesAdministradas(usuario),
      facultadesSupervisadas: facultadesSupervisadas(usuario),
    }),
    [usuario, codigo],
  )
}

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { apiFetch } from './api.js'
import { useAuth } from './auth.jsx'
import { useLocalStorage } from './prefs.js'

const VistaContext = createContext(null)

export function arbolFacultades(facultades, incluirTodas = false) {
  const hijos = facultades.map((facultad) => ({ key: facultad.codigo, label: facultad.nombre }))
  if (incluirTodas) {
    hijos.unshift({ key: '__todas__', label: 'Todas las facultades' })
  }
  return [
    {
      key: 'unmsm',
      label: 'UNIVERSIDAD NACIONAL MAYOR DE SAN MARCOS',
      selectable: false,
      children: hijos,
    },
  ]
}

/**
 * Vista por facultad: las opciones son los ámbitos de función del usuario
 * (no su adscripción). Un SOLICITANTE queda fijo a su facultad; TECNICO,
 * SUPERVISOR y ADMIN acotado solo ven sus facultades asignadas; el ADMIN
 * global ve todas.
 */
export function VistaProvider({ children }) {
  const { session } = useAuth()
  const usuario = session?.usuario
  const global = (usuario?.rolesGlobales || []).includes('ADMINISTRADOR')
  const ambitos = useMemo(() => usuario?.ambitos || [], [usuario])
  const [todas, setTodas] = useState([])
  const [codigo, setCodigo] = useLocalStorage('sayana.vista', null)
  const [cargando, setCargando] = useState(Boolean(session?.token))

  useEffect(() => {
    if (!session?.token || !global) {
      setTodas([])
      setCargando(false)
      return
    }
    let activo = true
    setCargando(true)
    apiFetch('/api/hub/facultades', { token: session.token })
      .then((data) => {
        if (activo) {
          setTodas(data)
        }
      })
      .catch(() => {})
      .finally(() => {
        if (activo) {
          setCargando(false)
        }
      })
    return () => {
      activo = false
    }
  }, [session?.token, global])

  const visibles = useMemo(
    () =>
      global
        ? todas
        : ambitos.map((item) => ({
            codigo: item.facultadCodigo,
            nombre: item.facultadNombre,
            roles: item.roles,
          })),
    [global, todas, ambitos],
  )

  useEffect(() => {
    if (cargando) {
      return
    }
    const codigos = visibles.map((item) => item.codigo)
    if (codigo && codigos.includes(codigo)) {
      return
    }
    if (global) {
      setCodigo(null)
      return
    }
    const propia = usuario?.unidepCodigo
    if (propia && codigos.includes(propia)) {
      setCodigo(propia)
      return
    }
    setCodigo(codigos[0] || null)
  }, [cargando, visibles, codigo, global, usuario?.unidepCodigo, setCodigo])

  const facultad = useMemo(
    () => (codigo ? visibles.find((item) => item.codigo === codigo) || null : null),
    [visibles, codigo],
  )

  const setFacultad = useCallback(
    (valor) => {
      setCodigo(valor ? valor.codigo : null)
    },
    [setCodigo],
  )

  const value = useMemo(
    () => ({ facultad, facultades: visibles, visibles, global, setFacultad, cargando }),
    [facultad, visibles, global, setFacultad, cargando],
  )

  return <VistaContext.Provider value={value}>{children}</VistaContext.Provider>
}

export function useVista() {
  return (
    useContext(VistaContext) || {
      facultad: null,
      facultades: [],
      visibles: [],
      global: false,
      setFacultad: () => {},
      cargando: false,
    }
  )
}

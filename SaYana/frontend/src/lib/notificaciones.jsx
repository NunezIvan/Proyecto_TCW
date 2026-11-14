import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { apiFetch } from './api.js'
import { useAuth } from './auth.jsx'

const NotificacionesContext = createContext(null)

export function NotificacionesProvider({ children }) {
  const { session } = useAuth()
  const [items, setItems] = useState([])
  const [noLeidas, setNoLeidas] = useState(0)
  const [cargando, setCargando] = useState(false)
  const [error, setError] = useState(null)

  const cargar = useCallback(async () => {
    if (!session?.token) {
      return
    }
    setCargando(true)
    setError(null)
    try {
      const data = await apiFetch('/api/hub/notifications', { token: session.token })
      setItems(data.items)
      setNoLeidas(data.noLeidas)
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }, [session?.token])

  const marcarLeida = useCallback(
    async (id) => {
      await apiFetch(`/api/hub/notifications/${id}/read`, { metodo: 'POST', token: session.token })
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, leida: true } : n)))
      setNoLeidas((prev) => Math.max(0, prev - 1))
    },
    [session?.token],
  )

  const eliminar = useCallback(
    async (id) => {
      const objetivo = items.find((n) => n.id === id)
      await apiFetch(`/api/hub/notifications/${id}`, { metodo: 'DELETE', token: session.token })
      setItems((prev) => prev.filter((n) => n.id !== id))
      if (objetivo && !objetivo.leida) {
        setNoLeidas((prev) => Math.max(0, prev - 1))
      }
    },
    [items, session?.token],
  )

  const limpiar = useCallback(async () => {
    await apiFetch('/api/hub/notifications', { metodo: 'DELETE', token: session.token })
    setItems([])
    setNoLeidas(0)
  }, [session?.token])

  const value = useMemo(
    () => ({ items, noLeidas, cargando, error, cargar, marcarLeida, eliminar, limpiar }),
    [items, noLeidas, cargando, error, cargar, marcarLeida, eliminar, limpiar],
  )

  useEffect(() => {
    cargar()
  }, [cargar])

  return <NotificacionesContext.Provider value={value}>{children}</NotificacionesContext.Provider>
}

export function useNotificaciones() {
  return useContext(NotificacionesContext)
}

import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { apiFetch } from './api.js'

const AuthContext = createContext(null)

const STORAGE_KEY = 'sayana.session'

function leerSesion() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) {
      return null
    }
    const sesion = JSON.parse(raw)
    if (sesion?.expiraEn && new Date(sesion.expiraEn) < new Date()) {
      localStorage.removeItem(STORAGE_KEY)
      return null
    }
    return sesion
  } catch {
    return null
  }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(leerSesion)

  useEffect(() => {
    const actual = leerSesion()
    if (!actual?.token) {
      return
    }
    apiFetch('/api/hub/auth/me', { token: actual.token })
      .then((usuario) => {
        const nueva = { ...actual, usuario }
        localStorage.setItem(STORAGE_KEY, JSON.stringify(nueva))
        setSession(nueva)
      })
      .catch(() => {})
  }, [])

  const signIn = useCallback((data) => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(data))
    setSession(data)
  }, [])

  const signOut = useCallback(() => {
    localStorage.removeItem(STORAGE_KEY)
    setSession(null)
  }, [])

  const value = useMemo(() => ({ session, signIn, signOut }), [session, signIn, signOut])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  return useContext(AuthContext)
}

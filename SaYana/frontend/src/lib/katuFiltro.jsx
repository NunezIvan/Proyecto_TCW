import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { useLocation } from 'react-router-dom'
import { useAuth } from './auth.jsx'
import { katuApi } from './katu.js'

const KatuFiltroContext = createContext(null)

export const ORDENES_KATU = [
  { label: 'Nombre (A-Z)', value: 'nombre' },
  { label: 'Precio: menor a mayor', value: 'precio_asc' },
  { label: 'Precio: mayor a menor', value: 'precio_desc' },
]

export function ordenarLista(lista, orden) {
  const copia = [...(lista || [])]
  if (orden === 'precio_asc') {
    copia.sort((a, b) => Number(a.precio) - Number(b.precio))
  } else if (orden === 'precio_desc') {
    copia.sort((a, b) => Number(b.precio) - Number(a.precio))
  } else {
    copia.sort((a, b) => String(a.nombre).localeCompare(String(b.nombre), 'es'))
  }
  return copia
}

export function KatuFiltroProvider({ children }) {
  const { pathname } = useLocation()
  const { session } = useAuth()
  const [q, setQ] = useState('')
  const [categoria, setCategoria] = useState('')
  const [orden, setOrden] = useState('nombre')
  const [categorias, setCategorias] = useState([])

  useEffect(() => {
    if (!session?.token) {
      return
    }
    katuApi.categorias(session.token).then(setCategorias).catch(() => {})
  }, [session?.token])

  useEffect(() => {
    if (!pathname.startsWith('/katu')) {
      setQ('')
      setCategoria('')
      setOrden('nombre')
    }
  }, [pathname])

  const value = useMemo(
    () => ({ q, setQ, categoria, setCategoria, orden, setOrden, categorias }),
    [q, categoria, orden, categorias],
  )

  return <KatuFiltroContext.Provider value={value}>{children}</KatuFiltroContext.Provider>
}

export function useKatuFiltro() {
  return (
    useContext(KatuFiltroContext) || {
      q: '',
      setQ: () => {},
      categoria: '',
      setCategoria: () => {},
      orden: 'nombre',
      setOrden: () => {},
      categorias: [],
    }
  )
}

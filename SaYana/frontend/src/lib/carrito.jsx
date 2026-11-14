import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { katuApi } from './katu.js'
import { useAuth } from './auth.jsx'

const CarritoContext = createContext(null)

export function CarritoProvider({ children }) {
  const { session } = useAuth()
  const token = session?.token
  const [carrito, setCarrito] = useState(null)

  const cargar = useCallback(async () => {
    if (!token) {
      setCarrito(null)
      return
    }
    try {
      setCarrito(await katuApi.carrito(token))
    } catch {
      setCarrito(null)
    }
  }, [token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const agregar = useCallback(
    async (cuerpo) => {
      const respuesta = await katuApi.agregar(token, cuerpo)
      setCarrito(respuesta)
      return respuesta
    },
    [token],
  )

  const actualizar = useCallback(
    async (id, cantidad) => {
      const respuesta = await katuApi.actualizar(token, id, cantidad)
      setCarrito(respuesta)
      return respuesta
    },
    [token],
  )

  const quitar = useCallback(
    async (id) => {
      const respuesta = await katuApi.quitar(token, id)
      setCarrito(respuesta)
      return respuesta
    },
    [token],
  )

  const vaciar = useCallback(async () => {
    const respuesta = await katuApi.vaciar(token)
    setCarrito(respuesta)
    return respuesta
  }, [token])

  const value = useMemo(
    () => ({ carrito, cantidad: carrito?.cantidadItems || 0, cargar, agregar, actualizar, quitar, vaciar }),
    [carrito, cargar, agregar, actualizar, quitar, vaciar],
  )

  return <CarritoContext.Provider value={value}>{children}</CarritoContext.Provider>
}

export function useCarrito() {
  return useContext(CarritoContext)
}

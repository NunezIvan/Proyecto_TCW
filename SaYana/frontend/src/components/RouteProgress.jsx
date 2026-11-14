import { useEffect, useState } from 'react'
import { useLocation } from 'react-router-dom'

export default function RouteProgress() {
  const { pathname } = useLocation()
  const [activo, setActivo] = useState(false)

  useEffect(() => {
    setActivo(true)
    const temporizador = setTimeout(() => setActivo(false), 650)
    return () => clearTimeout(temporizador)
  }, [pathname])

  return <div className={`ruta-progreso ${activo ? 'activo' : ''}`} aria-hidden="true" />
}

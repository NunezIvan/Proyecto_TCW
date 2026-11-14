import { Outlet } from 'react-router-dom'
import { usePermisos } from '../lib/permisos.js'
import AccesoDenegado from '../pages/AccessDenied.jsx'

export default function RequiereCapacidad({ capacidad }) {
  const permisos = usePermisos()
  if (!permisos[capacidad]) {
    return <AccesoDenegado />
  }
  return <Outlet />
}

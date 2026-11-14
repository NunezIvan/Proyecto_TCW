import { Navigate, Outlet, useLocation } from 'react-router-dom'
import { useAuth } from '../lib/auth.jsx'
import AccesoDenegado from '../pages/AccessDenied.jsx'

export default function ProtectedRoute({ roles }) {
  const { session } = useAuth()
  const location = useLocation()

  if (!session) {
    return <Navigate to="/acceso" replace state={{ from: location.pathname }} />
  }

  const rolesUsuario = session.usuario?.roles || []
  if (roles && roles.length > 0 && !roles.some((rol) => rolesUsuario.includes(rol))) {
    return <AccesoDenegado />
  }

  return <Outlet />
}

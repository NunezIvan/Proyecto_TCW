import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../lib/auth.jsx'
import { useTema } from '../lib/tema.jsx'
import { usePermisos } from '../lib/permisos.js'

export default function UserMenu() {
  const { session } = useAuth()
  const { tema, alternarTema } = useTema()
  const { rol } = usePermisos()
  const [abierto, setAbierto] = useState(false)
  const ref = useRef(null)

  useEffect(() => {
    const cerrar = (evento) => {
      if (ref.current && !ref.current.contains(evento.target)) {
        setAbierto(false)
      }
    }
    document.addEventListener('mousedown', cerrar)
    return () => document.removeEventListener('mousedown', cerrar)
  }, [])

  const usuario = session?.usuario
  const iniciales = (usuario?.nombre || '?')
    .split(' ')
    .map((parte) => parte[0])
    .slice(0, 2)
    .join('')
    .toUpperCase()
  const rolVisible = rol || usuario?.roles?.[0] || ''

  return (
    <div className="user-menu" ref={ref}>
      <button
        type="button"
        className="user-menu-trigger"
        onClick={() => setAbierto((v) => !v)}
        aria-haspopup="menu"
        aria-expanded={abierto}
        aria-label="Menú de usuario"
      >
        <span className="user-avatar">{iniciales}</span>
        <span className="user-datos">
          <span className="user-nombre">{usuario?.nombre}</span>
          <span className="user-rol">{rolVisible}</span>
        </span>
        <i className="pi pi-chevron-down" aria-hidden="true" />
      </button>

      {abierto && (
        <div className="user-menu-panel" role="menu">
          <div className="user-menu-cabecera">
            <span className="user-avatar user-avatar-lg">{iniciales}</span>
            <div>
              <strong>{usuario?.nombre}</strong>
              <span>{usuario?.correo}</span>
            </div>
          </div>
          <Link to="/perfil" className="user-menu-item" role="menuitem" onClick={() => setAbierto(false)}>
            <i className="pi pi-user" aria-hidden="true" /> Mi perfil
          </Link>
          <Link to="/perfil?tab=seguridad" className="user-menu-item" role="menuitem" onClick={() => setAbierto(false)}>
            <i className="pi pi-lock" aria-hidden="true" /> Seguridad
          </Link>
          <button type="button" className="user-menu-item" role="menuitem" onClick={alternarTema}>
            <i className={`pi ${tema === 'oscuro' ? 'pi-sun' : 'pi-moon'}`} aria-hidden="true" />
            {tema === 'oscuro' ? 'Tema claro' : 'Tema oscuro'}
          </button>
          <Link to="/salir" className="user-menu-item user-menu-salir" role="menuitem" aria-label="Cerrar sesión">
            <i className="pi pi-sign-out" aria-hidden="true" /> Cerrar sesión
          </Link>
        </div>
      )}
    </div>
  )
}

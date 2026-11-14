import { Link, useLocation } from 'react-router-dom'
import { ECOSISTEMA } from '../lib/ecosistema.js'

export default function PublicNav() {
  const { pathname } = useLocation()

  return (
    <header className="public-nav">
      <Link to="/" className="public-nav-logo">
        <img src="/brand/sayana-mark.svg" alt="Logo SaYana" />
        <span>SaYana</span>
      </Link>
      <nav className="public-nav-links" aria-label="Páginas del ecosistema">
        {ECOSISTEMA.map((elemento) => {
          const ruta = `/sayana${elemento.slug === 'sayana' ? '' : `/${elemento.slug}`}`
          const activo = elemento.slug === 'sayana' ? pathname === '/sayana' : pathname.startsWith(ruta)
          return (
            <Link
              key={elemento.slug}
              to={ruta}
              className={activo ? 'activo' : ''}
              style={{ '--link-color': elemento.color }}
            >
              {elemento.nombre}
            </Link>
          )
        })}
      </nav>
      <Link to="/acceso" className="public-nav-cta" data-testid="cta-sesion">
        <i className="pi pi-sign-in" aria-hidden="true" />
        Iniciar sesión
      </Link>
    </header>
  )
}

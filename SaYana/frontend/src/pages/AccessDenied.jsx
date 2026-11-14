import { Link } from 'react-router-dom'

export default function AccesoDenegado() {
  return (
    <div className="sayana-card" style={{ textAlign: 'center', maxWidth: '520px', margin: '2rem auto' }}>
      <i className="pi pi-lock" aria-hidden="true" style={{ fontSize: '2rem', color: 'var(--sayana-guinda)' }} />
      <h1 style={{ fontSize: '1.4rem' }} className="mt-3">
        Acceso denegado
      </h1>
      <p style={{ color: 'var(--text-color-secondary)' }}>
        Tu cuenta no tiene permisos para esta sección del ecosistema.
      </p>
      <Link to="/hub" style={{ fontWeight: 600 }}>
        Volver al hub
      </Link>
    </div>
  )
}

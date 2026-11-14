import { useAuth } from '../../lib/auth.jsx'
import FacultadesTab from './katu/FacultadesTab.jsx'

export default function Facultades() {
  const { session } = useAuth()

  return (
    <div className="sayana-card">
      <div className="katu-admin-encabezado">
        <h1 style={{ fontSize: '1.5rem' }}>Facultades</h1>
        <p style={{ color: 'var(--text-color-secondary)' }}>
          Facultades y dependencias del ecosistema. Se usan en la vista por facultad, los precios de Katu y
          los trámites de Kipu.
        </p>
      </div>
      <FacultadesTab token={session.token} puedeEditar />
    </div>
  )
}

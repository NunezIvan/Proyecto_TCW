import { Link, useParams } from 'react-router-dom'
import { APPS } from '../lib/modules.js'
import Chacana from '../components/Chacana.jsx'
import FrameBorder from '../components/FrameBorder.jsx'

export default function ModulePlaceholder({ appKey }) {
  const params = useParams()
  const app = APPS.find((a) => a.key === (appKey || params.appKey))

  if (!app) {
    return <p>Módulo no encontrado.</p>
  }

  return (
    <section className="proximamente" style={{ '--eco-color': app.color }}>
      <FrameBorder overlay color={app.color} grosor={13} />
      <Chacana className="proximamente-chacana" color={app.color} />
      <img src={app.logoCompleto} alt={`Logo ${app.nombre}`} />
      <span className="proximamente-chip">Próximamente</span>
      <h1>{app.nombre}</h1>
      <p>{app.descripcion}</p>
      <Link to="/hub" className="proximamente-cta">
        Volver al inicio <i className="pi pi-arrow-right" aria-hidden="true" />
      </Link>
    </section>
  )
}

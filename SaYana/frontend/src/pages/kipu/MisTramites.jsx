import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { ESTADOS_KIPU, kipuApi } from '../../lib/kipu.js'

const fecha = (valor) =>
  new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

export default function MisTramites() {
  const { session } = useAuth()
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const [tab, setTab] = useState('solicitudes')
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)

  useEffect(() => {
    setCargando(true)
    kipuApi
      .solicitudes(session.token)
      .then(setItems)
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false))
  }, [session.token])

  const visibles =
    tab === 'solicitudes'
      ? items
      : items.filter((item) => ['APROBADO', 'RECHAZADO'].includes(item.estado))

  return (
    <div className="kipu kipu-mis-tramites">
      <section className="sayana-card">
        <div className="kipu-detalle-cabecera">
          <div>
            <span className="kipu-eyebrow">Kipu · Trámites</span>
            <h1>Mis trámites y solicitudes</h1>
            <p className="m-0" style={{ color: 'var(--text-color-secondary)' }}>
              Revisa el estado de tus solicitudes y su seguimiento.
            </p>
          </div>
          <Button label="Nuevo trámite" icon="pi pi-plus" onClick={() => navigate('/kipu')} />
        </div>

        <div className="wallet-tabs kipu-tabs" role="tablist">
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'solicitudes'}
            className={`wallet-tab ${tab === 'solicitudes' ? 'activa' : ''}`}
            onClick={() => setTab('solicitudes')}
          >
            Mis solicitudes
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'expedientes'}
            className={`wallet-tab ${tab === 'expedientes' ? 'activa' : ''}`}
            onClick={() => setTab('expedientes')}
          >
            Expedientes
          </button>
        </div>

        {error && <Message severity="error" text={error} className="w-full mb-3" />}
        {cargando && (
          <div className="flex justify-content-center py-5">
            <ProgressSpinner style={{ width: '40px', height: '40px' }} />
          </div>
        )}
        {!cargando && visibles.length === 0 && (
          <p className="kipu-vacio">
            {tab === 'solicitudes'
              ? 'Aún no has realizado solicitudes.'
              : 'No tienes expedientes aprobados o rechazados.'}
          </p>
        )}

        <ul className="kipu-solicitudes-lista">
          {visibles.map((solicitud) => (
            <li key={solicitud.id}>
              <div>
                <strong>{solicitud.codigo}</strong>
                <span>{solicitud.asunto}</span>
                <span>{solicitud.tramiteNombre}</span>
                <span>{fecha(solicitud.creadoEn)}</span>
              </div>
              <Tag
                value={ESTADOS_KIPU[solicitud.estado]?.label || solicitud.estado}
                severity={ESTADOS_KIPU[solicitud.estado]?.severity || 'info'}
              />
              <Button
                label="Ver seguimiento"
                icon="pi pi-list"
                size="small"
                outlined
                onClick={() => navigate(`/kipu/solicitud/${solicitud.id}`)}
              />
            </li>
          ))}
        </ul>
      </section>
    </div>
  )
}

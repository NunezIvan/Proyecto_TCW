import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { katuApi } from '../../lib/katu.js'

const fecha = (valor) =>
  valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—'

const severidad = (estado) => (estado === 'PAGADA' ? 'success' : estado === 'VENCIDA' ? 'danger' : 'warning')

export default function MisCompras() {
  const { session } = useAuth()
  const [ordenes, setOrdenes] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    katuApi
      .ordenes(session.token)
      .then(setOrdenes)
      .catch((err) => setError(err.message))
  }, [session.token])

  return (
    <div className="katu">
      <header className="katu-hero">
        <div>
          <span className="katu-eyebrow">SaYana Katu · Mis compras</span>
          <h1>Mis compras</h1>
          <p>Tickets y comprobantes de tus pagos en Katu.</p>
        </div>
      </header>

      {error && <Message severity="error" text={error} className="w-full" />}
      {!ordenes && !error && (
        <div className="katu-cargando">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      )}

      {ordenes?.length === 0 && (
        <div className="katu-vacio">
          <i className="pi pi-receipt" aria-hidden="true" />
          <p>Aún no tienes compras en Katu.</p>
          <Link to="/katu" className="katu-ver">Explorar el catálogo</Link>
        </div>
      )}

      <div className="katu-compras">
        {ordenes?.map((orden) => (
          <article className="katu-compra" key={orden.id}>
            <div className="katu-compra-info">
              <strong>{orden.codigo}</strong>
              <span>
                {fecha(orden.creadoEn)} · {orden.tipoComprobante} {orden.docTipo} {orden.docNumero}
              </span>
            </div>
            <Tag value={orden.estado} severity={severidad(orden.estado)} />
            <strong>S/ {Number(orden.total).toFixed(2)}</strong>
            <div className="katu-compra-acciones">
              <Link to={`/katu/ticket/${orden.codigo}`} className="katu-ver">Ticket</Link>
              {orden.comprobanteId && (
                <Link to={`/katu/comprobante/${orden.comprobanteId}`} className="katu-ver">Comprobante</Link>
              )}
            </div>
          </article>
        ))}
      </div>
    </div>
  )
}

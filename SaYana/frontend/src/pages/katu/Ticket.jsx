import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { katuApi } from '../../lib/katu.js'

const METODOS = [
  { key: 'YAPE', label: 'Yape', logo: '/brand/pagos/yape.svg' },
  { key: 'PLIN', label: 'Plin', logo: '/brand/pagos/plin.svg' },
  { key: 'TARJETA', label: 'Tarjeta', logo: '/brand/pagos/tarjeta.svg' },
]

const ESTADOS = {
  PENDIENTE: { label: 'Pendiente', severity: 'warning', mensaje: 'Paga por Yape, Plin o tarjeta.' },
  PAGADA: { label: 'Pagada', severity: 'success', mensaje: 'Pago confirmado.' },
  USADA: { label: 'Usada', severity: 'success', mensaje: 'Pago aplicado al trámite.' },
  REEMBOLSO_PENDIENTE: {
    label: 'Reembolso pendiente',
    severity: 'warning',
    mensaje: 'El pago está en proceso de reembolso.',
  },
  REEMBOLSADA: { label: 'Reembolsada', severity: 'info', mensaje: 'Reembolso registrado.' },
  VENCIDA: { label: 'Vencida', severity: 'danger', mensaje: 'El ticket venció.' },
}

const fecha = (valor) =>
  valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—'

export default function Ticket() {
  const { codigo } = useParams()
  const [params] = useSearchParams()
  const navigate = useNavigate()
  const { session } = useAuth()
  const [orden, setOrden] = useState(null)
  const [error, setError] = useState(null)
  const [metodo, setMetodo] = useState('YAPE')
  const [pagando, setPagando] = useState(false)
  const volverKipu = params.get('volver') === 'kipu'

  useEffect(() => {
    katuApi
      .orden(session.token, codigo)
      .then(setOrden)
      .catch((err) => setError(err.message))
  }, [session.token, codigo])

  const estado = orden?.estado || 'PENDIENTE'
  const info = ESTADOS[estado] || { label: estado, severity: 'info', mensaje: '' }
  const pagable = estado === 'PENDIENTE'
  const retornoKipu = orden?.referenciaTipo === 'KIPU_SOLICITUD' ? orden.referenciaId : null

  useEffect(() => {
    if (!volverKipu || !retornoKipu || !orden || orden.estado !== 'PAGADA') {
      return undefined
    }
    const temporizador = setTimeout(() => navigate(`/kipu/solicitud/${retornoKipu}`), 1800)
    return () => clearTimeout(temporizador)
  }, [volverKipu, retornoKipu, orden, navigate])

  const pagar = async () => {
    if (!pagable) {
      return
    }
    setPagando(true)
    setError(null)
    try {
      setOrden(await katuApi.pagar(session.token, codigo, metodo))
    } catch (err) {
      setError(err.message)
    } finally {
      setPagando(false)
    }
  }

  if (error && !orden) {
    return (
      <div className="katu">
        <Message severity="error" text={error} className="w-full" />
      </div>
    )
  }
  if (!orden) {
    return (
      <div className="katu katu-cargando">
        <ProgressSpinner style={{ width: '40px', height: '40px' }} />
      </div>
    )
  }

  return (
    <div className="katu">
      <header className="katu-hero katu-hero-ticket">
        <div>
          <span className="katu-eyebrow">SaYana Katu · Ticket de pago</span>
          <h1><i className="pi pi-ticket" aria-hidden="true" /> Ticket {orden.codigo}</h1>
          <p>
            Vigencia: 24 horas · hasta {fecha(orden.expiraEn)}. {info.mensaje}
          </p>
        </div>
        <Tag value={info.label} severity={info.severity} />
      </header>

      {error && <Message severity="error" text={error} className="w-full" />}

      <div className="katu-ticket">
        <div className="katu-ticket-detalle">
          <h2>Detalle</h2>
          <ul>
            {orden.items.map((item, indice) => (
              <li key={indice}>
                <span>
                  {item.cantidad} × {item.descripcion}
                </span>
                <strong>S/ {Number(item.importe).toFixed(2)}</strong>
              </li>
            ))}
          </ul>
          <div className="katu-ticket-total">
            <span>Importe total</span>
            <strong>S/ {Number(orden.total).toFixed(2)}</strong>
          </div>
          <p className="katu-ticket-doc">
            {orden.tipoComprobante} · {orden.docTipo} {orden.docNumero}
            {orden.razonSocial ? ` · ${orden.razonSocial}` : ''}
          </p>
        </div>

        <aside className="katu-ticket-pago">
          {estado === 'PENDIENTE' ? (
            <>
              <h2>Elige cómo pagar</h2>
              <div className="katu-metodos">
                {METODOS.map((m) => (
                  <button
                    key={m.key}
                    type="button"
                    className={`katu-metodo ${metodo === m.key ? 'activa' : ''}`}
                    onClick={() => setMetodo(m.key)}
                    aria-label={m.label}
                    aria-pressed={metodo === m.key}
                  >
                    <img src={m.logo} alt={m.label} />
                    {metodo === m.key && <i className="pi pi-check-circle katu-metodo-check" aria-hidden="true" />}
                  </button>
                ))}
              </div>
              <Button
                label={`Pagar S/ ${Number(orden.total).toFixed(2)}`}
                icon="pi pi-credit-card"
                loading={pagando}
                onClick={pagar}
              />
              <span className="katu-simulado">Pago interno simulado para la demo</span>
            </>
          ) : estado === 'VENCIDA' ? (
            <>
              <h2>Ticket vencido</h2>
              <p>Genera un ticket nuevo desde el carrito.</p>
              <Link to="/katu/carrito" className="katu-ver">
                Volver al carrito
              </Link>
            </>
          ) : (
            <>
              <h2>{info.label}</h2>
              <p>{info.mensaje}</p>
              {orden.comprobanteId && (
                <Button
                  label="Ver comprobante"
                  icon="pi pi-receipt"
                  onClick={() => navigate(`/katu/comprobante/${orden.comprobanteId}`)}
                />
              )}
              {retornoKipu && (
                <Button
                  label="Volver a Kipu"
                  icon="pi pi-arrow-left"
                  outlined
                  onClick={() => navigate(`/kipu/solicitud/${retornoKipu}`)}
                  data-testid="katu-volver-kipu"
                />
              )}
              <Link to="/katu/mis-compras" className="katu-ver">
                Ir a mis compras
              </Link>
            </>
          )}
        </aside>
      </div>
    </div>
  )
}

import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { kanchaApi } from '../../lib/kancha.js'

const ESTADOS = {
  PENDIENTE: { label: 'Pendiente', severity: 'warning' },
  APROBADA: { label: 'Aprobada', severity: 'success' },
  RECHAZADA: { label: 'Rechazada', severity: 'danger' },
  CANCELADA: { label: 'Cancelada', severity: 'secondary' },
}
const fecha = (valor) => (valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—')

export default function MisReservas() {
  const { session } = useAuth()
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)

  const cargar = useCallback(async () => {
    setCargando(true)
    try {
      setItems(await kanchaApi.misReservas(session.token))
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }, [session.token])
  useEffect(() => { cargar() }, [cargar])

  return (
    <div className="kancha">
      <section className="kancha-cabecera">
        <div>
          <span className="kancha-eyebrow">SaYana Kancha · Reservas</span>
          <h1>Mis reservas</h1>
          <p>Consulta el estado de tus solicitudes de espacio.</p>
        </div>
      </section>
      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && <div className="kancha-cargando"><ProgressSpinner style={{ width: '40px', height: '40px' }} /></div>}
      {!cargando && items.length === 0 && <p className="kancha-vacio">Aún no tienes reservas.</p>}
      <ul className="kancha-lista">
        {items.map((item) => (
          <li key={item.id} className="kancha-fila-clic" onClick={() => navigate(`/kancha/reservas/${item.id}`)}>
            <div>
              <strong>{item.codigo} · {item.espacioNombre}</strong>
              <span>{fecha(item.inicio)} — {fecha(item.fin)}</span>
              <span>{item.motivo}</span>
            </div>
            <Tag value={ESTADOS[item.estado]?.label || item.estado} severity={ESTADOS[item.estado]?.severity || 'info'} />
            <Button label="Ver detalle" size="small" outlined onClick={(e) => { e.stopPropagation(); navigate(`/kancha/reservas/${item.id}`) }} />
          </li>
        ))}
      </ul>
    </div>
  )
}

import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { useVista } from '../../lib/vista.jsx'
import { kanchaApi } from '../../lib/kancha.js'

const TIPOS = [
  { label: 'Todos los tipos', value: 'TODOS' },
  { label: 'Aulas', value: 'AULA' },
  { label: 'Laboratorios', value: 'LABORATORIO' },
  { label: 'Auditorios', value: 'AUDITORIO' },
  { label: 'Deportes', value: 'DEPORTE' },
  { label: 'Otros', value: 'OTRO' },
]

const fechaHora = (valor) => (valor ? valor.slice(0, 16) : '')

const hoyLocal = () => {
  const fecha = new Date()
  const p = (n) => String(n).padStart(2, '0')
  return `${fecha.getFullYear()}-${p(fecha.getMonth() + 1)}-${p(fecha.getDate())}`
}

export default function Espacios() {
  const { session } = useAuth()
  const { facultad } = useVista()
  const navigate = useNavigate()
  const [espacios, setEspacios] = useState([])
  const [tipo, setTipo] = useState('TODOS')
  const [q, setQ] = useState('')
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [detalle, setDetalle] = useState(null)
  const [intervalos, setIntervalos] = useState([])
  const [fechaDisponible, setFechaDisponible] = useState(hoyLocal())
  const [inicio, setInicio] = useState('')
  const [fin, setFin] = useState('')
  const [motivo, setMotivo] = useState('')
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      setEspacios(await kanchaApi.espacios(session.token, { facultad: facultad?.codigo, tipo: tipo === 'TODOS' ? '' : tipo, q }))
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }, [session.token, facultad?.codigo, tipo, q])

  useEffect(() => {
    cargar()
  }, [cargar])

  const abrir = async (espacio) => {
    setDetalle(espacio)
    setInicio('')
    setFin('')
    setMotivo('')
    setError(null)
    const hoy = hoyLocal()
    setFechaDisponible(hoy)
    try {
      setIntervalos(await kanchaApi.disponibilidad(session.token, espacio.id, hoy))
    } catch {
      setIntervalos([])
    }
  }

  const cambiarFechaDisponible = async (fecha) => {
    setFechaDisponible(fecha)
    if (!detalle || !fecha) return
    try {
      setIntervalos(await kanchaApi.disponibilidad(session.token, detalle.id, fecha))
    } catch {
      setIntervalos([])
    }
  }

  const reservar = async () => {
    setGuardando(true)
    setError(null)
    try {
      await kanchaApi.crearReserva(session.token, {
        espacioId: detalle.id,
        inicio: `${fechaHora(inicio)}:00`,
        fin: `${fechaHora(fin)}:00`,
        motivo,
      })
      setDetalle(null)
      navigate('/kancha/reservas')
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <div className="kancha">
      <section className="kancha-cabecera">
        <div>
          <span className="kancha-eyebrow">SaYana Kancha · Espacios</span>
          <h1>Reserva un espacio</h1>
          <p>Consulta disponibilidad, capacidad y tarifa por hora.</p>
        </div>
        <div className="kancha-filtros">
          <span className="kancha-buscar">
            <i className="pi pi-search" aria-hidden="true" />
            <InputText value={q} onChange={(e) => setQ(e.target.value)} placeholder="Buscar espacio…" />
          </span>
          <Dropdown value={tipo} options={TIPOS} onChange={(e) => setTipo(e.value)} />
        </div>
      </section>

      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && <div className="kancha-cargando"><ProgressSpinner style={{ width: '40px', height: '40px' }} /></div>}
      {!cargando && espacios.length === 0 && <p className="kancha-vacio">No encontramos espacios con esos filtros.</p>}

      <div className="kancha-grid">
        {espacios.map((espacio) => (
          <article className="kancha-card" key={espacio.id}>
            <div className="kancha-card-icono"><i className="pi pi-building" aria-hidden="true" /></div>
            <div className="kancha-card-cuerpo">
              <div className="kancha-card-top">
                <span className="kancha-codigo">{espacio.codigo}</span>
                <Tag value={espacio.tipo} severity="info" />
              </div>
              <h2>{espacio.nombre}</h2>
              <p>{espacio.ubicacion}</p>
              <div className="kancha-card-pie">
                <span><i className="pi pi-users" aria-hidden="true" /> {espacio.capacidad} personas</span>
                <span>S/ {Number(espacio.tarifaHora || 0).toFixed(2)} / hora</span>
              </div>
              <Button label="Ver y reservar" icon="pi pi-calendar-plus" size="small" onClick={() => abrir(espacio)} />
            </div>
          </article>
        ))}
      </div>

      <Dialog
        className="kancha-dialog"
        header={detalle?.nombre}
        visible={detalle !== null}
        style={{ width: 'min(620px, 94vw)' }}
        onHide={() => setDetalle(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setDetalle(null)} />
            <Button
              label="Solicitar reserva"
              icon="pi pi-calendar-plus"
              loading={guardando}
              disabled={!inicio || !fin || !motivo.trim()}
              onClick={reservar}
            />
          </div>
        }
      >
        {error && <Message severity="error" text={error} className="w-full mb-3" />}
        {detalle && (
          <div className="kancha-detalle">
            <p>{detalle.descripcion || 'Espacio de la universidad.'}</p>
            <div className="kancha-detalle-meta">
              <span><i className="pi pi-map-marker" aria-hidden="true" /> {detalle.ubicacion}</span>
              <span><i className="pi pi-users" aria-hidden="true" /> {detalle.capacidad}</span>
              <span>S/ {Number(detalle.tarifaHora || 0).toFixed(2)} / hora</span>
              <Tag value={detalle.requiereAprobacion ? 'Requiere aprobación' : 'Confirmación automática'} severity={detalle.requiereAprobacion ? 'warning' : 'success'} />
            </div>
            <div className="kancha-fecha-disponible">
              <label htmlFor="kancha-fecha">Disponibilidad del día</label>
              <input
                id="kancha-fecha"
                type="date"
                value={fechaDisponible}
                onChange={(e) => cambiarFechaDisponible(e.target.value)}
              />
            </div>
            <ul className="kancha-intervalos">
              {intervalos.length === 0 && <li>Sin reservas registradas para ese día.</li>}
              {intervalos.map((item, indice) => (
                <li key={`${item.inicio}-${indice}`}>
                  {item.inicio.slice(11, 16)} - {item.fin.slice(11, 16)} · {item.estado}
                </li>
              ))}
            </ul>
            <div className="kancha-form-grid">
              <div>
                <label htmlFor="kancha-inicio">Inicio</label>
                <input id="kancha-inicio" type="datetime-local" value={inicio} onChange={(e) => setInicio(e.target.value)} />
              </div>
              <div>
                <label htmlFor="kancha-fin">Fin</label>
                <input id="kancha-fin" type="datetime-local" value={fin} onChange={(e) => setFin(e.target.value)} />
              </div>
            </div>
            <label htmlFor="kancha-motivo">Motivo</label>
            <InputTextarea id="kancha-motivo" rows={3} value={motivo} onChange={(e) => setMotivo(e.target.value)} placeholder="Describe el uso del espacio" />
          </div>
        )}
      </Dialog>
    </div>
  )
}

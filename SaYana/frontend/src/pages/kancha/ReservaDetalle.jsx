import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { usePermisos } from '../../lib/permisos.js'
import { kanchaApi } from '../../lib/kancha.js'
import Resenas from '../../components/Resenas.jsx'
import { puedeReseñar } from '../../lib/resenas.js'

const ESTADOS = {
  PENDIENTE: { label: 'Pendiente', severity: 'warning' },
  APROBADA: { label: 'Aprobada', severity: 'success' },
  RECHAZADA: { label: 'Rechazada', severity: 'danger' },
  CANCELADA: { label: 'Cancelada', severity: 'secondary' },
}
const fecha = (valor) => (valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—')

export default function ReservaDetalle() {
  const { id } = useParams()
  const { session } = useAuth()
  const { puedeAprobarReservasKancha } = usePermisos()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [reserva, setReserva] = useState(null)
  const [error, setError] = useState(null)
  const [accionError, setAccionError] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [rechazo, setRechazo] = useState(false)
  const [observacion, setObservacion] = useState('')

  const volver = searchParams.get('volver') === 'bandeja' ? '/kancha/bandeja' : '/kancha/reservas'

  const cargar = useCallback(async () => {
    setError(null)
    setAccionError(null)
    try {
      setReserva(await kanchaApi.reserva(session.token, id))
    } catch (err) {
      setError(err.message)
    }
  }, [id, session.token])

  useEffect(() => { cargar() }, [cargar])

  const revisar = async (estado, nota) => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kanchaApi.revisarReserva(session.token, id, { estado, observacion: nota })
      setRechazo(false)
      setObservacion('')
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const cancelar = async () => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kanchaApi.cancelarReserva(session.token, id)
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  if (error) {
    return <div className="kancha"><Message severity="error" text={error} className="w-full" /><Button label="Volver" text onClick={() => navigate(volver)} /></div>
  }
  if (!reserva) {
    return <div className="kancha flex justify-content-center py-6"><ProgressSpinner style={{ width: '42px', height: '42px' }} /></div>
  }

  const estado = ESTADOS[reserva.estado] || { label: reserva.estado, severity: 'info' }
  const propio = reserva.usuarioId === session.usuario.id

  return (
    <div className="kancha kancha-solicitud-pagina">
      <Link to={volver} className="kancha-volver"><i className="pi pi-arrow-left" aria-hidden="true" /> Volver</Link>

      <div className="kancha-solicitud">
        <section className="sayana-card kancha-solicitud-main">
          <header className="kancha-solicitud-cabecera">
            <div>
              <span className="kancha-eyebrow">SaYana Kancha · Detalle de reserva</span>
              <h1>{reserva.codigo}</h1>
              <p>{reserva.espacioNombre} · {reserva.motivo}</p>
            </div>
            <Tag value={estado.label} severity={estado.severity} />
          </header>

          <div className={`kancha-estado-banner ${reserva.estado.toLowerCase()}`}>
            <i className={`pi ${reserva.requiereAprobacion ? 'pi-clock' : 'pi-check-circle'}`} aria-hidden="true" />
            <div>
              <strong>{reserva.requiereAprobacion ? 'Solicitud de reserva' : 'Reserva de confirmación automática'}</strong>
              <span>
                {reserva.estado === 'PENDIENTE' && 'La solicitud está pendiente de revisión por la facultad.'}
                {reserva.estado === 'APROBADA' && 'La reserva fue aprobada y está confirmada.'}
                {reserva.estado === 'RECHAZADA' && 'La reserva fue rechazada. Revisa la observación.'}
                {reserva.estado === 'CANCELADA' && 'La reserva fue cancelada.'}
              </span>
            </div>
            {reserva.estado === 'PENDIENTE' && <Tag value="En revisión" severity="warning" />}
          </div>

          {puedeReseñar('RESERVA', reserva.estado) && (
            <Resenas
              modulo="KANCHA"
              tipo="RESERVA"
              referenciaId={reserva.id}
              puedeEscribir={propio}
            />
          )}

          <div className="kancha-datos-grid">
            <div className="kancha-dato"><span>Inicio</span><strong>{fecha(reserva.inicio)}</strong></div>
            <div className="kancha-dato"><span>Fin</span><strong>{fecha(reserva.fin)}</strong></div>
            <div className="kancha-dato"><span>Total</span><strong>S/ {Number(reserva.total || 0).toFixed(2)}</strong></div>
            <div className="kancha-dato"><span>Solicitante</span><strong>{reserva.usuarioNombre}</strong></div>
          </div>

          <section className="kancha-bloque">
            <h3>Motivo</h3>
            <p>{reserva.motivo}</p>
            {reserva.observacion && <Message severity="warn" text={`Observación: ${reserva.observacion}`} className="w-full" />}
          </section>

          <section className="kancha-bloque">
            <h3>Seguimiento</h3>
            <ul className="kancha-timeline">
              {reserva.eventos?.map((evento, indice) => (
                <li key={`${evento.estado}-${indice}`}>
                  <span className="kancha-timeline-punto" aria-hidden="true" />
                  <div><strong>{evento.estado}</strong><span>{evento.descripcion} · {fecha(evento.creadoEn)}</span></div>
                </li>
              ))}
            </ul>
          </section>

          {accionError && <Message severity="error" text={accionError} className="w-full" />}

          <div className="kancha-solicitud-acciones">
            {propio && ['PENDIENTE', 'APROBADA'].includes(reserva.estado) && (
              <Button label="Cancelar reserva" icon="pi pi-times" severity="danger" outlined loading={guardando} onClick={cancelar} />
            )}
            {puedeAprobarReservasKancha && reserva.estado === 'PENDIENTE' && (
              <>
                <Button label="Rechazar" icon="pi pi-times" severity="danger" outlined onClick={() => setRechazo(true)} />
                <Button label="Aprobar reserva" icon="pi pi-check" loading={guardando} onClick={() => revisar('APROBADA')} />
              </>
            )}
          </div>
        </section>

        <aside className="kancha-detalle-aside">
          <div className="sayana-card kancha-info">
            <span className="kancha-info-titulo">Espacio</span>
            <dl>
              <div><dt>Nombre</dt><dd>{reserva.espacioNombre}</dd></div>
              <div><dt>Tipo</dt><dd>{reserva.espacioTipo || '—'}</dd></div>
              <div><dt>Ubicación</dt><dd>{reserva.espacioUbicacion || '—'}</dd></div>
              <div><dt>Capacidad</dt><dd>{reserva.capacidad || '—'} personas</dd></div>
              <div><dt>Tarifa</dt><dd>S/ {Number(reserva.tarifaHora || 0).toFixed(2)} / hora</dd></div>
              <div><dt>Aprobación</dt><dd>{reserva.requiereAprobacion ? 'Requerida' : 'Automática'}</dd></div>
            </dl>
          </div>

          <div className="sayana-card kancha-info">
            <span className="kancha-info-titulo">Solicitud</span>
            <dl>
              <div><dt>Facultad</dt><dd>{reserva.facultadNombre}</dd></div>
              <div><dt>Solicitante</dt><dd>{reserva.usuarioNombre}</dd></div>
              <div><dt>Fecha de solicitud</dt><dd>{fecha(reserva.creadoEn)}</dd></div>
              <div><dt>Estado</dt><dd><Tag value={estado.label} severity={estado.severity} /></dd></div>
            </dl>
          </div>
        </aside>
      </div>

      <Dialog className="kancha-dialog" header="Rechazar reserva" visible={rechazo} style={{ width: 'min(500px, 94vw)' }} onHide={() => setRechazo(false)} footer={<div className="flex justify-content-end gap-2"><Button label="Cancelar" text onClick={() => setRechazo(false)} /><Button label="Rechazar reserva" severity="danger" loading={guardando} onClick={() => revisar('RECHAZADA', observacion)} /></div>}>
        <p>Indica el motivo del rechazo para que el solicitante pueda corregirlo.</p>
        <InputTextarea rows={3} className="w-full" value={observacion} onChange={(e) => setObservacion(e.target.value)} placeholder="Motivo del rechazo" />
      </Dialog>
    </div>
  )
}

import { useCallback, useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import PaginadorModulo from '../../components/PaginadorModulo.jsx'
import ResenasBandeja from '../../components/ResenasBandeja.jsx'
import { useAuth } from '../../lib/auth.jsx'
import { usePermisos } from '../../lib/permisos.js'
import { useVista } from '../../lib/vista.jsx'
import { kanchaApi } from '../../lib/kancha.js'

const ESTADOS_RESERVA = {
  PENDIENTE: { label: 'Pendiente', severity: 'warning' },
  APROBADA: { label: 'Aprobada', severity: 'success' },
  RECHAZADA: { label: 'Rechazada', severity: 'danger' },
  CANCELADA: { label: 'Cancelada', severity: 'secondary' },
}
const ESTADOS_INCIDENCIA = {
  REPORTADO: { label: 'Reportado', severity: 'warning' },
  ASIGNADO: { label: 'Asignado', severity: 'info' },
  EN_ATENCION: { label: 'En atención', severity: 'info' },
  RESUELTO: { label: 'Resuelto', severity: 'success' },
  CERRADO: { label: 'Cerrado', severity: 'secondary' },
}
const FILTRO_RESERVA = [
  { label: 'Todos los estados', value: 'TODAS' },
  { label: 'Pendientes', value: 'PENDIENTE' },
  { label: 'Aprobadas', value: 'APROBADA' },
  { label: 'Rechazadas', value: 'RECHAZADA' },
  { label: 'Canceladas', value: 'CANCELADA' },
]
const FILTRO_INCIDENCIA = [
  { label: 'Todos los estados', value: 'TODAS' },
  { label: 'Reportadas', value: 'REPORTADO' },
  { label: 'Asignadas', value: 'ASIGNADO' },
  { label: 'En atención', value: 'EN_ATENCION' },
  { label: 'Resueltas', value: 'RESUELTO' },
  { label: 'Cerradas', value: 'CERRADO' },
]
const fecha = (valor) => (valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—')

export default function BandejaKancha() {
  const { session } = useAuth()
  const navigate = useNavigate()
  const { facultad } = useVista()
  const { puedeAprobarReservasKancha, puedeMantenerKancha } = usePermisos()
  const [tab, setTab] = useState('reservas')
  const [reservas, setReservas] = useState([])
  const [incidencias, setIncidencias] = useState([])
  const [estadoReserva, setEstadoReserva] = useState('TODAS')
  const [estadoIncidencia, setEstadoIncidencia] = useState('TODAS')
  const [q, setQ] = useState('')
  const [paginaReserva, setPaginaReserva] = useState(0)
  const [paginaIncidencia, setPaginaIncidencia] = useState(0)
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [rechazo, setRechazo] = useState(null)
  const [observacion, setObservacion] = useState('')

  const cargar = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      const [r, i] = await Promise.all([
        kanchaApi.bandejaReservas(session.token, facultad?.codigo),
        kanchaApi.bandejaIncidencias(session.token, facultad?.codigo),
      ])
      setReservas(r)
      setIncidencias(i)
    } catch (err) { setError(err.message) } finally { setCargando(false) }
  }, [session.token, facultad?.codigo])
  useEffect(() => { cargar() }, [cargar])

  const reservasVisibles = useMemo(() => {
    const texto = q.trim().toLowerCase()
    return reservas.filter((item) => {
      if (estadoReserva !== 'TODAS' && item.estado !== estadoReserva) return false
      if (!texto) return true
      return `${item.codigo} ${item.espacioNombre} ${item.motivo} ${item.usuarioNombre}`.toLowerCase().includes(texto)
    })
  }, [reservas, estadoReserva, q])

  const incidenciasVisibles = useMemo(() => {
    const texto = q.trim().toLowerCase()
    return incidencias.filter((item) => {
      if (estadoIncidencia !== 'TODAS' && item.estado !== estadoIncidencia) return false
      if (!texto) return true
      return `${item.codigo} ${item.categoriaNombre} ${item.descripcion} ${item.usuarioNombre}`.toLowerCase().includes(texto)
    })
  }, [incidencias, estadoIncidencia, q])

  const reservasPagina = reservasVisibles.slice(paginaReserva * 10, (paginaReserva + 1) * 10)
  const incidenciasPagina = incidenciasVisibles.slice(paginaIncidencia * 10, (paginaIncidencia + 1) * 10)

  useEffect(() => { setPaginaReserva(0) }, [estadoReserva, q])
  useEffect(() => { setPaginaIncidencia(0) }, [estadoIncidencia, q])

  const revisarReserva = async (reserva, estado, nota) => {
    try {
      await kanchaApi.revisarReserva(session.token, reserva.id, { estado, observacion: nota })
      setRechazo(null)
      setObservacion('')
      await cargar()
    } catch (err) { setError(err.message) }
  }

  const asignarme = async (incidencia) => {
    try {
      await kanchaApi.asignarIncidencia(session.token, incidencia.id, session.usuario.id)
      await cargar()
    } catch (err) { setError(err.message) }
  }

  const cambiarEstado = async (incidencia, estado) => {
    try {
      await kanchaApi.revisarIncidencia(session.token, incidencia.id, { estado })
      await cargar()
    } catch (err) { setError(err.message) }
  }

  const accionesIncidencia = (incidencia) => {
    const esMio = incidencia.asignadoA === session.usuario.id
    return (
      <>
        {!incidencia.asignadoA && (
          <Button label="Asignarme" icon="pi pi-user-plus" size="small" outlined onClick={(e) => { e.stopPropagation(); asignarme(incidencia) }} />
        )}
        {incidencia.estado === 'ASIGNADO' && (esMio || puedeMantenerKancha) && (
          <Button label="Atender" icon="pi pi-play" size="small" onClick={(e) => { e.stopPropagation(); cambiarEstado(incidencia, 'EN_ATENCION') }} />
        )}
        {incidencia.estado === 'EN_ATENCION' && (esMio || puedeMantenerKancha) && (
          <Button label="Resolver" icon="pi pi-check" size="small" onClick={(e) => { e.stopPropagation(); cambiarEstado(incidencia, 'RESUELTO') }} />
        )}
        {incidencia.estado === 'RESUELTO' && puedeMantenerKancha && (
          <Button label="Cerrar incidencia" icon="pi pi-lock" size="small" text onClick={(e) => { e.stopPropagation(); cambiarEstado(incidencia, 'CERRADO') }} />
        )}
      </>
    )
  }

  return (
    <div className="kancha">
      <section className="kancha-cabecera">
        <div>
          <span className="kancha-eyebrow">SaYana Kancha · Atención</span>
          <h1>Bandeja de espacios e incidencias</h1>
          <p>{facultad ? facultad.nombre : 'Todas las facultades'} · revisa cada solicitud antes de actuar.</p>
        </div>
        <div className="wallet-tabs" role="tablist">
          <button type="button" className={`wallet-tab ${tab === 'reservas' ? 'activa' : ''}`} onClick={() => setTab('reservas')}>Reservas</button>
          <button type="button" className={`wallet-tab ${tab === 'incidencias' ? 'activa' : ''}`} onClick={() => setTab('incidencias')}>Incidencias</button>
          <button type="button" className={`wallet-tab ${tab === 'resenas' ? 'activa' : ''}`} onClick={() => setTab('resenas')}>Reseñas</button>
        </div>
      </section>

      {tab === 'resenas' ? (
        <ResenasBandeja modulo="KANCHA" facultadCodigo={facultad?.codigo} />
      ) : (
        <>
      <div className="kancha-bandeja-filtros">
        <span className="kancha-buscar">
          <i className="pi pi-search" aria-hidden="true" />
          <InputText value={q} onChange={(e) => setQ(e.target.value)} placeholder="Buscar por código, espacio o persona…" />
        </span>
        {tab === 'reservas'
          ? <Dropdown value={estadoReserva} options={FILTRO_RESERVA} onChange={(e) => setEstadoReserva(e.value)} />
          : <Dropdown value={estadoIncidencia} options={FILTRO_INCIDENCIA} onChange={(e) => setEstadoIncidencia(e.value)} />}
      </div>

      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && <div className="kancha-cargando"><ProgressSpinner style={{ width: '40px', height: '40px' }} /></div>}

      {!cargando && tab === 'reservas' && (
        <ul className="kancha-lista">
          {reservasVisibles.length === 0 && <li className="kancha-vacio">No hay reservas con esos filtros.</li>}
          {reservasPagina.map((reserva) => (
            <li key={reserva.id} className="kancha-fila-clic" onClick={() => navigate(`/kancha/reservas/${reserva.id}?volver=bandeja`)}>
              <div>
                <strong>{reserva.codigo} · {reserva.espacioNombre}</strong>
                <span>{fecha(reserva.inicio)} — {fecha(reserva.fin)}</span>
                <span>{reserva.motivo} · {reserva.usuarioNombre}</span>
                <span>{reserva.asignadoNombre ? `Asignada a ${reserva.asignadoNombre}` : 'Sin asignación'}</span>
              </div>
              <Tag value={ESTADOS_RESERVA[reserva.estado]?.label || reserva.estado} severity={ESTADOS_RESERVA[reserva.estado]?.severity || 'info'} />
              <div className="flex gap-1 flex-wrap" onClick={(e) => e.stopPropagation()}>
                {reserva.estado === 'PENDIENTE' && puedeAprobarReservasKancha && (
                  <>
                    <Button label="Aprobar" icon="pi pi-check" size="small" onClick={() => revisarReserva(reserva, 'APROBADA')} />
                    <Button label="Rechazar" icon="pi pi-times" size="small" outlined severity="danger" onClick={() => setRechazo(reserva)} />
                  </>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}
      {!cargando && tab === 'reservas' && <PaginadorModulo pagina={Math.min(paginaReserva, Math.max(Math.ceil(reservasVisibles.length / 10) - 1, 0))} totalPaginas={Math.ceil(reservasVisibles.length / 10)} total={reservasVisibles.length} onCambiar={setPaginaReserva} variante="kancha" />}

      {!cargando && tab === 'incidencias' && (
        <ul className="kancha-lista">
          {incidenciasVisibles.length === 0 && <li className="kancha-vacio">No hay incidencias con esos filtros.</li>}
          {incidenciasPagina.map((incidencia) => (
            <li key={incidencia.id} className="kancha-fila-clic" onClick={() => navigate(`/kancha/incidencias/${incidencia.id}?volver=bandeja`)}>
              <div>
                <strong>{incidencia.codigo} · {incidencia.categoriaNombre}</strong>
                <span>{incidencia.descripcion}</span>
                <span>{incidencia.espacioNombre || incidencia.ubicacion} · {incidencia.usuarioNombre}</span>
                <span>{incidencia.asignadoNombre ? `Asignada a ${incidencia.asignadoNombre}` : 'Sin asignar'}{incidencia.fechaLimite ? ` · vence ${incidencia.fechaLimite}` : ''}</span>
              </div>
              <Tag value={ESTADOS_INCIDENCIA[incidencia.estado]?.label || incidencia.estado} severity={ESTADOS_INCIDENCIA[incidencia.estado]?.severity || 'info'} />
              <div className="flex gap-1 flex-wrap" onClick={(e) => e.stopPropagation()}>
                {accionesIncidencia(incidencia)}
              </div>
            </li>
          ))}
        </ul>
      )}
      {!cargando && tab === 'incidencias' && <PaginadorModulo pagina={Math.min(paginaIncidencia, Math.max(Math.ceil(incidenciasVisibles.length / 10) - 1, 0))} totalPaginas={Math.ceil(incidenciasVisibles.length / 10)} total={incidenciasVisibles.length} onCambiar={setPaginaIncidencia} variante="kancha" />}
        </>
      )}

      <Dialog className="kancha-dialog" header={`Rechazar reserva ${rechazo?.codigo || ''}`} visible={rechazo !== null} style={{ width: 'min(500px, 94vw)' }} onHide={() => setRechazo(null)} footer={<div className="flex justify-content-end gap-2"><Button label="Cancelar" text onClick={() => setRechazo(null)} /><Button label="Rechazar" severity="danger" onClick={() => revisarReserva(rechazo, 'RECHAZADA', observacion)} /></div>}>
        <InputTextarea rows={3} className="w-full" value={observacion} onChange={(e) => setObservacion(e.target.value)} placeholder="Motivo del rechazo" />
      </Dialog>
    </div>
  )
}

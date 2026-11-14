import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { Tag } from 'primereact/tag'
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
const fecha = (valor) => (valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—')

export default function KanchaHome() {
  const { session } = useAuth()
  const navigate = useNavigate()
  const { puedeAtenderKancha } = usePermisos()
  const { facultad } = useVista()
  const [resumen, setResumen] = useState(null)
  const [ultimaReserva, setUltimaReserva] = useState(null)
  const [ultimaIncidencia, setUltimaIncidencia] = useState(null)
  const [cargandoRecientes, setCargandoRecientes] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    let activo = true
    setError(null)
    kanchaApi.resumen(session.token)
      .then((data) => { if (activo) setResumen(data) })
      .catch((err) => { if (activo) setError(err.message) })

    const cargarRecientes = async () => {
      setCargandoRecientes(true)
      try {
        const [reservas, incidencias] = await Promise.all([
          puedeAtenderKancha
            ? kanchaApi.bandejaReservas(session.token, facultad?.codigo)
            : kanchaApi.misReservas(session.token),
          puedeAtenderKancha
            ? kanchaApi.bandejaIncidencias(session.token, facultad?.codigo)
            : kanchaApi.misIncidencias(session.token),
        ])
        if (activo) {
          setUltimaReserva(reservas[0] || null)
          setUltimaIncidencia(incidencias[0] || null)
        }
      } catch (err) {
        if (activo) setError(err.message)
      } finally {
        if (activo) setCargandoRecientes(false)
      }
    }
    cargarRecientes()
    return () => { activo = false }
  }, [session.token, puedeAtenderKancha, facultad?.codigo])


  const accesos = [
    { to: '/kancha/espacios', icono: 'pi-calendar', titulo: 'Reservar un espacio', texto: 'Aulas, laboratorios, auditorios y más.' },
    { to: '/kancha/reservas', icono: 'pi-list', titulo: 'Mis reservas', texto: 'Consulta el estado y el horario de tus reservas.' },
    { to: '/kancha/incidencias', icono: 'pi-camera', titulo: 'Reportar una incidencia', texto: 'Envía una foto y sigue la atención.' },
  ]
  if (puedeAtenderKancha) {
    accesos.push({ to: '/kancha/bandeja', icono: 'pi-wrench', titulo: 'Bandeja de atención', texto: 'Aprueba reservas y atiende incidencias.' })
  }


  const abrirReserva = (reserva) => navigate(`/kancha/reservas/${reserva.id}${puedeAtenderKancha ? '?volver=bandeja' : ''}`)
  const abrirIncidencia = (incidencia) => navigate(`/kancha/incidencias/${incidencia.id}${puedeAtenderKancha ? '?volver=bandeja' : ''}`)

  return (
    <div className="kancha">
      <header className="kancha-hero">
        <div>
          <span className="kancha-eyebrow">SaYana Kancha · Espacios e incidencias</span>
          <h1>Hola, {session.usuario?.nombre || 'comunidad sanmarquina'}</h1>
          <p>Reserva espacios del campus y reporta incidencias con seguimiento en tiempo real.</p>
        </div>
        <Link to="/kancha/espacios" className="kancha-hero-cta">
          Explorar espacios <i className="pi pi-arrow-right" aria-hidden="true" />
        </Link>
      </header>

      {error && <Message severity="error" text={error} className="w-full" />}

      {resumen && (
        <div className="kancha-resumen">
          <article><strong>{resumen.espacios}</strong><span>espacios</span></article>
          <article><strong>{resumen.reservasPendientes}</strong><span>reservas pendientes</span></article>
          <article><strong>{resumen.reservasAprobadas}</strong><span>reservas aprobadas</span></article>
          <article><strong>{resumen.incidenciasAbiertas}</strong><span>incidencias abiertas</span></article>
          <article><strong>{resumen.incidenciasResueltas}</strong><span>incidencias resueltas</span></article>
        </div>
      )}

      <div className="kancha-accesos">
        {accesos.map((acceso) => (
          <Link key={acceso.to} to={acceso.to} className="kancha-acceso">
            <i className={`pi ${acceso.icono}`} aria-hidden="true" />
            <strong>{acceso.titulo}</strong>
            <span>{acceso.texto}</span>
          </Link>
        ))}
      </div>

      <div className="kancha-acciones">
        <Button label="Ver mis reservas" icon="pi pi-list" outlined onClick={() => navigate('/kancha/reservas')} />
        <Button label="Ver mis incidencias" icon="pi pi-search" text onClick={() => navigate('/kancha/incidencias')} />
      </div>

      <section className="kancha-recientes" aria-label="Actividad reciente">
        <article className="kancha-reciente">
          <span className="kancha-reciente-icono" aria-hidden="true"><i className="pi pi-calendar" /></span>
          <div className="kancha-reciente-cuerpo">
            <div className="kancha-reciente-cabecera">
              <span className="kancha-reciente-etiqueta">Última reserva</span>
              {ultimaReserva && (
                <Tag
                  value={ESTADOS_RESERVA[ultimaReserva.estado]?.label || ultimaReserva.estado}
                  severity={ESTADOS_RESERVA[ultimaReserva.estado]?.severity || 'info'}
                />
              )}
            </div>
            {ultimaReserva ? (
              <button type="button" className="kancha-reciente-enlace" onClick={() => abrirReserva(ultimaReserva)}>
                <strong>{ultimaReserva.codigo} · {ultimaReserva.espacioNombre}</strong>
                <span>{fecha(ultimaReserva.inicio)} — {fecha(ultimaReserva.fin)}</span>
                <span>{ultimaReserva.motivo}{puedeAtenderKancha ? ` · ${ultimaReserva.usuarioNombre}` : ''}</span>
              </button>
            ) : (
              <span className="kancha-reciente-vacio">
                {cargandoRecientes ? 'Cargando reservas…' : 'Todavía no hay reservas registradas.'}
              </span>
            )}
          </div>
          {ultimaReserva && (
            <Button label="Ver detalle" icon="pi pi-eye" size="small" outlined onClick={() => abrirReserva(ultimaReserva)} />
          )}
        </article>

        <article className="kancha-reciente">
          <span className="kancha-reciente-icono" aria-hidden="true"><i className="pi pi-exclamation-triangle" /></span>
          <div className="kancha-reciente-cuerpo">
            <div className="kancha-reciente-cabecera">
              <span className="kancha-reciente-etiqueta">Última incidencia</span>
              {ultimaIncidencia && (
                <Tag
                  value={ESTADOS_INCIDENCIA[ultimaIncidencia.estado]?.label || ultimaIncidencia.estado}
                  severity={ESTADOS_INCIDENCIA[ultimaIncidencia.estado]?.severity || 'info'}
                />
              )}
            </div>
            {ultimaIncidencia ? (
              <button type="button" className="kancha-reciente-enlace" onClick={() => abrirIncidencia(ultimaIncidencia)}>
                <strong>{ultimaIncidencia.codigo} · {ultimaIncidencia.categoriaNombre}</strong>
                <span>{ultimaIncidencia.descripcion}</span>
                <span>{ultimaIncidencia.espacioNombre || ultimaIncidencia.ubicacion} · {fecha(ultimaIncidencia.creadoEn)}</span>
              </button>
            ) : (
              <span className="kancha-reciente-vacio">
                {cargandoRecientes ? 'Cargando incidencias…' : 'Todavía no hay incidencias reportadas.'}
              </span>
            )}
          </div>
          {ultimaIncidencia && (
            <Button label="Ver detalle" icon="pi pi-eye" size="small" outlined onClick={() => abrirIncidencia(ultimaIncidencia)} />
          )}
        </article>
      </section>

    </div>
  )
}

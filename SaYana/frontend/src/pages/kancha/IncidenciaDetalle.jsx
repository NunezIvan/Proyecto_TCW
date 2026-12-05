import { useCallback, useEffect, useState } from 'react'
import { Link, useNavigate, useParams, useSearchParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { usePermisos } from '../../lib/permisos.js'
import { fotoIncidencia, kanchaApi } from '../../lib/kancha.js'
import Resenas from '../../components/Resenas.jsx'
import { puedeReseñar } from '../../lib/resenas.js'

const ESTADOS = {
  REPORTADO: { label: 'Reportado', severity: 'warning' },
  ASIGNADO: { label: 'Asignado', severity: 'info' },
  EN_ATENCION: { label: 'En atención', severity: 'info' },
  RESUELTO: { label: 'Resuelto', severity: 'success' },
  CERRADO: { label: 'Cerrado', severity: 'secondary' },
}
const fecha = (valor) => (valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—')

export default function IncidenciaDetalle() {
  const { id } = useParams()
  const { session } = useAuth()
  const { puedeMantenerKancha } = usePermisos()
  const navigate = useNavigate()
  const [searchParams] = useSearchParams()
  const [incidencia, setIncidencia] = useState(null)
  const [foto, setFoto] = useState(null)
  const [error, setError] = useState(null)
  const [accionError, setAccionError] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const volver = searchParams.get('volver') === 'bandeja' ? '/kancha/bandeja' : '/kancha/incidencias'

  const cargar = useCallback(async () => {
    setError(null)
    setAccionError(null)
    try {
      const data = await kanchaApi.incidencia(session.token, id)
      setIncidencia(data)
      setFoto(null)
      if (data.tieneFoto) {
        try { setFoto(await fotoIncidencia(session.token, data.id)) } catch { setFoto(null) }
      }
    } catch (err) {
      setError(err.message)
    }
  }, [id, session.token])

  useEffect(() => { cargar() }, [cargar])
  useEffect(() => () => { if (foto) URL.revokeObjectURL(foto) }, [foto])

  const cambiarEstado = async (estado) => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kanchaApi.revisarIncidencia(session.token, id, { estado })
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const asignarme = async () => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kanchaApi.asignarIncidencia(session.token, id, session.usuario.id)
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
  if (!incidencia) {
    return <div className="kancha flex justify-content-center py-6"><ProgressSpinner style={{ width: '42px', height: '42px' }} /></div>
  }

  const estado = ESTADOS[incidencia.estado] || { label: incidencia.estado, severity: 'info' }
  const esSolicitante = incidencia.usuarioId === session.usuario.id
  const esMio = incidencia.asignadoA === session.usuario.id
  const puedeGestionar = puedeMantenerKancha
  const vencida = incidencia.fechaLimite && new Date(`${incidencia.fechaLimite}T23:59:59`) < new Date() && !['RESUELTO', 'CERRADO'].includes(incidencia.estado)

  return (
    <div className="kancha kancha-solicitud-pagina">
      <Link to={volver} className="kancha-volver"><i className="pi pi-arrow-left" aria-hidden="true" /> Volver</Link>

      <div className="kancha-solicitud">
        <section className="sayana-card kancha-solicitud-main">
          <header className="kancha-solicitud-cabecera">
            <div>
              <span className="kancha-eyebrow">SaYana Kancha · Detalle de incidencia</span>
              <h1>{incidencia.codigo}</h1>
              <p>{incidencia.categoriaNombre} · {incidencia.espacioNombre || incidencia.ubicacion}</p>
            </div>
            <Tag value={estado.label} severity={estado.severity} />
          </header>

          <div className={`kancha-estado-banner ${vencida ? 'vencida' : incidencia.estado.toLowerCase()}`}>
            <i className={`pi ${vencida ? 'pi-exclamation-triangle' : 'pi-info-circle'}`} aria-hidden="true" />
            <div>
              <strong>{vencida ? 'Atención fuera de plazo' : 'Estado de atención'}</strong>
              <span>
                {incidencia.estado === 'REPORTADO' && 'La incidencia está pendiente de asignación.'}
                {incidencia.estado === 'ASIGNADO' && 'La incidencia ya tiene un responsable asignado.'}
                {incidencia.estado === 'EN_ATENCION' && 'El responsable está atendiendo la incidencia.'}
                {incidencia.estado === 'RESUELTO' && 'La incidencia fue resuelta; pendiente de cierre.'}
                {incidencia.estado === 'CERRADO' && 'La incidencia fue cerrada.'}
                {incidencia.fechaLimite && ` · Fecha límite: ${incidencia.fechaLimite}`}
              </span>
            </div>
            <Tag value={incidencia.prioridad} severity={incidencia.prioridad === 'ALTA' ? 'danger' : 'info'} />
          </div>

          {puedeReseñar('INCIDENCIA', incidencia.estado) && (
            <Resenas
              modulo="KANCHA"
              tipo="INCIDENCIA"
              referenciaId={incidencia.id}
              puedeEscribir={esSolicitante}
            />
          )}

          <div className="kancha-datos-grid">
            <div className="kancha-dato"><span>Prioridad</span><strong>{incidencia.prioridad}</strong></div>
            <div className="kancha-dato"><span>Reportado por</span><strong>{incidencia.usuarioNombre}</strong></div>
            <div className="kancha-dato"><span>Responsable</span><strong>{incidencia.asignadoNombre || 'Sin asignar'}</strong></div>
            <div className="kancha-dato"><span>Fecha límite</span><strong>{incidencia.fechaLimite || '—'}</strong></div>
          </div>

          <section className="kancha-bloque">
            <h3>Descripción</h3>
            <p>{incidencia.descripcion}</p>
            <p className="kancha-detalle-sub"><strong>Ubicación:</strong> {incidencia.espacioNombre || incidencia.ubicacion}</p>
            {incidencia.observacion && <Message severity="warn" text={`Observación: ${incidencia.observacion}`} className="w-full" />}
            {foto && <img className="kancha-foto" src={foto} alt="Evidencia de la incidencia" />}
          </section>

          <section className="kancha-bloque">
            <h3>Seguimiento</h3>
            <ul className="kancha-timeline">
              {incidencia.eventos?.map((evento, indice) => (
                <li key={`${evento.estado}-${indice}`}>
                  <span className="kancha-timeline-punto" aria-hidden="true" />
                  <div><strong>{evento.estado}</strong><span>{evento.descripcion} · {fecha(evento.creadoEn)}</span></div>
                </li>
              ))}
            </ul>
          </section>

          {accionError && <Message severity="error" text={accionError} className="w-full" />}

          <div className="kancha-solicitud-acciones">
            {incidencia.estado === 'REPORTADO' && !incidencia.asignadoA && (
              <Button label="Asignarme" icon="pi pi-user-plus" outlined loading={guardando} onClick={asignarme} />
            )}
            {incidencia.estado === 'ASIGNADO' && (esMio || puedeGestionar) && (
              <Button label="Atender" icon="pi pi-play" loading={guardando} onClick={() => cambiarEstado('EN_ATENCION')} />
            )}
            {incidencia.estado === 'EN_ATENCION' && (esMio || puedeGestionar) && (
              <Button label="Resolver" icon="pi pi-check" loading={guardando} onClick={() => cambiarEstado('RESUELTO')} />
            )}
            {incidencia.estado === 'RESUELTO' && puedeGestionar && (
              <Button label="Cerrar incidencia" icon="pi pi-lock" loading={guardando} onClick={() => cambiarEstado('CERRADO')} />
            )}
          </div>
        </section>

        <aside className="kancha-detalle-aside">
          <div className="sayana-card kancha-info">
            <span className="kancha-info-titulo">Ubicación</span>
            <dl>
              <div><dt>Espacio</dt><dd>{incidencia.espacioNombre || 'No especificado'}</dd></div>
              <div><dt>Referencia</dt><dd>{incidencia.ubicacion}</dd></div>
              <div><dt>Facultad</dt><dd>{incidencia.facultadNombre}</dd></div>
            </dl>
          </div>
          <div className="sayana-card kancha-info">
            <span className="kancha-info-titulo">Reporte</span>
            <dl>
              <div><dt>Categoría</dt><dd>{incidencia.categoriaNombre}</dd></div>
              <div><dt>Prioridad</dt><dd>{incidencia.prioridad}</dd></div>
              <div><dt>Reportado por</dt><dd>{incidencia.usuarioNombre}</dd></div>
              <div><dt>Fecha de reporte</dt><dd>{fecha(incidencia.creadoEn)}</dd></div>
            </dl>
          </div>
          <div className="sayana-card kancha-info">
            <span className="kancha-info-titulo">Atención</span>
            <dl>
              <div><dt>Responsable</dt><dd>{incidencia.asignadoNombre || 'Sin asignar'}</dd></div>
              <div><dt>Fecha límite</dt><dd>{incidencia.fechaLimite || '—'}</dd></div>
              <div><dt>Estado</dt><dd><Tag value={estado.label} severity={estado.severity} /></dd></div>
            </dl>
          </div>
        </aside>
      </div>
    </div>
  )
}

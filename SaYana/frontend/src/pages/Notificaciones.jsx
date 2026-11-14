import { useMemo, useState } from 'react'
import { Button } from 'primereact/button'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import NotificacionDetalleDialog from '../components/NotificacionDetalleDialog.jsx'
import NotificacionIcono from '../components/NotificacionIcono.jsx'
import { useNotificaciones } from '../lib/notificaciones.jsx'
import { fechaHora } from '../lib/notificacionesFormato.js'

const SUBSISTEMAS = [
  { label: 'Todos los orígenes', value: 'TODOS' },
  { label: 'SaYana (general)', value: 'SAYANA' },
  { label: 'Katu', value: 'KATU' },
  { label: 'Kipu', value: 'KIPU' },
  { label: 'Kancha', value: 'KANCHA' },
]

const ESTADOS = [
  { label: 'Todas', value: 'TODAS' },
  { label: 'No leídas', value: 'no-leidas' },
  { label: 'Leídas', value: 'leidas' },
]

export default function Notificaciones() {
  const { items, noLeidas, cargando, error, marcarLeida, eliminar, limpiar } = useNotificaciones()
  const [subsistema, setSubsistema] = useState('TODOS')
  const [estado, setEstado] = useState('TODAS')
  const [q, setQ] = useState('')
  const [seleccion, setSeleccion] = useState(null)

  const filtradas = useMemo(() => {
    const texto = q.trim().toLowerCase()
    return items.filter((n) => {
      if (subsistema === 'SAYANA') {
        if (n.subsistema) {
          return false
        }
      } else if (subsistema !== 'TODOS' && n.subsistema !== subsistema) {
        return false
      }
      if (estado === 'no-leidas' && n.leida) {
        return false
      }
      if (estado === 'leidas' && !n.leida) {
        return false
      }
      if (texto && !`${n.tipo} ${n.mensaje}`.toLowerCase().includes(texto)) {
        return false
      }
      return true
    })
  }, [items, subsistema, estado, q])

  return (
    <div className="sayana-card notif-historial">
      <div className="flex align-items-center justify-content-between gap-3 flex-wrap">
        <div>
          <h1 style={{ fontSize: '1.5rem', marginBottom: '0.25rem' }}>Historial de notificaciones</h1>
          <p style={{ color: 'var(--text-color-secondary)', margin: 0 }}>
            {noLeidas > 0 ? `${noLeidas} sin leer · ` : ''}
            {items.length} notificación{items.length === 1 ? '' : 'es'} de todos los subsistemas.
          </p>
        </div>
        {items.length > 0 && (
          <Button
            label="Limpiar todo"
            icon="pi pi-trash"
            severity="danger"
            outlined
            onClick={limpiar}
            data-testid="notif-hist-limpiar"
          />
        )}
      </div>

      <div className="notif-hist-filtros">
        <span className="notif-hist-buscar">
          <i className="pi pi-search" aria-hidden="true" />
          <InputText value={q} onChange={(e) => setQ(e.target.value)} placeholder="Buscar notificación…" className="w-full" />
        </span>
        <Dropdown value={subsistema} options={SUBSISTEMAS} onChange={(e) => setSubsistema(e.value)} />
        <Dropdown value={estado} options={ESTADOS} onChange={(e) => setEstado(e.value)} />
      </div>

      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      {cargando && (
        <div className="flex justify-content-center py-5">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      )}
      {!cargando && filtradas.length === 0 && (
        <p className="notif-hist-vacio">No hay notificaciones con esos filtros.</p>
      )}

      <ul className="notif-hist-lista">
        {filtradas.map((n) => (
          <li key={n.id} className={`notif-hist-fila ${n.leida ? 'leida' : 'no-leida'}`}>
            <NotificacionIcono subsistema={n.subsistema} />
            <div className="notif-hist-cuerpo">
              <div className="notif-hist-linea">
                <span className="notif-tipo">{n.tipo}</span>
                {!n.leida && <span className="notif-punto" aria-label="No leída" />}
              </div>
              <p>{n.mensaje}</p>
              <span className="notif-fecha">{fechaHora(n.creadoEn)}</span>
            </div>
            <div className="notif-hist-acciones">
              <Button
                label="Ver detalle"
                icon="pi pi-info-circle"
                size="small"
                outlined
                onClick={() => setSeleccion(n)}
                data-testid={`notif-ver-${n.id}`}
              />
              {!n.leida && (
                <Button label="Marcar leída" size="small" text onClick={() => marcarLeida(n.id)} />
              )}
              <Button
                icon="pi pi-trash"
                size="small"
                text
                rounded
                severity="danger"
                aria-label="Eliminar notificación"
                onClick={() => eliminar(n.id)}
              />
            </div>
          </li>
        ))}
      </ul>

      <NotificacionDetalleDialog
        notificacion={seleccion}
        visible={Boolean(seleccion)}
        onHide={() => setSeleccion(null)}
      />
    </div>
  )
}

import { useEffect, useMemo, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { InputText } from 'primereact/inputtext'
import { Dropdown } from 'primereact/dropdown'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { ESTADOS_KIPU, descargarBlob, kipuApi } from '../../lib/kipu.js'
import { useVista } from '../../lib/vista.jsx'
import PaginadorModulo from '../../components/PaginadorModulo.jsx'
import ResenasBandeja from '../../components/ResenasBandeja.jsx'

const fecha = (valor) =>
  new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

const TAMANO = 10

const ASIGNACION = [
  { label: 'Todas las solicitudes', value: 'TODAS' },
  { label: 'Disponibles', value: 'DISPONIBLES' },
  { label: 'Mis asignadas', value: 'MIAS' },
]

const ESTADOS = [
  { label: 'Todos los estados', value: 'TODOS' },
  { label: 'Registrado', value: 'REGISTRADO' },
  { label: 'Corregido', value: 'CORREGIDO' },
  { label: 'Observado', value: 'OBSERVADO' },
  { label: 'Aprobado', value: 'APROBADO' },
  { label: 'Rechazado', value: 'RECHAZADO' },
]

export default function Bandeja() {
  const { session } = useAuth()
  const { facultad, global } = useVista()
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const [estado, setEstado] = useState('TODOS')
  const [soloObservadas, setSoloObservadas] = useState(false)
  const [asignacion, setAsignacion] = useState('TODAS')
  const [q, setQ] = useState('')
  const [unidades, setUnidades] = useState([])
  const [unidad, setUnidad] = useState(null)
  const [pagina, setPagina] = useState(0)
  const [tab, setTab] = useState('solicitudes')
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)

  useEffect(() => {
    if (!facultad?.codigo) {
      setUnidades([])
      return
    }
    kipuApi
      .dependencias(session.token, facultad.codigo)
      .then((lista) => {
        setUnidades(lista)
        setUnidad((actual) => (lista.some((item) => item.id === actual) ? actual : null))
      })
      .catch(() => setUnidades([]))
  }, [session.token, facultad?.codigo])

  useEffect(() => {
    if (!facultad?.codigo && !global) {
      setItems([])
      setCargando(false)
      return
    }
    setCargando(true)
    setError(null)
    kipuApi
      .bandeja(session.token, facultad?.codigo, unidad)
      .then(setItems)
      .catch((err) => setError(err.message))
      .finally(() => setCargando(false))
  }, [session.token, facultad?.codigo, global, unidad])

  const visibles = useMemo(() => {
    let lista = estado !== 'TODOS' ? items.filter((item) => item.estado === estado) : items
    if (soloObservadas) {
      lista = lista.filter((item) => (item.requisitosObservados || 0) > 0)
    }
    if (asignacion === 'DISPONIBLES') {
      lista = lista.filter((item) => !item.asignadoA)
    } else if (asignacion === 'MIAS') {
      lista = lista.filter((item) => item.asignadoA === session.usuario.id)
    }
    const texto = q.trim().toLowerCase()
    if (texto) {
      lista = lista.filter((item) =>
        `${item.codigo} ${item.asunto} ${item.tramiteNombre}`.toLowerCase().includes(texto),
      )
    }
    return lista
  }, [items, estado, soloObservadas, asignacion, q, session.usuario.id])
  const totalPaginas = Math.ceil(visibles.length / TAMANO)
  const paginaVisible = Math.min(pagina, Math.max(totalPaginas - 1, 0))
  const paginaItems = visibles.slice(paginaVisible * TAMANO, (paginaVisible + 1) * TAMANO)
  const pendientes = items.filter((item) => ['REGISTRADO', 'CORREGIDO'].includes(item.estado)).length

  const exportar = async () => {
    try {
      const consulta = facultad?.codigo ? `?facultad=${facultad.codigo}` : ''
      const blob = await kipuApi.descargar(session.token, `/api/kipu/reportes/solicitudes.csv${consulta}`)
      descargarBlob(blob, 'solicitudes-kippu.csv')
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <div className="kipu kipu-bandeja">
      <section className="sayana-card">
        <div className="kipu-detalle-cabecera">
          <div>
            <span className="kipu-eyebrow">Kipu · Mesa de partes</span>
            <h1>Bandeja de solicitudes</h1>
            <p className="m-0" style={{ color: 'var(--text-color-secondary)' }}>
              {facultad?.nombre || (global ? 'Todas las facultades' : 'Sin facultad')} · {pendientes} pendiente{pendientes === 1 ? '' : 's'} de revisión
            </p>
          </div>
          <div className="flex align-items-center gap-3 flex-wrap">
            {tab === 'solicitudes' && (
              <>
                <div className="flex align-items-center gap-2">
                  <Button label="Exportar CSV" icon="pi pi-download" size="small" text onClick={exportar} />
                  <Checkbox
                    inputId="kipu-solo-observadas"
                    checked={soloObservadas}
                    onChange={(e) => {
                      setSoloObservadas(e.checked)
                      setPagina(0)
                    }}
                    data-testid="kipu-solo-observadas"
                  />
                  <label htmlFor="kipu-solo-observadas">Con observaciones</label>
                </div>
                <Dropdown value={asignacion} options={ASIGNACION} onChange={(e) => { setAsignacion(e.value); setPagina(0) }} />
                <Dropdown value={estado} options={ESTADOS} onChange={(e) => setEstado(e.value)} />
              </>
            )}
          </div>
        </div>

        <nav className="wallet-tabs kipu-bandeja-tabs" role="tablist" aria-label="Secciones de la bandeja">
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'solicitudes'}
            className={`wallet-tab ${tab === 'solicitudes' ? 'activa' : ''}`}
            onClick={() => setTab('solicitudes')}
          >
            Solicitudes
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={tab === 'resenas'}
            className={`wallet-tab ${tab === 'resenas' ? 'activa' : ''}`}
            onClick={() => setTab('resenas')}
          >
            Reseñas
          </button>
        </nav>

        {tab === 'resenas' && (
          <ResenasBandeja modulo="KIPU" facultadCodigo={facultad?.codigo} />
        )}

        {tab === 'solicitudes' && (
          <>
        {error && <Message severity="error" text={error} className="w-full mb-3" />}
        {cargando && (
          <div className="flex justify-content-center py-5">
            <ProgressSpinner style={{ width: '40px', height: '40px' }} />
          </div>
        )}
        {!cargando && visibles.length === 0 && <p className="kipu-vacio">No hay solicitudes.</p>}

        <ul className="kipu-solicitudes-lista">
          {paginaItems.map((solicitud) => (
            <li key={solicitud.id}>
              <div>
                <strong>{solicitud.codigo}</strong>
                <span>{solicitud.asunto}</span>
                <span>{solicitud.tramiteNombre}</span>
                <span>{fecha(solicitud.creadoEn)}</span>
                <span className="kipu-progreso">
                  {solicitud.requisitosVistos || 0}/{solicitud.requisitosTotal || 0} vistos
                  {(solicitud.requisitosObservados || 0) > 0
                    ? ` · ${solicitud.requisitosObservados} obs.`
                    : ''}
                </span>
                <span className={solicitud.vencida ? 'kipu-sla-vencido' : 'kipu-progreso'}>
                  {solicitud.dependenciaActualNombre || 'Sin unidad'}
                  {solicitud.asignadoNombre ? ` · ${solicitud.asignadoNombre}` : ''}
                  {solicitud.fechaLimite ? ` · vence ${solicitud.fechaLimite}` : ''}
                </span>
              </div>
              <Tag
                value={ESTADOS_KIPU[solicitud.estado]?.label || solicitud.estado}
                severity={ESTADOS_KIPU[solicitud.estado]?.severity || 'info'}
              />
              <Button
                label="Revisar"
                icon="pi pi-search"
                size="small"
                outlined
                onClick={() => navigate(`/kipu/solicitud/${solicitud.id}`)}
              />
            </li>
          ))}
        </ul>
        <PaginadorModulo
          pagina={paginaVisible}
          totalPaginas={totalPaginas}
          total={visibles.length}
          onCambiar={setPagina}
          variante="kipu"
        />
          </>
        )}
      </section>
    </div>
  )
}

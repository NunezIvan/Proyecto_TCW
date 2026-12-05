import { useCallback, useEffect, useMemo, useState } from 'react'
import { Calendar } from 'primereact/calendar'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { APPS } from '../../lib/modules.js'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'
import { useVista } from '../../lib/vista.jsx'
import {
  Barras,
  Dona,
  LineaSerie,
  fmtEntero,
  fmtMoneda,
  fmtMonedaEje,
  fmtNumero,
  fmtPorcentaje,
} from '../../components/dashboard/Charts.jsx'

const TABS = [
  { id: 'resumen', nombre: 'Resumen', logo: '/brand/sayana-mark.svg', color: '#7A1C24' },
  ...APPS.filter((app) => app.key !== 'hub').map((app) => ({
    id: app.key,
    nombre: app.nombre.replace('SaYana ', ''),
    logo: app.logo,
    color: app.color,
  })),
]

const ESTADOS_KATU = {
  PENDIENTE: 'Pendiente',
  PAGADA: 'Pagada',
  USADA: 'Usada',
  VENCIDA: 'Vencida',
  REEMBOLSO_PENDIENTE: 'Reembolso pendiente',
  REEMBOLSADA: 'Reembolsada',
}
const ESTADOS_KIPU = {
  REGISTRADO: 'Registrado',
  EN_REVISION: 'En revisión',
  CORREGIDO: 'Corregido',
  DERIVADO: 'Derivado',
  OBSERVADO: 'Observado',
  APROBADO: 'Aprobado',
  RECHAZADO: 'Rechazado',
  VENCIDO: 'Vencido',
}
const ESTADOS_RESERVA = {
  PENDIENTE: 'Pendiente',
  APROBADA: 'Aprobada',
  RECHAZADA: 'Rechazada',
  CANCELADA: 'Cancelada',
}
const ESTADOS_INCIDENCIA = {
  REPORTADO: 'Reportado',
  ASIGNADO: 'Asignado',
  EN_ATENCION: 'En atención',
  RESUELTO: 'Resuelto',
  CERRADO: 'Cerrado',
}
const COLORES_ESTADO = {
  Pendiente: '#F59E0B',
  Pagada: '#0D9F6E',
  Usada: '#047857',
  Vencida: '#6B7280',
  'Reembolso pendiente': '#C59B3F',
  Reembolsada: '#9CA3AF',
  Registrado: '#1D70D6',
  'En revisión': '#6366F1',
  Corregido: '#0EA5E9',
  Derivado: '#8B5CF6',
  Observado: '#F59E0B',
  Aprobado: '#0D9F6E',
  Rechazado: '#B91C1C',
  Vencido: '#6B7280',
  Aprobada: '#0D9F6E',
  Rechazada: '#B91C1C',
  Cancelada: '#6B7280',
  Reportado: '#F59E0B',
  Asignado: '#1D70D6',
  'En atención': '#4338CA',
  Resuelto: '#0D9F6E',
  Cerrado: '#6B7280',
}

const formato = (fecha) => {
  const copia = new Date(fecha.getTime() - fecha.getTimezoneOffset() * 60000)
  return copia.toISOString().slice(0, 10)
}

const serieCantidad = (items = []) => items.map((item) => ({ fecha: item.fecha, valor: Number(item.cantidad) || 0 }))
const serieMonto = (items = []) => items.map((item) => ({ fecha: item.fecha, valor: Number(item.monto) || 0 }))
const distribucionResenas = (mapa = {}) =>
  [5, 4, 3, 2, 1].map((nota) => ({
    label: `${nota} ★`,
    cantidad: Number(mapa[nota] || 0),
  }))
const etiquetas = (mapa = {}, diccionario = {}) => Object.fromEntries(
  Object.entries(mapa).map(([clave, valor]) => [diccionario[clave] || clave.replaceAll('_', ' '), valor]),
)

function Kpi({ titulo, valor, detalle, tono = '#7A1C24', testid, icono }) {
  return (
    <article className="dash-card dash-kpi" data-testid={testid} style={{ '--dash-acento': tono }}>
      <span className="dash-kpi-cabecera">
        <span className="dash-titulo">{titulo}</span>
        {icono && <i className={`pi ${icono}`} aria-hidden="true" />}
      </span>
      <span className="dash-valor">{valor}</span>
      {detalle && <span className="dash-detalle">{detalle}</span>}
    </article>
  )
}

function Panel({ titulo, subtitulo, children, ancho = false }) {
  return (
    <section className={`dash-panel ${ancho ? 'dash-panel-ancho' : ''}`}>
      <div className="dash-panel-cabecera">
        <h2>{titulo}</h2>
        {subtitulo && <p>{subtitulo}</p>}
      </div>
      {children}
    </section>
  )
}

function Resumen({ data }) {
  const g = data.general
  const k = data.katu
  const p = data.kipu
  const c = data.kancha
  const perfiles = etiquetas(g.usuariosPorPerfil)
  return (
    <>
      <div className="dash-grid">
        <Kpi
          titulo="Usuarios"
          valor={fmtEntero(g.usuariosTotal)}
          detalle={`${fmtEntero(g.usuariosActivos)} activos · ${fmtEntero(g.usuariosNuevos)} nuevos en el rango`}
          testid="dash-usuarios"
          icono="pi-users"
        />
        <Kpi
          titulo="Solicitudes Kipu"
          valor={fmtEntero(p.total)}
          detalle={`${fmtEntero(p.pendientes)} pendientes · ${fmtEntero(p.observadas)} observadas · ${fmtEntero(p.aprobadas)} aprobadas`}
          testid="dash-solicitudes"
          tono="#1D70D6"
          icono="pi-file-edit"
        />
        <Kpi
          titulo="Ingresos Katu"
          valor={fmtMoneda(k.ingresos)}
          detalle={`${fmtEntero(k.pagadas)} órdenes pagadas · ticket promedio ${fmtMoneda(k.ticketPromedio)}`}
          tono="#0D9F6E"
          icono="pi-wallet"
        />
        <Kpi
          titulo="Sesiones"
          valor={fmtEntero(g.sesiones)}
          detalle={`${fmtEntero(g.notificaciones)} notificaciones emitidas`}
          tono="#C59B3F"
          icono="pi-sign-in"
        />
        <Kpi
          titulo="Actividad Kancha"
          valor={fmtEntero(c.reservas + c.incidencias)}
          detalle={`${fmtEntero(c.reservas)} reservas · ${fmtEntero(c.incidencias)} incidencias`}
          tono="#4338CA"
          icono="pi-calendar"
        />
        <Kpi
          titulo="Reseñas"
          valor={fmtEntero(p.resenas + c.resenas)}
          detalle={`Kipu ${fmtNumero(p.resenaPromedio)}/5 · Kancha ${fmtNumero(c.resenaPromedio)}/5`}
          tono="#C59B3F"
          icono="pi-star"
        />
      </div>

      <div className="dash-paneles">
        <Panel titulo="Ingresos Katu por día" subtitulo="Monto de órdenes pagadas en el rango.">
          <LineaSerie datos={serieMonto(k.ingresosPorDia)} color="#0D9F6E" formato={fmtMoneda} formatoEje={fmtMonedaEje} />
        </Panel>
        <Panel titulo="Solicitudes Kipu por día" subtitulo="Volumen diario de expedientes creados.">
          <LineaSerie datos={serieCantidad(p.solicitudesPorDia)} color="#1D70D6" formatoEje={fmtEntero} />
        </Panel>
        <Panel titulo="Usuarios por perfil" subtitulo="Composición de la comunidad registrada.">
          <Barras items={Object.entries(perfiles).map(([label, cantidad]) => ({ label, cantidad }))} color="#7A1C24" formato={fmtEntero} />
        </Panel>
        <Panel titulo="Reservas Kancha por estado" subtitulo="Estado actual de las reservas del periodo.">
          <Dona items={etiquetas(c.reservasPorEstado, ESTADOS_RESERVA)} colores={COLORES_ESTADO} />
        </Panel>
      </div>
    </>
  )
}

function KatuPanel({ data }) {
  const k = data.katu
  return (
    <>
      <div className="dash-kpis">
        <Kpi titulo="Órdenes" valor={fmtEntero(k.ordenes)} detalle={`${fmtEntero(k.pendientes)} pendientes · ${fmtEntero(k.vencidas)} vencidas`} tono="#0D9F6E" icono="pi-shopping-cart" />
        <Kpi titulo="Ingresos" valor={fmtMoneda(k.ingresos)} detalle={`${fmtEntero(k.pagadas)} órdenes pagadas`} tono="#0D9F6E" icono="pi-wallet" />
        <Kpi titulo="Ticket promedio" valor={fmtMoneda(k.ticketPromedio)} detalle="Por orden pagada" tono="#0D9F6E" icono="pi-chart-line" />
        <Kpi titulo="Tasa de pago" valor={fmtPorcentaje(k.tasaPago)} detalle={`${fmtEntero(k.reembolsos)} reembolsos`} tono="#0D9F6E" icono="pi-percentage" />
      </div>
      <div className="dash-paneles">
        <Panel titulo="Evolución de ingresos" subtitulo="Monto pagado por día en el rango consultado." ancho>
          <LineaSerie datos={serieMonto(k.ingresosPorDia)} color="#0D9F6E" formato={fmtMoneda} formatoEje={fmtMonedaEje} />
        </Panel>
        <Panel titulo="Estados de las órdenes" subtitulo="Distribución de tickets y pagos.">
          <Dona items={etiquetas(k.porEstado, ESTADOS_KATU)} colores={COLORES_ESTADO} />
        </Panel>
        <Panel titulo="Servicios más vendidos" subtitulo="Cantidad e importe de órdenes pagadas.">
          <Barras items={k.topServicios} color="#0D9F6E" monto />
        </Panel>
        <Panel titulo="Métodos de pago" subtitulo="Preferencia de pago de la comunidad.">
          <Barras items={(k.porMetodo || []).map((m) => ({ label: m.metodo, cantidad: m.cantidad, monto: m.monto }))} color="#0D9F6E" monto />
        </Panel>
      </div>
    </>
  )
}

function KipuPanel({ data }) {
  const p = data.kipu
  return (
    <>
      <div className="dash-kpis">
        <Kpi titulo="Solicitudes" valor={fmtEntero(p.total)} detalle={`${fmtEntero(p.pendientes)} pendientes`} tono="#1D70D6" icono="pi-file-edit" />
        <Kpi titulo="Aprobadas" valor={fmtEntero(p.aprobadas)} detalle={`${fmtPorcentaje(p.tasaAprobacion)} de las atendidas`} tono="#1D70D6" icono="pi-check-circle" />
        <Kpi titulo="Observadas" valor={fmtEntero(p.observadas)} detalle={`${fmtEntero(p.rechazadas)} rechazadas`} tono="#1D70D6" icono="pi-exclamation-circle" />
        <Kpi titulo="Vencidas" valor={fmtEntero(p.vencidas)} detalle={`SLA de atención: ${fmtPorcentaje(p.slaCumplimiento)}`} tono="#1D70D6" icono="pi-clock" />
        <Kpi titulo="Tiempo de atención" valor={`${fmtNumero(p.promedioAtencionDias)} d`} detalle="Promedio de solicitudes cerradas" tono="#1D70D6" icono="pi-hourglass" />
        <Kpi titulo="Satisfacción" valor={`${fmtNumero(p.resenaPromedio)} / 5`} detalle={`${fmtEntero(p.resenas)} reseñas de usuarios`} tono="#1D70D6" icono="pi-star" />
      </div>
      <div className="dash-paneles">
        <Panel titulo="Solicitudes por día" subtitulo="Expedientes creados en el rango." ancho>
          <LineaSerie datos={serieCantidad(p.solicitudesPorDia)} color="#1D70D6" formatoEje={fmtEntero} />
        </Panel>
        <Panel titulo="Estados de las solicitudes" subtitulo="Situación actual de los expedientes.">
          <Dona items={etiquetas(p.porEstado, ESTADOS_KIPU)} colores={COLORES_ESTADO} />
        </Panel>
        <Panel titulo="Trámites más solicitados" subtitulo="Ranking por cantidad de expedientes.">
          <Barras items={p.topTramites} color="#1D70D6" />
        </Panel>
        <Panel titulo="Satisfacción de usuarios" subtitulo="Distribución de reseñas de solicitudes cerradas.">
          <Barras items={distribucionResenas(p.resenasPorCalificacion)} color="#1D70D6" formato={fmtEntero} />
        </Panel>
      </div>
    </>
  )
}

function KanchaPanel({ data }) {
  const c = data.kancha
  return (
    <>
      <div className="dash-kpis">
        <Kpi titulo="Reservas" valor={fmtEntero(c.reservas)} detalle={`${fmtEntero(c.reservasPendientes)} pendientes · ${fmtEntero(c.reservasAprobadas)} aprobadas`} tono="#4338CA" icono="pi-calendar" />
        <Kpi titulo="Incidencias abiertas" valor={fmtEntero(c.incidenciasAbiertas)} detalle={`${fmtEntero(c.incidenciasResueltas)} resueltas · ${fmtEntero(c.incidenciasVencidas)} vencidas`} tono="#4338CA" icono="pi-exclamation-triangle" />
        <Kpi titulo="Ocupación estimada" valor={fmtPorcentaje(c.ocupacionEstimada)} detalle={`${fmtEntero(c.horasReservadas)} h reservadas · ${fmtEntero(c.espaciosActivos)} espacios`} tono="#4338CA" icono="pi-chart-pie" />
        <Kpi titulo="Resolución de incidencias" valor={`${fmtNumero(c.promedioResolucionDias)} d`} detalle={`SLA: ${fmtPorcentaje(c.slaIncidencias)}`} tono="#4338CA" icono="pi-hourglass" />
        <Kpi titulo="Satisfacción" valor={`${fmtNumero(c.resenaPromedio)} / 5`} detalle={`${fmtEntero(c.resenas)} reseñas de usuarios`} tono="#4338CA" icono="pi-star" />
        <Kpi titulo="Ingresos por reservas" valor={fmtMoneda(c.ingresosReservas)} detalle={`${fmtEntero(c.espacios)} espacios registrados`} tono="#4338CA" icono="pi-wallet" />
      </div>
      <div className="dash-paneles">
        <Panel titulo="Reservas por día" subtitulo="Solicitudes de espacio creadas en el rango.">
          <LineaSerie datos={serieCantidad(c.reservasPorDia)} color="#4338CA" formatoEje={fmtEntero} />
        </Panel>
        <Panel titulo="Incidencias por día" subtitulo="Reportes ciudadanos creados en el rango.">
          <LineaSerie datos={serieCantidad(c.incidenciasPorDia)} color="#7A1C24" formatoEje={fmtEntero} />
        </Panel>
        <Panel titulo="Reservas por estado" subtitulo="Estado actual de las reservas.">
          <Dona items={etiquetas(c.reservasPorEstado, ESTADOS_RESERVA)} colores={COLORES_ESTADO} />
        </Panel>
        <Panel titulo="Incidencias por estado" subtitulo="Estado de atención de los reportes.">
          <Dona items={etiquetas(c.incidenciasPorEstado, ESTADOS_INCIDENCIA)} colores={COLORES_ESTADO} />
        </Panel>
        <Panel titulo="Espacios más reservados" subtitulo="Reservas aprobadas y monto asociado.">
          <Barras items={c.topEspacios} color="#4338CA" monto />
        </Panel>
        <Panel titulo="Incidencias por categoría" subtitulo="Tipos de problemas reportados.">
          <Barras items={c.incidenciasPorCategoria} color="#7A1C24" />
        </Panel>
        <Panel titulo="Satisfacción de usuarios" subtitulo="Distribución de reseñas de reservas e incidencias cerradas.">
          <Barras items={distribucionResenas(c.resenasPorCalificacion)} color="#4338CA" formato={fmtEntero} />
        </Panel>
      </div>
    </>
  )
}

export default function Dashboard() {
  const { session } = useAuth()
  const { facultad } = useVista()
  const [desde, setDesde] = useState(() => {
    const fecha = new Date()
    fecha.setDate(fecha.getDate() - 30)
    return fecha
  })
  const [hasta, setHasta] = useState(new Date())
  const [tab, setTab] = useState('resumen')
  const [data, setData] = useState(null)
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(false)

  const consultar = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      const query = `desde=${formato(desde)}&hasta=${formato(hasta)}${
        facultad?.codigo ? `&facultad=${facultad.codigo}` : ''
      }`
      setData(await apiFetch(`/api/hub/dashboard/analytics?${query}`, { token: session.token }))
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }, [desde, hasta, session.token, facultad?.codigo])

  useEffect(() => {
    consultar()
  }, [consultar])

  const tabActual = TABS.find((item) => item.id === tab) || TABS[0]
  const contenido = useMemo(() => {
    if (!data) return null
    if (tab === 'katu') return <KatuPanel data={data} />
    if (tab === 'kipu') return <KipuPanel data={data} />
    if (tab === 'kancha') return <KanchaPanel data={data} />
    return <Resumen data={data} />
  }, [data, tab])

  return (
    <div className="dash" style={{ '--dash-acento': tabActual.color }}>
      <header className="dash-cabecera">
        <div>
          <span className="dash-eyebrow">Observatorio SaYana</span>
          <h1>Dashboard del ecosistema</h1>
          <p>
            Indicadores de uso, atención e ingresos {data?.facultadNombre ? `de ${data.facultadNombre}` : 'de todas las facultades'}.
          </p>
        </div>
        <div className="dash-filtros">
          <div className="flex flex-column gap-1">
            <label htmlFor="desde">Desde</label>
            <Calendar inputId="desde" value={desde} onChange={(e) => e.value && setDesde(e.value)} dateFormat="dd/mm/yy" showIcon />
          </div>
          <div className="flex flex-column gap-1">
            <label htmlFor="hasta">Hasta</label>
            <Calendar inputId="hasta" value={hasta} onChange={(e) => e.value && setHasta(e.value)} dateFormat="dd/mm/yy" showIcon />
          </div>
        </div>
      </header>

      <nav className="dash-tabs" role="tablist" aria-label="Secciones del dashboard">
        {TABS.map((item) => (
          <button
            key={item.id}
            type="button"
            role="tab"
            aria-selected={tab === item.id}
            className={`dash-tab ${tab === item.id ? 'activa' : ''}`}
            style={{ '--dash-tab-color': item.color }}
            onClick={() => setTab(item.id)}
          >
            <span className="dash-tab-icono"><img src={item.logo} alt="" aria-hidden="true" /></span>
            <span>{item.nombre}</span>
          </button>
        ))}
      </nav>

      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && !data && <div className="dash-cargando"><ProgressSpinner style={{ width: '42px', height: '42px' }} /></div>}
      {data && !cargando && contenido}
      {data && (
        <p className="dash-rango">
          Rango consultado: {data.desde} a {data.hasta}. Los indicadores se calculan con datos reales del ecosistema.
        </p>
      )}
    </div>
  )
}

import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../lib/auth.jsx'
import { resenasApi } from '../lib/resenas.js'

const fecha = (valor) =>
  new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

const ESTADOS = {
  REGISTRADO: { label: 'Registrado', severity: 'info' },
  EN_REVISION: { label: 'En revisión', severity: 'info' },
  CORREGIDO: { label: 'Corregido', severity: 'info' },
  OBSERVADO: { label: 'Observado', severity: 'warning' },
  DERIVADO: { label: 'Derivado', severity: 'info' },
  APROBADO: { label: 'Aprobado', severity: 'success' },
  APROBADA: { label: 'Aprobada', severity: 'success' },
  RECHAZADO: { label: 'Rechazado', severity: 'danger' },
  RECHAZADA: { label: 'Rechazada', severity: 'danger' },
  CANCELADA: { label: 'Cancelada', severity: 'secondary' },
  REPORTADO: { label: 'Reportado', severity: 'warning' },
  ASIGNADO: { label: 'Asignado', severity: 'info' },
  EN_ATENCION: { label: 'En atención', severity: 'info' },
  RESUELTO: { label: 'Resuelto', severity: 'success' },
  CERRADO: { label: 'Cerrado', severity: 'secondary' },
}

const TIPOS = {
  KIPU: [
    { label: 'Todas', value: 'TODOS' },
    { label: 'Solicitudes', value: 'SOLICITUD' },
  ],
  KANCHA: [
    { label: 'Todas', value: 'TODOS' },
    { label: 'Reservas', value: 'RESERVA' },
    { label: 'Incidencias', value: 'INCIDENCIA' },
  ],
}

const NOTAS = [
  { label: 'Todas las calificaciones', value: 0 },
  ...[5, 4, 3, 2, 1].map((n) => ({ label: `${n} estrellas`, value: n })),
]

const rutaDetalle = (item, modulo) => {
  if (modulo === 'KIPU') {
    return `/kipu/solicitud/${item.referenciaId}`
  }
  return item.tipo === 'RESERVA'
    ? `/kancha/reservas/${item.referenciaId}?volver=bandeja`
    : `/kancha/incidencias/${item.referenciaId}?volver=bandeja`
}

export default function ResenasBandeja({ modulo, facultadCodigo }) {
  const { session } = useAuth()
  const [datos, setDatos] = useState(null)
  const [tipo, setTipo] = useState('TODOS')
  const [nota, setNota] = useState(0)
  const [q, setQ] = useState('')
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)

  const cargar = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      setDatos(
        await resenasApi.bandeja(session.token, {
          modulo,
          facultad: facultadCodigo,
          tipo: tipo === 'TODOS' ? undefined : tipo,
        }),
      )
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }, [session.token, modulo, facultadCodigo, tipo])

  useEffect(() => {
    cargar()
  }, [cargar])

  const items = useMemo(() => {
    let lista = datos?.items || []
    if (nota) {
      lista = lista.filter((item) => item.calificacion === nota)
    }
    const texto = q.trim().toLowerCase()
    if (texto) {
      lista = lista.filter((item) =>
        `${item.referenciaCodigo} ${item.referenciaTitulo} ${item.usuarioNombre} ${item.comentario || ''}`
          .toLowerCase()
          .includes(texto),
      )
    }
    return lista
  }, [datos, nota, q])

  const maximo = Math.max(1, ...Object.values(datos?.distribucion || {}).map(Number))
  const promedio = datos?.promedio || 0
  const total = datos?.total || 0

  return (
    <div className={`resenas resenas-${modulo.toLowerCase()} resenas-bandeja`}>
      <div className="resenas-bandeja-resumen">
        <div className="resenas-bandeja-nota">
          <strong>{promedio.toFixed(1)}</strong>
          <span>de 5</span>
        </div>
        <div className="resenas-bandeja-total">
          <strong>{total}</strong>
          <span>{total === 1 ? 'reseña registrada' : 'reseñas registradas'}</span>
        </div>
        <div className="resenas-bandeja-distribucion" aria-label="Distribución de calificaciones">
          {[5, 4, 3, 2, 1].map((n) => {
            const cantidad = Number(datos?.distribucion?.[n] || 0)
            return (
              <div className="resenas-bandeja-fila" key={n}>
                <span>{n}★</span>
                <span className="resenas-bandeja-barra">
                  <span style={{ width: `${(cantidad * 100) / maximo}%` }} />
                </span>
                <span className="resenas-bandeja-cantidad">{cantidad}</span>
              </div>
            )
          })}
        </div>
      </div>

      <div className="resenas-bandeja-filtros">
        <span className="kancha-buscar resenas-bandeja-buscar">
          <i className="pi pi-search" aria-hidden="true" />
          <InputText
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Buscar por código, trámite, persona o comentario…"
          />
        </span>
        <Dropdown value={tipo} options={TIPOS[modulo] || TIPOS.KIPU} onChange={(e) => setTipo(e.value)} />
        <Dropdown value={nota} options={NOTAS} onChange={(e) => setNota(e.value)} />
      </div>

      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && (
        <div className="flex justify-content-center py-4">
          <ProgressSpinner style={{ width: '38px', height: '38px' }} />
        </div>
      )}
      {!cargando && !error && items.length === 0 && (
        <p className="resenas-bandeja-vacio">
          No hay reseñas con esos filtros. Las reseñas aparecen cuando el trámite termina.
        </p>
      )}

      <ul className="resenas-bandeja-lista">
        {items.map((item) => {
          const estado = ESTADOS[item.referenciaEstado] || {
            label: item.referenciaEstado,
            severity: 'info',
          }
          return (
            <li className="resenas-bandeja-item" key={item.id}>
              <div className="resenas-bandeja-item-cabecera">
                <span className="resenas-bandeja-estrellas" aria-label={`${item.calificacion} de 5`}>
                  {'★'.repeat(item.calificacion)}
                  <span className="resenas-bandeja-estrellas-vacias">
                    {'★'.repeat(5 - item.calificacion)}
                  </span>
                </span>
                <Tag value={estado.label} severity={estado.severity} />
              </div>
              <p>{item.comentario || 'Sin comentario'}</p>
              <div className="resenas-bandeja-meta">
                <Link to={rutaDetalle(item, modulo)}>
                  {item.referenciaCodigo} · {item.referenciaTitulo}
                </Link>
                <span>
                  {item.usuarioNombre || 'Usuario'} · {fecha(item.creadoEn)}
                  {item.facultadNombre ? ` · ${item.facultadNombre}` : ''}
                </span>
              </div>
            </li>
          )
        })}
      </ul>
    </div>
  )
}
